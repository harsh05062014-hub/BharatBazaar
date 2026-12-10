const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "cust_aarav_01";
const SELLER_UID = "seller_jaipur_02";
const OWNER_UID = "owner_rohit_99";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied reads and writes on all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("products").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauth.collection("orders").where("customerId", "==", CUSTOMER_UID).get());
  await assertFails(unauth.collection("sellers").doc(SELLER_UID).get());
  await assertFails(unauth.collection("adminSmsLogs").get());
});

test("Email spoofing attack: unverified owner email is denied Super Admin access", async () => {
  const spoofedOwner = testEnv
    .authenticatedContext("spoof_uid", { email: "princrohit@gmail.com", email_verified: false })
    .firestore();

  await assertFails(
    spoofedOwner.collection("subscriptionPlans").doc("plan_starter").set({
      code: "STARTER",
      name: "Starter",
      priceInr: 20,
      validityDays: 30,
      productLimit: 15,
      catalogueLimit: 3,
      commissionPercent: 8,
      featuresSummary: "Starter plan",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
  await assertFails(spoofedOwner.collection("sellers").get());
});

test("Verified Owner (princrohit@gmail.com) has full Super Admin control over plans, settings, and approvals", async () => {
  const owner = testEnv
    .authenticatedContext(OWNER_UID, { email: "princrohit@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(
    owner.collection("subscriptionPlans").doc("plan_starter").set({
      code: "STARTER",
      name: "Starter",
      priceInr: 20,
      validityDays: 30,
      productLimit: 15,
      catalogueLimit: 3,
      commissionPercent: 8,
      featuresSummary: "Starter INR plan",
      active: true,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  await assertSucceeds(
    owner.collection("platformSettings").doc("config").set({
      heroBannerTitle: "BharatBazaar India",
      heroBannerSubtitle: "Verified Indian Marketplace",
      promoStripText: "India Only INR",
      defaultCommissionPercent: 5,
      autoCourierMode: "BALANCED",
      sandboxMode: true,
      adminAlertMobile: "6204879354",
      featuredCategories: ["Ethnic Fashion", "Electronics"],
      updatedAt: pastDate(),
    })
  );
});

test("User profile: owner-only PII isolation, India validation, and role escalation blocked", async () => {
  const customer = testEnv.authenticatedContext(CUSTOMER_UID, { email: "aarav@example.in", email_verified: true }).firestore();
  const seller = testEnv.authenticatedContext(SELLER_UID, { email: "jaipur@example.in", email_verified: true }).firestore();

  // Valid customer profile create (matches MarketplaceRepository.ensureUserProfile)
  await assertSucceeds(
    customer.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      fullName: "Aarav Sharma",
      email: "aarav@example.in",
      mobileNumber: "9876543210",
      mobileVerified: true,
      role: "CUSTOMER",
      addressLine: "12 MG Road",
      city: "Jaipur",
      state: "Rajasthan",
      pinCode: "302001",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    })
  );

  // Cross-user PII read MUST FAIL
  await assertFails(seller.collection("users").doc(CUSTOMER_UID).get());

  // Role escalation to OWNER MUST FAIL
  await assertFails(
    seller.collection("users").doc(SELLER_UID).set({
      userId: SELLER_UID,
      fullName: "Fake Admin",
      email: "jaipur@example.in",
      mobileNumber: "9876543211",
      mobileVerified: true,
      role: "OWNER",
      pinCode: "302001",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Ghost field & future timestamp MUST FAIL
  await assertFails(
    customer.collection("users").doc(CUSTOMER_UID).update({
      fullName: "Aarav S",
      isVerified: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    customer.collection("users").doc(CUSTOMER_UID).update({
      fullName: "Future Tamper",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Seller KYC registration, PII isolation, mini-store, catalogue & product query alignment", async () => {
  const seller = testEnv.authenticatedContext(SELLER_UID, { email: "jaipur@example.in", email_verified: true }).firestore();
  const customer = testEnv.authenticatedContext(CUSTOMER_UID, { email: "aarav@example.in", email_verified: true }).firestore();
  const owner = testEnv.authenticatedContext(OWNER_UID, { email: "princrohit@gmail.com", email_verified: true }).firestore();

  const sellerPayload = {
    userId: SELLER_UID,
    businessName: "Jaipur Silk House",
    fullName: "Meera Rathore",
    email: "jaipur@example.in",
    mobileNumber: "9829012345",
    gstNumber: "08ABCDE1234F1Z5",
    panNumber: "ABCDE1234F",
    aadhaarLast4: "4829",
    kycStatus: "PENDING",
    businessAddress: "Johari Bazaar, Jaipur",
    pickupPinCode: "302003",
    pickupCity: "Jaipur",
    pickupState: "Rajasthan",
    bankAccountHolder: "Meera Rathore",
    bankAccountNumber: "123456789012",
    ifscCode: "SBIN0001234",
    subscriptionPlanId: "plan_standard",
    subscriptionPlanName: "Standard",
    subscriptionPriceInr: 49,
    subscriptionPaid: true,
    approvalStatus: "PENDING",
    otpVerified: true,
    totalEarningsInr: 0,
    pendingSettlementInr: 0,
    createdAt: pastDate(4000),
    updatedAt: pastDate(4000),
  };

  // Seller cannot self-approve
  await assertFails(
    seller.collection("sellers").doc(SELLER_UID).set({ ...sellerPayload, approvalStatus: "APPROVED" })
  );

  // Valid pending seller registration succeeds
  await assertSucceeds(seller.collection("sellers").doc(SELLER_UID).set(sellerPayload));

  // Customer cannot read seller private KYC/PAN/Bank document
  await assertFails(customer.collection("sellers").doc(SELLER_UID).get());

  // Owner approves seller
  await assertSucceeds(
    owner.collection("sellers").doc(SELLER_UID).update({
      approvalStatus: "APPROVED",
      kycStatus: "VERIFIED",
      updatedAt: pastDate(1000),
    })
  );

  // Seller creates public mini-store & pending product
  await assertSucceeds(
    seller.collection("stores").doc(SELLER_UID).set({
      sellerId: SELLER_UID,
      storeSlug: "jaipur-silk-house",
      storeName: "Jaipur Silk House",
      tagline: "Authentic Rajasthani Handloom",
      description: "Direct from Jaipur weavers",
      themePreset: "SAFFRON_GOLD",
      logoUri: "",
      bannerUri: "",
      contactPhone: "9829012345",
      contactEmail: "jaipur@example.in",
      city: "Jaipur",
      state: "Rajasthan",
      published: true,
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );

  await assertSucceeds(
    seller.collection("products").doc("prod_saree_1").set({
      sellerId: SELLER_UID,
      catalogueId: "cat_1",
      storeSlug: "jaipur-silk-house",
      storeName: "Jaipur Silk House",
      title: "Royal Banarasi Silk Saree",
      description: "Pure silk festive drape",
      specifications: "Pure Silk • 6.3m",
      category: "Handloom & Silk",
      subcategory: "Sarees",
      sku: "JSH-001",
      hsnCode: "5007",
      gstPercent: 5,
      mrpInr: 4999,
      sellingPriceInr: 3499,
      stockQty: 20,
      weightGrams: 650,
      dimensionsCm: "30x24x6",
      variantsSummary: "Maroon Gold",
      imageUrl: "",
      pickupPinCode: "302003",
      approvalStatus: "PENDING",
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    })
  );

  // Customer cannot query all unfiltered products; filtered APPROVED query succeeds
  await assertFails(customer.collection("products").get());
  await assertSucceeds(customer.collection("products").where("approvalStatus", "==", "APPROVED").get());
  await assertSucceeds(customer.collection("stores").where("published", "==", true).get());
});

test("Orders lifecycle, Admin SMS 6204879354 lock, and Abandoned Checkout tracking", async () => {
  const customer = testEnv.authenticatedContext(CUSTOMER_UID, { email: "aarav@example.in", email_verified: true }).firestore();
  const seller = testEnv.authenticatedContext(SELLER_UID, { email: "jaipur@example.in", email_verified: true }).firestore();
  const owner = testEnv.authenticatedContext(OWNER_UID, { email: "princrohit@gmail.com", email_verified: true }).firestore();

  const orderData = {
    orderNumber: "BB-261208-ABC12",
    customerId: CUSTOMER_UID,
    customerName: "Aarav Sharma",
    customerMobile: "9876543210",
    customerPinCode: "110001",
    customerAddress: "Connaught Place, New Delhi",
    customerCity: "New Delhi",
    customerState: "Delhi",
    sellerId: SELLER_UID,
    sellerName: "Jaipur Silk House",
    sellerPickupAddress: "Johari Bazaar, Jaipur",
    sellerPickupPinCode: "302003",
    productId: "prod_saree_1",
    productTitle: "Royal Banarasi Silk Saree",
    quantity: 1,
    unitPriceInr: 3499,
    shippingFeeInr: 55,
    gstAmountInr: 166.62,
    totalAmountInr: 3554,
    paymentMethod: "UPI",
    upiApp: "GPAY",
    upiIdOrRef: "aarav@okaxis",
    paymentStatus: "PAID",
    razorpayPaymentId: "pay_sbx_gpay_1234",
    orderStatus: "PLACED",
    courierPartner: "SHIPROCKET",
    awbNumber: "",
    trackingUrl: "",
    pickupStatus: "PICKUP_PENDING",
    pickupDate: "",
    pickupBookingId: "",
    codRemitted: false,
    createdAt: pastDate(5000),
    updatedAt: pastDate(5000),
  };

  await assertSucceeds(customer.collection("orders").doc("ord_1").set(orderData));

  // Seller updates order with AWB & Pickup Scheduled
  await assertSucceeds(
    seller.collection("orders").doc("ord_1").update({
      orderStatus: "PACKED",
      courierPartner: "DELHIVERY",
      awbNumber: "DLIN123456789",
      trackingUrl: "https://www.delhivery.com/track/package/DLIN123456789",
      pickupStatus: "PICKUP_SCHEDULED",
      pickupDate: "09 Dec 2026, 11:00 AM",
      pickupBookingId: "PKP-DL-998877",
      updatedAt: pastDate(1000),
    })
  );

  // Scoped queries succeed; unfiltered customer query fails
  await assertSucceeds(customer.collection("orders").where("customerId", "==", CUSTOMER_UID).get());
  await assertSucceeds(seller.collection("orders").where("sellerId", "==", SELLER_UID).get());
  await assertFails(customer.collection("orders").get());

  // Admin SMS Log must target 6204879354 exclusively
  await assertFails(
    customer.collection("adminSmsLogs").doc("sms_bad").set({
      actorUserId: CUSTOMER_UID,
      adminMobile: "9999999999",
      eventType: "PAYMENT_SUCCESS",
      customerName: "Aarav Sharma",
      customerMobile: "9876543210",
      orderNumber: "BB-261208-ABC12",
      amountInr: 3554,
      paymentStatus: "PAID",
      messageBody: "Unauthorized target",
      gatewayMode: "SANDBOX",
      deliveryStatus: "SANDBOX_LOGGED",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    customer.collection("adminSmsLogs").doc("sms_ok").set({
      actorUserId: CUSTOMER_UID,
      adminMobile: "6204879354",
      eventType: "PAYMENT_SUCCESS",
      customerName: "Aarav Sharma",
      customerMobile: "9876543210",
      orderNumber: "BB-261208-ABC12",
      amountInr: 3554,
      paymentStatus: "PAID",
      messageBody: "[BharatBazaar UPI PAYMENT SUCCESS] Customer: Aarav Sharma | Mobile: +91-9876543210",
      gatewayMode: "SANDBOX",
      deliveryStatus: "SANDBOX_LOGGED",
      createdAt: pastDate(1000),
    })
  );

  // Owner reads all SMS logs & abandoned checkouts
  await assertSucceeds(owner.collection("adminSmsLogs").get());
  await assertSucceeds(
    customer.collection("abandonedCheckouts").doc("abn_1").set({
      customerId: CUSTOMER_UID,
      customerName: "Aarav Sharma",
      customerMobile: "9876543210",
      productId: "prod_saree_1",
      productTitle: "Royal Banarasi Silk Saree",
      amountInr: 3554,
      paymentMethod: "UPI",
      upiApp: "PHONEPE",
      stage: "ABANDONED",
      failureReason: "Left checkout incomplete",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(owner.collection("abandonedCheckouts").get());
  await assertFails(seller.collection("abandonedCheckouts").get());
});
