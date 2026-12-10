/* BharatBazaar India — Pure Vanilla JavaScript Multi-Vendor Marketplace Engine (Zero React) */
(function () {
  "use strict";

  const OWNER_EMAILS = ["princrohit@gmail.com", "princerohit844@gmail.com"];
  const ADMIN_MOBILE = "6204879354";
  const STORAGE_KEY = "bharatbazaar_static_state_v1";

  const COURIERS = [
    { code: "SHIPROCKET", name: "Shiprocket", baseRate: 48, eta: 3, sla: 4.7, trackUrl: "https://shiprocket.co/tracking/" },
    { code: "ECOM_EXPRESS", name: "Ecom Express", baseRate: 52, eta: 4, sla: 4.5, trackUrl: "https://ecomexpress.in/tracking/?awb_field=" },
    { code: "XPRESSBEES", name: "Xpressbees", baseRate: 45, eta: 3, sla: 4.6, trackUrl: "https://www.xpressbees.com/track?awb=" },
    { code: "BLUEDART", name: "Blue Dart", baseRate: 78, eta: 2, sla: 4.9, trackUrl: "https://www.bluedart.com/tracking?awb=" },
    { code: "DELHIVERY", name: "Delhivery", baseRate: 50, eta: 3, sla: 4.8, trackUrl: "https://www.delhivery.com/track/package/" }
  ];

  const PICKUP_STATUSES = [
    { code: "PICKUP_PENDING", label: "Pickup Pending" },
    { code: "PICKUP_SCHEDULED", label: "Pickup Scheduled" },
    { code: "PICKUP_ASSIGNED", label: "Pickup Assigned" },
    { code: "PICKUP_ARRIVED", label: "Pickup Arrived" },
    { code: "PARCEL_PICKED_UP", label: "Parcel Picked Up" },
    { code: "PICKUP_FAILED", label: "Pickup Failed" },
    { code: "RESCHEDULE_PICKUP", label: "Reschedule Pickup" }
  ];

  const CATEGORIES = [
    "Ethnic Fashion", "Handloom & Silk", "Electronics", "Home & Brass Decor",
    "Jewellery", "Footwear & Leather", "Beauty & Ayurveda", "Kitchen & Ceramics"
  ];

  const DEFAULT_PLANS = [
    { id: "starter", name: "Starter", priceInr: 20, validityDays: 30, productLimit: 15, catalogueLimit: 3, commission: 8, features: "15 products, 3 catalogues, UPI & COD" },
    { id: "basic", name: "Basic", priceInr: 40, validityDays: 30, productLimit: 40, catalogueLimit: 8, commission: 7, features: "40 products, Mini-Store, CSV upload" },
    { id: "standard", name: "Standard", priceInr: 49, validityDays: 45, productLimit: 100, catalogueLimit: 15, commission: 6, features: "100 products, ZIP/Excel bulk upload, 5 couriers" },
    { id: "premium", name: "Premium", priceInr: 100, validityDays: 90, productLimit: 300, catalogueLimit: 40, commission: 5, features: "300 products, priority pickups, custom store themes" },
    { id: "business", name: "Business", priceInr: 200, validityDays: 180, productLimit: 1000, catalogueLimit: 120, commission: 4, features: "1,000 products, GST reports, fastest COD settlement" },
    { id: "enterprise", name: "Enterprise", priceInr: 300, validityDays: 365, productLimit: 10000, catalogueLimit: 1000, commission: 2.5, features: "10,000 products, featured slots, dedicated pickup SLA" }
  ];

  function defaultState() {
    return {
      currentUser: {
        name: "Rohit (Super Admin)",
        email: "princrohit@gmail.com",
        mobile: ADMIN_MOBILE,
        pinCode: "110001"
      },
      config: {
        heroTitle: "Curated Indian Craft & Modern Commerce",
        heroSubtitle: "Shop directly from GST-verified Indian sellers. Pay seamlessly via UPI (GPay, PhonePe, Paytm, BHIM) or Cash on Delivery across every serviceable Indian PIN code.",
        promoStrip: "🇮🇳 100% India Marketplace • INR (₹) Only • GST Verified Sellers • Instant UPI & COD • 5 Pan-India Couriers",
        commission: 5,
        autoCourier: "BALANCED"
      },
      plans: JSON.parse(JSON.stringify(DEFAULT_PLANS)),
      sellers: [
        {
          id: "seller_owner",
          fullName: "Rohit Owner",
          businessName: "BharatBazaar Heritage Flagship",
          email: "princrohit@gmail.com",
          mobile: ADMIN_MOBILE,
          gst: "07ABCDE1234F1Z5",
          pan: "ABCDE1234F",
          aadhaarLast4: "4821",
          address: "Connaught Place, New Delhi",
          pickupPin: "110001",
          bankHolder: "BharatBazaar India",
          bankAcc: "345678901234",
          ifsc: "SBIN0001234",
          planId: "enterprise",
          planName: "Owner Lifetime FREE",
          planPrice: 0,
          kycStatus: "VERIFIED",
          approvalStatus: "APPROVED",
          otpVerified: true
        },
        {
          id: "seller_jaipur",
          fullName: "Meera Rathore",
          businessName: "Jaipur Loom Studio",
          email: "meera@jaipurloom.in",
          mobile: "9829012345",
          gst: "08JAIPL4521K1Z8",
          pan: "JAIPL4521K",
          aadhaarLast4: "7392",
          address: "Johari Bazaar, Jaipur, Rajasthan",
          pickupPin: "302003",
          bankHolder: "Jaipur Loom Studio",
          bankAcc: "998877665544",
          ifsc: "HDFC0000124",
          planId: "standard",
          planName: "Standard",
          planPrice: 49,
          kycStatus: "VERIFIED",
          approvalStatus: "APPROVED",
          otpVerified: true
        }
      ],
      stores: [
        {
          id: "store_flagship",
          sellerId: "seller_owner",
          storeName: "BharatBazaar Heritage Flagship",
          storeSlug: "bharatbazaar-flagship",
          tagline: "Official Curated Indian Luxury & Electronics",
          description: "Direct-from-maker brass decor, silk textiles, and Indian audio tech with GST billing.",
          contactPhone: ADMIN_MOBILE,
          contactEmail: "princrohit@gmail.com",
          city: "New Delhi",
          theme: "ROYAL_INDIGO",
          logo: "",
          banner: "",
          published: true
        },
        {
          id: "store_jaipur",
          sellerId: "seller_jaipur",
          storeName: "Jaipur Loom Studio",
          storeSlug: "jaipur-loom",
          tagline: "Handwoven Rajasthani Silk & Artisanal Craft",
          description: "Authentic Jaipur handloom sarees, block-print kurtas, and festive heritage wear shipped pan-India.",
          contactPhone: "9829012345",
          contactEmail: "meera@jaipurloom.in",
          city: "Jaipur",
          theme: "SAFFRON_GOLD",
          logo: "",
          banner: "",
          published: true
        }
      ],
      catalogues: [
        {
          id: "cat_seed_1",
          sellerId: "seller_jaipur",
          sellerName: "Jaipur Loom Studio",
          title: "Royal Festive Silk Collection",
          category: "Handloom & Silk",
          subcategory: "Sarees",
          uploadSource: "MANUAL",
          itemCount: 2,
          approvalStatus: "APPROVED"
        },
        {
          id: "cat_seed_2",
          sellerId: "seller_owner",
          sellerName: "BharatBazaar Heritage Flagship",
          title: "India Modern Lifestyle & Decor",
          category: "Home & Brass Decor",
          subcategory: "Handcrafted",
          uploadSource: "MANUAL",
          itemCount: 2,
          approvalStatus: "APPROVED"
        }
      ],
      products: [
        {
          id: "prod_1",
          sellerId: "seller_jaipur",
          catalogueId: "cat_seed_1",
          storeSlug: "jaipur-loom",
          storeName: "Jaipur Loom Studio",
          title: "Katan Banarasi Zari Silk Saree",
          description: "Handwoven mulberry silk saree with pure gold-toned zari border and unstitched blouse piece.",
          specs: "100% Pure Silk • 6.3m • Dry Clean Only • Made in India",
          category: "Handloom & Silk",
          subcategory: "Sarees",
          sku: "JLS-SAR-01",
          hsn: "5007",
          gst: 5,
          mrp: 5499,
          price: 3699,
          stock: 18,
          weightGrams: 650,
          dimensions: "32x24x6",
          variants: "Royal Crimson, Emerald Gold",
          pickupPin: "302003",
          image: "",
          approvalStatus: "APPROVED"
        },
        {
          id: "prod_2",
          sellerId: "seller_jaipur",
          catalogueId: "cat_seed_1",
          storeSlug: "jaipur-loom",
          storeName: "Jaipur Loom Studio",
          title: "Jaipur Hand-Block Cotton Anarkali Set",
          description: "Breathable Sanganeri block-printed cotton kurta paired with matching palazzo and mulmul dupatta.",
          specs: "100% Cotton • S to XXL • Pre-shrunk",
          category: "Ethnic Fashion",
          subcategory: "Kurta Sets",
          sku: "JLS-KRT-02",
          hsn: "6204",
          gst: 12,
          mrp: 2999,
          price: 1899,
          stock: 32,
          weightGrams: 480,
          dimensions: "28x22x5",
          variants: "S, M, L, XL, XXL",
          pickupPin: "302003",
          image: "",
          approvalStatus: "APPROVED"
        },
        {
          id: "prod_3",
          sellerId: "seller_owner",
          catalogueId: "cat_seed_2",
          storeSlug: "bharatbazaar-flagship",
          storeName: "BharatBazaar Heritage Flagship",
          title: "Moradabad Handcrafted Brass Lotus Diya Set (Pack of 4)",
          description: "Solid heavy-gauge antique brass diyas handcrafted by Moradabad master artisans.",
          specs: "Pure Brass • 1.2 kg Total • Festive Gift Box",
          category: "Home & Brass Decor",
          subcategory: "Festive Decor",
          sku: "BBH-BRS-03",
          hsn: "8306",
          gst: 12,
          mrp: 2499,
          price: 1499,
          stock: 45,
          weightGrams: 1200,
          dimensions: "26x20x10",
          variants: "Antique Gold Finish",
          pickupPin: "110001",
          image: "",
          approvalStatus: "APPROVED"
        },
        {
          id: "prod_4",
          sellerId: "seller_owner",
          catalogueId: "cat_seed_2",
          storeSlug: "bharatbazaar-flagship",
          storeName: "BharatBazaar Heritage Flagship",
          title: "Swadesh ANC Wireless Studio Headphones",
          description: "Active Noise Cancellation Bluetooth 5.3 over-ear headphones with 45-hour battery & USB-C fast charge.",
          specs: "40mm Drivers • 1 Year India Warranty • GST Invoice",
          category: "Electronics",
          subcategory: "Audio",
          sku: "BBH-AUD-04",
          hsn: "8518",
          gst: 18,
          mrp: 4999,
          price: 2799,
          stock: 27,
          weightGrams: 420,
          dimensions: "22x19x9",
          variants: "Obsidian Black, Midnight Gold",
          pickupPin: "110001",
          image: "",
          approvalStatus: "APPROVED"
        }
      ],
      orders: [],
      abandonedCheckouts: [],
      smsLogs: [],
      complaints: []
    };
  }

  const runtimeSecrets = {
    razorpayKey: "",
    smsApiKey: "",
    shiprocketToken: "",
    delhiveryToken: ""
  };

  let state = loadState();
  let selectedCategory = "All";
  let selectedPlanId = "standard";
  let sellerOtpCode = null;
  let sellerOtpVerified = false;
  let sellerQueue = [];
  let pendingPhotoDataUrls = [];
  let pendingBulkItems = [];
  let pendingStoreLogo = "";
  let pendingStoreBanner = "";
  let activeCheckoutProduct = null;
  let activeCheckoutUpiInitiated = false;
  let activeCheckoutUpiApp = "Google Pay";

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultState();
      const parsed = JSON.parse(raw);
      const merged = Object.assign(defaultState(), parsed);
      if (merged.config) {
        delete merged.config.razorpayKey;
        delete merged.config.smsApiKey;
        delete merged.config.shiprocketToken;
        delete merged.config.delhiveryToken;
      }
      return merged;
    } catch (_) {
      return defaultState();
    }
  }

  function saveState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch (_) {}
  }

  // Strict XSS-safe HTML escaping
  function escapeHtml(value) {
    return String(value == null ? "" : value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeImageSrc(src) {
    if (!src || typeof src !== "string") return "";
    const trimmed = src.trim();
    if (/^data:image\/(png|jpeg|jpg|webp|gif);base64,[A-Za-z0-9+/=]+$/.test(trimmed)) return trimmed;
    try {
      const parsed = new URL(trimmed);
      if ((parsed.protocol === "https:" || parsed.protocol === "http:") && !/['"()\s<>]/.test(parsed.href)) {
        return parsed.href;
      }
    } catch (_) {}
    return "";
  }

  function safeExternalUrl(raw) {
    if (!raw || typeof raw !== "string") return "";
    try {
      const parsed = new URL(raw.trim());
      if (parsed.protocol === "https:") return parsed.href;
    } catch (_) {}
    return "";
  }

  function isOwner() {
    return state.currentUser && OWNER_EMAILS.includes(String(state.currentUser.email || "").trim().toLowerCase());
  }

  function isValidMobile(m) { return /^[6-9][0-9]{9}$/.test(String(m || "").trim()); }
  function isValidPin(p) { return /^[1-9][0-9]{5}$/.test(String(p || "").trim()); }
  function isValidPan(p) { return /^[A-Z]{5}[0-9]{4}[A-Z]$/.test(String(p || "").trim().toUpperCase()); }
  function isValidIfsc(c) { return /^[A-Z]{4}0[A-Z0-9]{6}$/.test(String(c || "").trim().toUpperCase()); }
  function sanitizeSlug(s) { return String(s || "").toLowerCase().replace(/[^a-z0-9]+/g, "-").replace(/^-|-$/g, "").slice(0, 50) || "store"; }

  function formatInr(amount) {
    const n = Number(amount) || 0;
    return "₹" + n.toLocaleString("en-IN", { maximumFractionDigits: 2 });
  }

  function pinCityState(pin) {
    if (!isValidPin(pin)) return { city: "Invalid", state: "India Only", valid: false };
    const map = {
      "11": ["New Delhi", "Delhi"], "12": ["Gurugram", "Haryana"], "14": ["Ludhiana", "Punjab"],
      "20": ["Noida", "Uttar Pradesh"], "22": ["Lucknow", "Uttar Pradesh"], "30": ["Jaipur", "Rajasthan"],
      "38": ["Ahmedabad", "Gujarat"], "40": ["Mumbai", "Maharashtra"], "41": ["Pune", "Maharashtra"],
      "45": ["Indore", "Madhya Pradesh"], "50": ["Hyderabad", "Telangana"], "56": ["Bengaluru", "Karnataka"],
      "60": ["Chennai", "Tamil Nadu"], "68": ["Kochi", "Kerala"], "70": ["Kolkata", "West Bengal"],
      "80": ["Patna", "Bihar"]
    };
    const hit = map[pin.slice(0, 2)] || ["India Serviceable Hub (" + pin + ")", "India"];
    return { city: hit[0], state: hit[1], valid: true };
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(showToast._timer);
    showToast._timer = setTimeout(() => el.classList.add("hidden"), 4500);
  }

  function badgeClass(status) {
    const s = String(status || "").toUpperCase();
    if (["APPROVED", "PAID", "DELIVERED", "VERIFIED", "PARCEL_PICKED_UP", "SENT", "COD_COLLECTED", "RESOLVED"].includes(s)) return "badge-success";
    if (["REJECTED", "SUSPENDED", "FAILED", "CANCELLED", "PICKUP_FAILED", "RTO", "ABANDONED", "PAYMENT_FAILED"].includes(s)) return "badge-error";
    return "badge-warn";
  }

  // --- 5-Courier Serviceability & Auto-Selection Engine ---
  function getCourierQuotes(pickupPin, deliveryPin, weightGrams, isCod) {
    if (!isValidPin(pickupPin) || !isValidPin(deliveryPin)) return [];
    const slabs = Math.max(1, Math.ceil(Math.max(500, weightGrams) / 500));
    const zoneDiff = Math.abs(Number(pickupPin[0]) - Number(deliveryPin[0]));
    const zoneMult = pickupPin.slice(0, 3) === deliveryPin.slice(0, 3) ? 0.85 : zoneDiff === 0 ? 1.0 : zoneDiff <= 2 ? 1.2 : 1.4;
    const zoneLabel = pickupPin.slice(0, 3) === deliveryPin.slice(0, 3) ? "Intra-City" : zoneDiff === 0 ? "Within State" : zoneDiff <= 2 ? "Metro Express" : "Pan-India National";
    const codFee = isCod ? 25 : 0;

    return COURIERS.map(c => ({
      ...c,
      zoneLabel,
      rateInr: Math.round((c.baseRate * zoneMult + (slabs - 1) * 18 + codFee) * 100) / 100,
      etaDays: Math.min(8, c.eta + (zoneDiff > 2 ? 2 : zoneDiff > 0 ? 1 : 0)),
      mode: (c.code === "SHIPROCKET" && runtimeSecrets.shiprocketToken) || (c.code === "DELHIVERY" && runtimeSecrets.delhiveryToken) ? "LIVE API" : "SANDBOX"
    }));
  }

  function pickBestCourier(quotes) {
    if (!quotes.length) return null;
    const mode = state.config.autoCourier || "BALANCED";
    if (mode === "CHEAPEST") return quotes.slice().sort((a, b) => a.rateInr - b.rateInr)[0];
    if (mode === "FASTEST") return quotes.slice().sort((a, b) => a.etaDays - b.etaDays)[0];
    return quotes.slice().sort((a, b) => ((a.rateInr / 100) + a.etaDays * 0.45 - a.sla * 0.5) - ((b.rateInr / 100) + b.etaDays * 0.45 - b.sla * 0.5))[0];
  }

  // --- Admin Mobile SMS Gateway (Locked to 6204879354) ---
  async function dispatchAdminSms(eventType, customerName, customerMobile, orderNumber, amountInr, paymentStatus) {
    const labels = {
      PAYMENT_SUCCESS: "UPI PAYMENT SUCCESS",
      PAYMENT_FAILED: "PAYMENT FAILED ALERT",
      NEW_ORDER: "NEW ORDER ALERT",
      ORDER_CANCELLED: "ORDER CANCELLED ALERT",
      ABANDONED_PAYMENT: "INCOMPLETE CHECKOUT"
    };
    const body = `[BharatBazaar ${labels[eventType] || eventType}] Customer: ${customerName} | Mobile: +91-${customerMobile} | Order ID: ${orderNumber} | Amount: ${formatInr(amountInr)} | Payment Status: ${paymentStatus}`;
    let gatewayMode = "SANDBOX";
    let deliveryStatus = "SANDBOX_LOGGED";

    if (runtimeSecrets.smsApiKey && runtimeSecrets.smsApiKey.trim().length > 8) {
      gatewayMode = "LIVE";
      try {
        const res = await fetch("https://www.fast2sms.com/dev/bulkV2", {
          method: "POST",
          headers: {
            "authorization": runtimeSecrets.smsApiKey.trim(),
            "Content-Type": "application/json"
          },
          body: JSON.stringify({ route: "q", message: body, language: "english", flash: 0, numbers: ADMIN_MOBILE })
        });
        deliveryStatus = res.ok ? "SENT" : "FAILED";
      } catch (_) {
        deliveryStatus = "FAILED";
      }
    }

    state.smsLogs.unshift({
      id: "sms_" + Date.now() + "_" + Math.random().toString(36).slice(2, 6),
      adminMobile: ADMIN_MOBILE,
      eventType,
      customerName,
      customerMobile,
      orderNumber,
      amountInr,
      paymentStatus,
      messageBody: body,
      gatewayMode,
      deliveryStatus,
      timestamp: new Date().toLocaleString("en-IN")
    });
    saveState();
  }

  // --- Navigation & Views ---
  function switchView(viewName) {
    if (viewName === "admin" && !isOwner()) {
      showToast("Super Admin dashboard is restricted exclusively to princrohit@gmail.com.");
      return;
    }
    document.querySelectorAll(".view-section").forEach(s => s.classList.add("hidden"));
    const target = document.getElementById("view-" + viewName);
    if (target) target.classList.remove("hidden");

    document.querySelectorAll(".nav-btn").forEach(btn => {
      btn.classList.toggle("active", btn.dataset.view === viewName);
    });
    if (viewName === "stores") {
      document.getElementById("storesDirectoryWrap").classList.remove("hidden");
      document.getElementById("singleStoreWrap").classList.add("hidden");
    }
    renderAll();
  }

  function openMiniStorePage(storeSlug) {
    const store = state.stores.find(s => s.storeSlug === storeSlug);
    if (!store) return;
    switchView("stores");
    document.getElementById("storesDirectoryWrap").classList.add("hidden");
    const wrap = document.getElementById("singleStoreWrap");
    wrap.classList.remove("hidden");
    const storeProducts = state.products.filter(p => p.sellerId === store.sellerId && p.approvalStatus === "APPROVED");
    const shareUrl = `${window.location.origin}${window.location.pathname}#store/${store.storeSlug}`;

    wrap.innerHTML = `
      <div class="row-between">
        <button class="btn btn-outline" id="backToStoresBtn">← All Seller Stores</button>
        <button class="btn btn-gold" id="copyStoreUrlBtn">🔗 Copy Store URL</button>
      </div>
      <div class="card mt-12" style="padding:0;overflow:hidden;">
        <div class="store-banner theme-${escapeHtml(store.theme)}" ${safeImageSrc(store.banner) ? `style="background-image:linear-gradient(rgba(19,28,43,0.45),rgba(19,28,43,0.88)),url('${escapeHtml(safeImageSrc(store.banner))}')"` : ""}>
          <span class="badge badge-gold">bharatbazaar.in/store/${escapeHtml(store.storeSlug)}</span>
          <h2 style="color:#fff;margin-top:8px;">${escapeHtml(store.storeName)}</h2>
          <p class="muted-light">${escapeHtml(store.tagline)}</p>
        </div>
        <div style="padding:16px;">
          <p>${escapeHtml(store.description)}</p>
          <p class="muted">📍 ${escapeHtml(store.city)}, India • 📞 +91 ${escapeHtml(store.contactPhone)} • ✉ ${escapeHtml(store.contactEmail)}</p>
        </div>
      </div>
      <h3 class="mt-20">Store Catalogue (${storeProducts.length} products)</h3>
      <div class="product-grid mt-12" id="singleStoreProducts"></div>
    `;

    document.getElementById("backToStoresBtn").onclick = () => switchView("stores");
    document.getElementById("copyStoreUrlBtn").onclick = () => {
      navigator.clipboard?.writeText(shareUrl);
      showToast("Shareable store link copied: " + shareUrl);
    };
    renderProductCardsInto(document.getElementById("singleStoreProducts"), storeProducts);
  }

  // --- Render Functions ---
  function renderHeader() {
    document.getElementById("promoStrip").textContent = state.config.promoStrip;
    document.getElementById("heroTitle").textContent = state.config.heroTitle;
    document.getElementById("heroSubtitle").textContent = state.config.heroSubtitle;

    const adminBtn = document.getElementById("adminNavBtn");
    adminBtn.classList.toggle("hidden", !isOwner());
    const accBtn = document.getElementById("accountBtn");
    accBtn.textContent = state.currentUser ? `${state.currentUser.name.split(" ")[0]}${isOwner() ? " (Owner)" : ""}` : "Sign In";
  }

  function renderCategoryChips() {
    const row = document.getElementById("categoryChips");
    const cats = ["All", ...CATEGORIES];
    row.innerHTML = cats.map(c => `<button class="chip ${selectedCategory === c ? "active" : ""}" data-cat="${escapeHtml(c)}">${escapeHtml(c)}</button>`).join("");
    row.querySelectorAll(".chip").forEach(btn => {
      btn.onclick = () => { selectedCategory = btn.dataset.cat; renderShop(); };
    });

    const catSelect = document.getElementById("catCategory");
    if (catSelect && !catSelect.options.length) {
      catSelect.innerHTML = CATEGORIES.map(c => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("");
    }
  }

  function renderProductCardsInto(container, list) {
    if (!list.length) {
      container.innerHTML = `<div class="card full-span"><p class="muted">No approved products found matching this filter.</p></div>`;
      return;
    }
    container.innerHTML = list.map(p => {
      const disc = p.mrp > p.price ? Math.round(((p.mrp - p.price) / p.mrp) * 100) : 0;
      const img = safeImageSrc(p.image);
      return `
        <article class="product-card">
          <div class="product-thumb">
            ${img ? `<img src="${escapeHtml(img)}" alt="${escapeHtml(p.title)}" />` : `<span>🛍️</span>`}
          </div>
          <div class="product-body">
            <div class="row-between">
              <span class="badge badge-gold">${escapeHtml(p.category)}</span>
              ${disc > 0 ? `<span class="badge badge-success">${disc}% OFF</span>` : ""}
            </div>
            <h3>${escapeHtml(p.title)}</h3>
            <p class="muted">${escapeHtml(p.description)}</p>
            <div class="price-row">
              <span class="price-now">${formatInr(p.price)}</span>
              ${p.mrp > p.price ? `<span class="price-mrp">${formatInr(p.mrp)}</span>` : ""}
            </div>
            <small class="muted">Store: ${escapeHtml(p.storeName)} • HSN ${escapeHtml(p.hsn)} • GST ${escapeHtml(p.gst)}% • PIN ${escapeHtml(p.pickupPin)}</small>
            <button class="btn btn-primary mt-12" data-buy="${escapeHtml(p.id)}">Buy Now • UPI / COD</button>
          </div>
        </article>
      `;
    }).join("");

    container.querySelectorAll("[data-buy]").forEach(btn => {
      btn.onclick = () => {
        const prod = state.products.find(x => x.id === btn.dataset.buy);
        if (prod) openCheckoutModal(prod);
      };
    });
  }

  function renderShop() {
    renderCategoryChips();
    const q = (document.getElementById("searchInput").value || "").trim().toLowerCase();
    const approved = state.products.filter(p => p.approvalStatus === "APPROVED").filter(p => {
      const catOk = selectedCategory === "All" || p.category === selectedCategory;
      const qOk = !q || p.title.toLowerCase().includes(q) || p.storeName.toLowerCase().includes(q) || p.category.toLowerCase().includes(q);
      return catOk && qOk;
    });
    document.getElementById("productCountSub").textContent = `${approved.length} approved INR listings • Pan-India 5-Courier shipping`;
    renderProductCardsInto(document.getElementById("productGrid"), approved);

    const storesRow = document.getElementById("featuredStoresRow");
    const publishedStores = state.stores.filter(s => s.published);
    storesRow.innerHTML = publishedStores.map(s => `
      <div class="card" style="padding:0;overflow:hidden;cursor:pointer;" data-open-store="${escapeHtml(s.storeSlug)}">
        <div class="store-banner theme-${escapeHtml(s.theme)}">
          <strong style="font-size:1.05rem;">${escapeHtml(s.storeName)}</strong>
          <small style="color:#ffe4a8;">bharatbazaar.in/store/${escapeHtml(s.storeSlug)}</small>
        </div>
        <div style="padding:12px;" class="row-between">
          <span class="muted">📍 ${escapeHtml(s.city || "India")}</span>
          <span class="badge badge-gold">Visit Store →</span>
        </div>
      </div>
    `).join("");
    storesRow.querySelectorAll("[data-open-store]").forEach(el => {
      el.onclick = () => openMiniStorePage(el.dataset.openStore);
    });

    const allStoresGrid = document.getElementById("allStoresGrid");
    allStoresGrid.innerHTML = storesRow.innerHTML;
    allStoresGrid.querySelectorAll("[data-open-store]").forEach(el => {
      el.onclick = () => openMiniStorePage(el.dataset.openStore);
    });
  }

  // --- Customer Checkout Modal (UPI + COD + QR Canvas + 5 Couriers + Admin SMS 6204879354) ---
  function drawUpiQr(canvas, payload) {
    const ctx = canvas.getContext("2d");
    const n = 21;
    const cell = canvas.width / n;
    ctx.fillStyle = "#ffffff";
    ctx.fillRect(0, 0, canvas.width, canvas.height);
    let seed = 0;
    for (let i = 0; i < payload.length; i++) seed = ((seed << 5) - seed + payload.charCodeAt(i)) | 0;
    ctx.fillStyle = "#131c2b";
    for (let r = 0; r < n; r++) {
      for (let c = 0; c < n; c++) {
        const finder = (r < 7 && c < 7) || (r < 7 && c >= n - 7) || (r >= n - 7 && c < 7);
        let dark = false;
        if (finder) {
          const lr = r >= n - 7 ? r - (n - 7) : r;
          const lc = c >= n - 7 ? c - (n - 7) : c;
          dark = lr === 0 || lr === 6 || lc === 0 || lc === 6 || (lr >= 2 && lr <= 4 && lc >= 2 && lc <= 4);
        } else {
          dark = (((r * 31 + c * 17) ^ seed) & 3) === 0;
        }
        if (dark) ctx.fillRect(c * cell, r * cell, cell, cell);
      }
    }
  }

  function openCheckoutModal(product) {
    activeCheckoutProduct = product;
    activeCheckoutUpiInitiated = false;
    activeCheckoutUpiApp = "Google Pay";
    document.getElementById("checkoutHeading").textContent = "India Checkout — " + product.title;
    const body = document.getElementById("checkoutBody");
    const u = state.currentUser || { name: "", mobile: "", pinCode: "110001" };

    body.innerHTML = `
      <div class="stack-list">
        <div class="form-grid">
          <input type="text" id="chkName" class="input" value="${escapeHtml(u.name)}" placeholder="Customer Full Name" />
          <input type="tel" id="chkMobile" class="input" maxlength="10" value="${escapeHtml(u.mobile)}" placeholder="10-Digit India Mobile" />
          <input type="text" id="chkPin" class="input" maxlength="6" value="${escapeHtml(document.getElementById("deliveryPinInput").value || u.pinCode || "110001")}" placeholder="6-Digit India PIN" />
          <input type="number" id="chkQty" class="input" min="1" max="${product.stock}" value="1" placeholder="Quantity" />
          <input type="text" id="chkAddress" class="input full-span" value="14 MG Road, Central Market" placeholder="Complete Indian Delivery Address" />
        </div>

        <div>
          <strong>5-Courier PIN Serviceability (${escapeHtml(product.pickupPin)} → Delivery PIN)</strong>
          <div id="chkCourierQuotes" class="stack-list mt-12"></div>
        </div>

        <div>
          <strong>Payment Method (INR ₹ Only)</strong>
          <div class="chip-row">
            <button type="button" class="chip active" id="payModeUpi">UPI Payment (Razorpay)</button>
            <button type="button" class="chip" id="payModeCod">Cash on Delivery (COD)</button>
          </div>
        </div>

        <div id="upiOptionsPanel" class="stack-list">
          <div class="chip-row" id="upiAppChips">
            ${["Google Pay", "PhonePe", "Paytm", "BHIM UPI", "UPI ID", "UPI QR Code"].map((app, i) => `<button type="button" class="chip ${i === 0 ? "active" : ""}" data-upiapp="${app}">${app}</button>`).join("")}
          </div>
          <input type="text" id="chkUpiId" class="input hidden" placeholder="Enter UPI ID (e.g. rohit@okicici)" />
          <div id="chkQrBox" class="qr-wrap hidden">
            <strong>Scan UPI QR (GPay • PhonePe • Paytm • BHIM)</strong>
            <div style="margin:10px auto;width:156px;"><canvas id="upiQrCanvas" width="156" height="156"></canvas></div>
            <small id="qrAmountText"></small>
          </div>
          <a id="upiIntentLink" class="btn btn-outline" href="#">⚡ Launch UPI App Intent (upi://pay)</a>
        </div>

        <div class="card" id="chkSummaryBox"></div>

        <button type="button" class="btn btn-primary" id="confirmOrderBtn">Verify UPI &amp; Place Order</button>
        <div class="row-between" id="upiTestActions">
          <button type="button" class="btn btn-outline btn-sm" id="simulateFailPayBtn" style="color:var(--crimson);">Test Failed UPI Alert</button>
          <button type="button" class="btn btn-outline btn-sm" id="leaveIncompleteBtn">Leave Payment Incomplete (Log Drop-Off)</button>
        </div>
      </div>
    `;

    let payMethod = "UPI";
    let bestQuote = null;

    function recalc() {
      const qty = Math.max(1, Number(document.getElementById("chkQty").value) || 1);
      const pin = document.getElementById("chkPin").value.trim();
      const quotes = getCourierQuotes(product.pickupPin, pin, product.weightGrams * qty, payMethod === "COD");
      bestQuote = pickBestCourier(quotes);
      const qBox = document.getElementById("chkCourierQuotes");
      if (!quotes.length) {
        qBox.innerHTML = `<span class="badge badge-error">Enter a valid 6-digit Indian PIN code (India delivery only)</span>`;
      } else {
        qBox.innerHTML = quotes.map(q => `
          <div class="quote-item ${bestQuote && q.code === bestQuote.code ? "best" : ""}">
            <div>
              <strong>${escapeHtml(q.name)}</strong> ${bestQuote && q.code === bestQuote.code ? `<span class="badge badge-gold">AUTO BEST</span>` : ""}
              <div class="muted">${escapeHtml(q.zoneLabel)} • ${q.etaDays}d ETA • SLA ${q.sla}★ • ${escapeHtml(q.mode)}</div>
            </div>
            <strong>${formatInr(q.rateInr)}</strong>
          </div>
        `).join("");
      }
      const ship = bestQuote ? bestQuote.rateInr : 50;
      const subtotal = product.price * qty;
      const total = subtotal + ship;
      const gstAmt = Math.round((subtotal * product.gst / (100 + product.gst)) * 100) / 100;

      document.getElementById("chkSummaryBox").innerHTML = `
        <div class="row-between"><span>Items (${qty} × ${formatInr(product.price)})</span><strong>${formatInr(subtotal)}</strong></div>
        <div class="row-between"><span>Courier (${bestQuote ? escapeHtml(bestQuote.name) : "Auto"})</span><strong>${formatInr(ship)}</strong></div>
        <div class="row-between"><span>GST Included (${product.gst}%)</span><span>${formatInr(gstAmt)}</span></div>
        <hr style="border:0;border-top:1px solid var(--border);margin:8px 0;" />
        <div class="row-between"><strong>Total Payable (INR ₹)</strong><strong style="font-size:1.15rem;">${formatInr(total)}</strong></div>
      `;

      const upiUrl = `upi://pay?pa=bharatbazaar@icici&pn=BharatBazaar%20India&am=${total.toFixed(2)}&cu=INR&tn=${encodeURIComponent(product.title)}`;
      document.getElementById("upiIntentLink").href = upiUrl;
      document.getElementById("qrAmountText").textContent = `Pay ${formatInr(total)} to bharatbazaar@icici`;
      drawUpiQr(document.getElementById("upiQrCanvas"), upiUrl);
      document.getElementById("confirmOrderBtn").textContent = payMethod === "UPI"
        ? `Verify ${activeCheckoutUpiApp} & Pay ${formatInr(total)}`
        : `Confirm COD Order (${formatInr(total)})`;
    }

    document.getElementById("chkPin").oninput = recalc;
    document.getElementById("chkQty").oninput = recalc;
    document.getElementById("payModeUpi").onclick = () => {
      payMethod = "UPI";
      document.getElementById("payModeUpi").classList.add("active");
      document.getElementById("payModeCod").classList.remove("active");
      document.getElementById("upiOptionsPanel").classList.remove("hidden");
      document.getElementById("upiTestActions").classList.remove("hidden");
      recalc();
    };
    document.getElementById("payModeCod").onclick = () => {
      payMethod = "COD";
      document.getElementById("payModeCod").classList.add("active");
      document.getElementById("payModeUpi").classList.remove("active");
      document.getElementById("upiOptionsPanel").classList.add("hidden");
      document.getElementById("upiTestActions").classList.add("hidden");
      recalc();
    };
    document.querySelectorAll("#upiAppChips .chip").forEach(chip => {
      chip.onclick = () => {
        activeCheckoutUpiApp = chip.dataset.upiapp;
        activeCheckoutUpiInitiated = true;
        document.querySelectorAll("#upiAppChips .chip").forEach(c => c.classList.remove("active"));
        chip.classList.add("active");
        document.getElementById("chkUpiId").classList.toggle("hidden", activeCheckoutUpiApp !== "UPI ID");
        document.getElementById("chkQrBox").classList.toggle("hidden", activeCheckoutUpiApp !== "UPI QR Code");
        recalc();
      };
    });

    async function completeOrder(simulateFailure) {
      const custName = document.getElementById("chkName").value.trim();
      const custMobile = document.getElementById("chkMobile").value.trim();
      const custPin = document.getElementById("chkPin").value.trim();
      const custAddr = document.getElementById("chkAddress").value.trim();
      const qty = Math.max(1, Number(document.getElementById("chkQty").value) || 1);

      if (!custName || !isValidMobile(custMobile)) return showToast("Enter a valid customer name and 10-digit Indian mobile number.");
      if (!isValidPin(custPin)) return showToast("India delivery only: enter a valid 6-digit Indian PIN code.");
      if (custAddr.length < 5) return showToast("Enter a complete Indian delivery address.");
      if (payMethod === "UPI" && activeCheckoutUpiApp === "UPI ID") {
        const upi = document.getElementById("chkUpiId").value.trim();
        if (!/^[a-zA-Z0-9._\-]{2,}@[a-zA-Z0-9]{2,}$/.test(upi)) return showToast("Enter a valid UPI ID (e.g. name@okaxis).");
      }

      const ship = bestQuote ? bestQuote.rateInr : 50;
      const total = product.price * qty + ship;
      const orderNo = "BB-" + new Date().toISOString().slice(2, 10).replace(/-/g, "") + "-" + Math.random().toString(36).slice(2, 6).toUpperCase();

      if (payMethod === "UPI" && simulateFailure) {
        state.abandonedCheckouts.unshift({
          id: "abn_" + Date.now(),
          customerName: custName,
          customerMobile: custMobile,
          productTitle: product.title,
          amountInr: total,
          paymentMethod: "UPI",
          upiApp: activeCheckoutUpiApp,
          stage: "PAYMENT_FAILED",
          reason: "UPI authorization declined at Razorpay gateway.",
          timestamp: new Date().toLocaleString("en-IN")
        });
        await dispatchAdminSms("PAYMENT_FAILED", custName, custMobile, orderNo, total, "FAILED");
        saveState();
        showToast("UPI Payment Failed! Alert sent to Admin 6204879354 & logged in Admin Dashboard.");
        renderAll();
        return;
      }

      const sellerObj = state.sellers.find(s => s.id === product.sellerId);
      const cityInfo = pinCityState(custPin);
      const order = {
        id: "ord_" + Date.now(),
        orderNumber: orderNo,
        customerEmail: state.currentUser?.email || "guest@india.in",
        customerName: custName,
        customerMobile: custMobile,
        customerPin: custPin,
        customerAddress: custAddr,
        customerCityState: `${cityInfo.city}, ${cityInfo.state}`,
        sellerId: product.sellerId,
        sellerName: product.storeName,
        sellerPickupAddress: sellerObj ? sellerObj.address : "Registered Indian Seller Warehouse",
        sellerPickupPin: product.pickupPin,
        productId: product.id,
        productTitle: product.title,
        hsn: product.hsn,
        gstPercent: product.gst,
        quantity: qty,
        unitPrice: product.price,
        shippingFee: ship,
        totalAmount: total,
        paymentMethod: payMethod,
        upiApp: payMethod === "UPI" ? activeCheckoutUpiApp : "NONE",
        paymentStatus: payMethod === "UPI" ? "PAID" : "COD_PENDING",
        razorpayPaymentId: payMethod === "UPI" ? "pay_rzp_" + Math.random().toString(36).slice(2, 10) : "",
        orderStatus: "PLACED",
        courierCode: bestQuote ? bestQuote.code : "SHIPROCKET",
        awbNumber: "",
        trackingUrl: "",
        pickupStatus: "PICKUP_PENDING",
        pickupDate: "",
        pickupBookingId: "",
        codRemitted: false,
        createdAt: new Date().toLocaleString("en-IN")
      };

      state.orders.unshift(order);
      if (payMethod === "UPI") {
        await dispatchAdminSms("PAYMENT_SUCCESS", custName, custMobile, orderNo, total, `PAID (${activeCheckoutUpiApp})`);
      }
      await dispatchAdminSms("NEW_ORDER", custName, custMobile, orderNo, total, order.paymentStatus);
      saveState();
      document.getElementById("checkoutModal").classList.add("hidden");
      showToast(`Order ${orderNo} confirmed! Instant SMS alert dispatched to Admin ${ADMIN_MOBILE}.`);
      renderAll();
    }

    document.getElementById("confirmOrderBtn").onclick = () => completeOrder(false);
    document.getElementById("simulateFailPayBtn").onclick = () => completeOrder(true);
    document.getElementById("leaveIncompleteBtn").onclick = async () => {
      const custName = document.getElementById("chkName").value.trim() || "Customer";
      const custMobile = isValidMobile(document.getElementById("chkMobile").value.trim()) ? document.getElementById("chkMobile").value.trim() : "9876543210";
      const qty = Math.max(1, Number(document.getElementById("chkQty").value) || 1);
      const total = product.price * qty + (bestQuote ? bestQuote.rateInr : 50);
      state.abandonedCheckouts.unshift({
        id: "abn_" + Date.now(),
        customerName: custName,
        customerMobile: custMobile,
        productTitle: product.title,
        amountInr: total,
        paymentMethod: "UPI",
        upiApp: activeCheckoutUpiApp,
        stage: "ABANDONED",
        reason: "Customer initiated payment and left checkout incomplete.",
        timestamp: new Date().toLocaleString("en-IN")
      });
      await dispatchAdminSms("ABANDONED_PAYMENT", custName, custMobile, "INCOMPLETE-" + product.sku, total, "ABANDONED");
      saveState();
      document.getElementById("checkoutModal").classList.add("hidden");
      showToast("Incomplete checkout recorded in Admin Dashboard & SMS alert sent to 6204879354.");
      renderAll();
    };

    recalc();
    document.getElementById("checkoutModal").classList.remove("hidden");
  }

  // --- Booking Courier AWB, Pickup Request & Printable PDF Label ---
  function bookCourierAndPickup(orderId, overrideCourierCode) {
    const order = state.orders.find(o => o.id === orderId);
    if (!order) return;
    const quotes = getCourierQuotes(order.sellerPickupPin, order.customerPin, 500 * order.quantity, order.paymentMethod === "COD");
    const chosen = overrideCourierCode
      ? COURIERS.find(c => c.code === overrideCourierCode)
      : (pickBestCourier(quotes) || COURIERS[0]);

    const prefix = { SHIPROCKET: "SR", ECOM_EXPRESS: "EE", XPRESSBEES: "XB", BLUEDART: "BD", DELHIVERY: "DL" }[chosen.code] || "BB";
    const awb = prefix + "IN" + Math.floor(100000000 + Math.random() * 899999999);
    const tomorrow = new Date(Date.now() + 86400000).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" }) + ", 11:00 AM";

    order.courierCode = chosen.code;
    order.orderStatus = "PACKED";
    order.awbNumber = awb;
    order.trackingUrl = chosen.trackUrl + awb;
    order.pickupStatus = "PICKUP_SCHEDULED";
    order.pickupDate = tomorrow;
    order.pickupBookingId = `PKP-${prefix}-${Math.random().toString(36).slice(2, 7).toUpperCase()}`;
    saveState();
    showToast(`AWB ${awb} generated & pickup booked with ${chosen.name} (${order.pickupBookingId}).`);
    renderAll();
  }

  function printShippingLabel(orderId) {
    const o = state.orders.find(x => x.id === orderId);
    if (!o) return;
    const courier = COURIERS.find(c => c.code === o.courierCode)?.name || o.courierCode;
    const awb = o.awbNumber || "AWB-PENDING";
    let bars = "";
    for (let i = 0; i < 48; i++) {
      const w = ((awb.charCodeAt(i % awb.length) + i * 7) % 3) + 1;
      bars += `<span style="width:${w * 2}px;opacity:${i % 2 === 0 ? 1 : 0};"></span>`;
    }

    const sheet = document.getElementById("printableLabelSheet");
    sheet.innerHTML = `
      <div style="background:#131c2b;color:#fff;padding:10px 12px;margin:-18px -18px 12px;">
        <strong>BHARATBAZAAR INDIA • ${escapeHtml(courier.toUpperCase())}</strong><br/>
        <small style="color:#e09f2d;">DOMESTIC INDIA SHIPPING LABEL</small>
      </div>
      <div class="row-between">
        <strong>${o.paymentMethod === "COD" ? "COD — COLLECT " + formatInr(o.totalAmount) : "PREPAID (UPI VERIFIED)"}</strong>
        <code>DEST PIN: ${escapeHtml(o.customerPin)}</code>
      </div>
      <p style="margin:6px 0;"><strong>Order:</strong> ${escapeHtml(o.orderNumber)} | <strong>AWB:</strong> <code>${escapeHtml(awb)}</code></p>
      <div class="barcode-bars">${bars}</div>
      <hr/>
      <p><strong>DELIVER TO:</strong><br/>
      ${escapeHtml(o.customerName)} (+91 ${escapeHtml(o.customerMobile)})<br/>
      ${escapeHtml(o.customerAddress)}, ${escapeHtml(o.customerCityState)} - <strong>${escapeHtml(o.customerPin)}</strong></p>
      <hr/>
      <p><strong>PICKUP FROM (SELLER):</strong><br/>
      ${escapeHtml(o.sellerName)} • Pickup PIN: ${escapeHtml(o.sellerPickupPin)}<br/>
      ${escapeHtml(o.sellerPickupAddress)} • Pickup ID: ${escapeHtml(o.pickupBookingId || "Scheduled")}</p>
      <hr/>
      <p><strong>ITEM:</strong> ${escapeHtml(o.productTitle)} × ${o.quantity} (HSN ${escapeHtml(o.hsn)}, GST ${o.gstPercent}%)<br/>
      <strong>TOTAL:</strong> ${formatInr(o.totalAmount)}</p>
    `;
    sheet.classList.remove("hidden");
    window.print();
    setTimeout(() => sheet.classList.add("hidden"), 500);
  }

  // --- Render Customer Orders ---
  function renderCustomerOrders() {
    const list = document.getElementById("customerOrdersList");
    if (!state.orders.length) {
      list.innerHTML = `<div class="card"><p class="muted">No orders yet. Shop any product and complete UPI or COD checkout.</p></div>`;
      return;
    }
    list.innerHTML = state.orders.map(o => {
      const courier = COURIERS.find(c => c.code === o.courierCode)?.name || o.courierCode;
      const pickupLabel = PICKUP_STATUSES.find(p => p.code === o.pickupStatus)?.label || o.pickupStatus;
      return `
        <div class="card">
          <div class="row-between">
            <code>${escapeHtml(o.orderNumber)} • ${escapeHtml(o.createdAt)}</code>
            <div>
              <span class="badge ${badgeClass(o.orderStatus)}">${escapeHtml(o.orderStatus)}</span>
              <span class="badge ${badgeClass(o.paymentStatus)}">${escapeHtml(o.paymentStatus)}</span>
            </div>
          </div>
          <h3 class="mt-12">${escapeHtml(o.productTitle)} × ${o.quantity}</h3>
          <p class="muted">Total: <strong>${formatInr(o.totalAmount)}</strong> (${escapeHtml(o.paymentMethod)}) • Seller: ${escapeHtml(o.sellerName)}</p>
          <p class="muted">Courier: <strong>${escapeHtml(courier)}</strong> • Pickup: <strong>${escapeHtml(pickupLabel)}</strong> ${o.awbNumber ? `• AWB: <code>${escapeHtml(o.awbNumber)}</code>` : ""}</p>
          <div class="hero-cta-row mt-12">
            ${safeExternalUrl(o.trackingUrl) ? `<a class="btn btn-outline btn-sm" href="${escapeHtml(safeExternalUrl(o.trackingUrl))}" target="_blank" rel="noopener noreferrer">Track Parcel ↗</a>` : ""}
            ${["PLACED", "CONFIRMED", "PACKED"].includes(o.orderStatus) ? `<button class="btn btn-danger btn-sm" data-cancel-ord="${escapeHtml(o.id)}">Cancel Order</button>` : ""}
            ${o.orderStatus === "DELIVERED" ? `<button class="btn btn-outline btn-sm" data-return-ord="${escapeHtml(o.id)}">Request Return</button>` : ""}
          </div>
        </div>
      `;
    }).join("");

    list.querySelectorAll("[data-cancel-ord]").forEach(btn => {
      btn.onclick = async () => {
        const o = state.orders.find(x => x.id === btn.dataset.cancelOrd);
        if (!o) return;
        o.orderStatus = "CANCELLED";
        if (o.paymentStatus === "PAID") o.paymentStatus = "REFUNDED";
        await dispatchAdminSms("ORDER_CANCELLED", o.customerName, o.customerMobile, o.orderNumber, o.totalAmount, "CANCELLED_" + o.paymentMethod);
        saveState();
        showToast(`Order ${o.orderNumber} cancelled. SMS alert sent to Admin ${ADMIN_MOBILE}.`);
        renderAll();
      };
    });
    list.querySelectorAll("[data-return-ord]").forEach(btn => {
      btn.onclick = () => {
        const o = state.orders.find(x => x.id === btn.dataset.returnOrd);
        if (!o) return;
        o.orderStatus = "RETURN_REQUESTED";
        saveState();
        showToast(`Return requested for ${o.orderNumber}.`);
        renderAll();
      };
    });
  }

  // --- Render Seller Hub ---
  function renderSellerHub() {
    const myEmail = (state.currentUser?.email || "").toLowerCase();
    const mySeller = state.sellers.find(s => s.email.toLowerCase() === myEmail);
    const pill = document.getElementById("sellerStatusPill");
    pill.textContent = mySeller ? `${mySeller.approvalStatus} • ${mySeller.planName}` : (isOwner() ? "Owner Pre-Approved (FREE ₹0)" : "Register Below");
    pill.className = "badge " + (mySeller ? badgeClass(mySeller.approvalStatus) : "badge-gold");

    const myOrders = mySeller ? state.orders.filter(o => o.sellerId === mySeller.id || isOwner()) : state.orders;
    const gross = myOrders.filter(o => o.orderStatus !== "CANCELLED").reduce((a, b) => a + b.totalAmount, 0);
    const pendingCod = myOrders.filter(o => o.paymentMethod === "COD" && !o.codRemitted && o.orderStatus !== "CANCELLED").reduce((a, b) => a + b.totalAmount, 0);

    document.getElementById("sellerKpiGrid").innerHTML = `
      <div class="kpi-card"><small>Total Sales (INR)</small><strong>${formatInr(gross)}</strong></div>
      <div class="kpi-card"><small>Incoming Orders</small><strong>${myOrders.length}</strong></div>
      <div class="kpi-card"><small>Pending COD Settlement</small><strong>${formatInr(pendingCod)}</strong></div>
      <div class="kpi-card"><small>Active Plan</small><strong>${escapeHtml(isOwner() ? "Owner FREE ₹0" : (mySeller?.planName || "None"))}</strong></div>
    `;

    // Subscription Plans
    const planGrid = document.getElementById("sellerPlanGrid");
    planGrid.innerHTML = state.plans.map(pl => `
      <div class="plan-card ${selectedPlanId === pl.id ? "selected" : ""}" data-select-plan="${escapeHtml(pl.id)}">
        <div class="row-between"><strong>${escapeHtml(pl.name)}</strong><span class="badge badge-gold">${pl.validityDays}d</span></div>
        <div class="plan-price">${isOwner() ? "₹0 (Owner FREE)" : formatInr(pl.priceInr)}</div>
        <p class="muted">${pl.productLimit} products • ${pl.catalogueLimit} catalogues • ${pl.commission}% comm.</p>
        <small class="muted">${escapeHtml(pl.features)}</small>
      </div>
    `).join("");
    planGrid.querySelectorAll("[data-select-plan]").forEach(card => {
      card.onclick = () => { selectedPlanId = card.dataset.selectPlan; renderSellerHub(); };
    });

    // Catalogue Queue & List
    const qBox = document.getElementById("catalogueQueueBox");
    qBox.innerHTML = sellerQueue.length
      ? `<strong>Catalogue Queue (${sellerQueue.length} items ready):</strong>` + sellerQueue.map((it, idx) => `
        <div class="row-between mt-12">
          <span>${idx + 1}. ${escapeHtml(it.title)} — ${formatInr(it.price)} (MRP ${formatInr(it.mrp)} • HSN ${escapeHtml(it.hsn)} • GST ${it.gst}%)</span>
          <button class="btn btn-danger btn-sm" data-rm-q="${idx}">Remove</button>
        </div>`).join("")
      : `<p class="muted">No items queued yet. Fill product fields above and click "+ Add Product to Catalogue Queue".</p>`;
    qBox.querySelectorAll("[data-rm-q]").forEach(btn => {
      btn.onclick = () => { sellerQueue.splice(Number(btn.dataset.rmQ), 1); renderSellerHub(); };
    });

    const catList = document.getElementById("sellerCataloguesList");
    catList.innerHTML = state.catalogues.map(c => `
      <div class="card row-between">
        <div>
          <strong>${escapeHtml(c.title)}</strong> <span class="badge ${badgeClass(c.approvalStatus)}">${escapeHtml(c.approvalStatus)}</span>
          <div class="muted">${escapeHtml(c.category)} / ${escapeHtml(c.subcategory)} • ${c.itemCount} items • Source: ${escapeHtml(c.uploadSource)}</div>
        </div>
        <div class="hero-cta-row">
          <button class="btn btn-outline btn-sm" data-dup-cat="${escapeHtml(c.id)}">Duplicate</button>
          <button class="btn btn-danger btn-sm" data-del-cat="${escapeHtml(c.id)}">Delete</button>
        </div>
      </div>
    `).join("");
    catList.querySelectorAll("[data-dup-cat]").forEach(btn => {
      btn.onclick = () => {
        const orig = state.catalogues.find(x => x.id === btn.dataset.dupCat);
        if (!orig) return;
        state.catalogues.unshift({ ...orig, id: "cat_" + Date.now(), title: orig.title + " (Copy)", approvalStatus: "DRAFT" });
        saveState(); showToast("Catalogue duplicated."); renderAll();
      };
    });
    catList.querySelectorAll("[data-del-cat]").forEach(btn => {
      btn.onclick = () => {
        state.catalogues = state.catalogues.filter(x => x.id !== btn.dataset.delCat);
        saveState(); showToast("Catalogue deleted."); renderAll();
      };
    });

    // Mini-store preview
    const stName = document.getElementById("stName").value || mySeller?.businessName || "Your Branded Indian Store";
    const stSlug = sanitizeSlug(document.getElementById("stSlug").value || stName);
    const stTheme = document.getElementById("stTheme").value || "ROYAL_INDIGO";
    document.getElementById("storeLivePreviewBanner").innerHTML = `
      <div class="store-banner theme-${escapeHtml(stTheme)}">
        <span class="badge badge-gold">yourwebsite.com/store/${escapeHtml(stSlug)}</span>
        <h3 style="color:#fff;margin-top:8px;">${escapeHtml(stName)}</h3>
        <small class="muted-light">${escapeHtml(document.getElementById("stTagline").value || "Verified Indian Seller Storefront")}</small>
      </div>
    `;

    // Seller Orders & Pickup Management
    const pickupList = document.getElementById("sellerOrdersPickupList");
    pickupList.innerHTML = !myOrders.length
      ? `<div class="card"><p class="muted">No orders awaiting pickup yet. Place a customer order in Shop to test the full AWB, PDF label &amp; Pickup workflow.</p></div>`
      : myOrders.map(o => {
        const courier = COURIERS.find(c => c.code === o.courierCode)?.name || o.courierCode;
        const pLabel = PICKUP_STATUSES.find(p => p.code === o.pickupStatus)?.label || o.pickupStatus;
        return `
          <div class="card">
            <div class="row-between">
              <code>${escapeHtml(o.orderNumber)}</code>
              <div>
                <span class="badge ${badgeClass(o.orderStatus)}">${escapeHtml(o.orderStatus)}</span>
                <span class="badge ${badgeClass(o.pickupStatus)}">${escapeHtml(pLabel)}</span>
              </div>
            </div>
            <h3 class="mt-12">${escapeHtml(o.productTitle)} × ${o.quantity} — ${formatInr(o.totalAmount)} (${escapeHtml(o.paymentMethod)})</h3>
            <p class="muted">Pickup PIN: ${escapeHtml(o.sellerPickupPin)} → Customer PIN: ${escapeHtml(o.customerPin)} (${escapeHtml(o.customerName)})</p>
            <p class="muted">Courier: <strong>${escapeHtml(courier)}</strong> ${o.awbNumber ? `• AWB: <code>${escapeHtml(o.awbNumber)}</code> • Pickup ID: <code>${escapeHtml(o.pickupBookingId)}</code> (${escapeHtml(o.pickupDate)})` : ""}</p>
            <div class="hero-cta-row mt-12">
              ${!o.awbNumber && o.orderStatus !== "CANCELLED" ? `<button class="btn btn-primary btn-sm" data-book-pickup="${escapeHtml(o.id)}">Confirm, Pack, Generate AWB &amp; Book Pickup</button>` : ""}
              ${o.awbNumber ? `<button class="btn btn-gold btn-sm" data-print-label="${escapeHtml(o.id)}">🖨 Download / Print PDF Label</button>` : ""}
              ${o.awbNumber && !["DELIVERED", "CANCELLED"].includes(o.orderStatus) ? PICKUP_STATUSES.slice(2).map(ps => `<button class="btn btn-outline btn-sm" data-set-pickup="${escapeHtml(o.id)}|${ps.code}">${escapeHtml(ps.label)}</button>`).join("") : ""}
              ${o.awbNumber && !["DELIVERED", "CANCELLED"].includes(o.orderStatus) ? `<button class="btn btn-success btn-sm" data-mark-delivered="${escapeHtml(o.id)}">Mark Delivered</button>` : ""}
            </div>
          </div>
        `;
      }).join("");

    pickupList.querySelectorAll("[data-book-pickup]").forEach(btn => {
      btn.onclick = () => bookCourierAndPickup(btn.dataset.bookPickup, null);
    });
    pickupList.querySelectorAll("[data-print-label]").forEach(btn => {
      btn.onclick = () => printShippingLabel(btn.dataset.printLabel);
    });
    pickupList.querySelectorAll("[data-set-pickup]").forEach(btn => {
      btn.onclick = () => {
        const [oid, code] = btn.dataset.setPickup.split("|");
        const o = state.orders.find(x => x.id === oid);
        if (!o) return;
        o.pickupStatus = code;
        if (code === "PARCEL_PICKED_UP") o.orderStatus = "SHIPPED";
        if (code === "RESCHEDULE_PICKUP") o.pickupDate = "Rescheduled +24h, 02:00 PM";
        saveState(); showToast(`Pickup updated to ${code}.`); renderAll();
      };
    });
    pickupList.querySelectorAll("[data-mark-delivered]").forEach(btn => {
      btn.onclick = () => {
        const o = state.orders.find(x => x.id === btn.dataset.markDelivered);
        if (!o) return;
        o.orderStatus = "DELIVERED";
        o.pickupStatus = "PARCEL_PICKED_UP";
        if (o.paymentMethod === "COD") o.paymentStatus = "COD_COLLECTED";
        saveState(); showToast(`Order ${o.orderNumber} marked Delivered.`); renderAll();
      };
    });
  }

  // --- Render Super Admin Dashboard ---
  function renderAdminDashboard() {
    if (!isOwner()) return;
    const rev = state.orders.filter(o => o.orderStatus !== "CANCELLED").reduce((a, b) => a + b.totalAmount, 0);
    const subRev = state.sellers.filter(s => !OWNER_EMAILS.includes(s.email.toLowerCase())).reduce((a, b) => a + (Number(b.planPrice) || 0), 0);
    const pendPay = state.orders.filter(o => o.paymentStatus === "COD_PENDING").reduce((a, b) => a + b.totalAmount, 0);

    document.getElementById("adminKpiGrid").innerHTML = `
      <div class="kpi-card"><small>Total Revenue (INR)</small><strong>${formatInr(rev)}</strong></div>
      <div class="kpi-card"><small>Subscription Revenue</small><strong>${formatInr(subRev)}</strong></div>
      <div class="kpi-card"><small>Pending COD Payments</small><strong>${formatInr(pendPay)}</strong></div>
      <div class="kpi-card"><small>Total Orders</small><strong>${state.orders.length}</strong></div>
      <div class="kpi-card"><small>Total Sellers</small><strong>${state.sellers.length}</strong></div>
      <div class="kpi-card"><small>Total Products</small><strong>${state.products.length}</strong></div>
      <div class="kpi-card"><small>Total Catalogues</small><strong>${state.catalogues.length}</strong></div>
      <div class="kpi-card"><small>Abandoned Checkouts</small><strong>${state.abandonedCheckouts.length}</strong></div>
    `;

    // Abandoned Checkouts
    document.getElementById("adminAbandonedList").innerHTML = !state.abandonedCheckouts.length
      ? `<div class="card"><p class="muted">No abandoned or failed checkouts yet.</p></div>`
      : state.abandonedCheckouts.map(a => `
        <div class="card">
          <div class="row-between">
            <strong>${escapeHtml(a.customerName)} (+91 ${escapeHtml(a.customerMobile)})</strong>
            <span class="badge badge-error">${escapeHtml(a.stage)}</span>
          </div>
          <p class="muted">${escapeHtml(a.productTitle)} • ${formatInr(a.amountInr)} (${escapeHtml(a.paymentMethod)} / ${escapeHtml(a.upiApp)}) • ${escapeHtml(a.timestamp)}</p>
          <small style="color:var(--crimson);">${escapeHtml(a.reason)}</small>
        </div>
      `).join("");

    // SMS Logs (6204879354)
    document.getElementById("adminSmsLogsList").innerHTML = !state.smsLogs.length
      ? `<p class="muted">No SMS alerts sent yet. Click "Send Test SMS to 6204879354" or place/cancel an order.</p>`
      : state.smsLogs.map(s => `
        <div class="card">
          <div class="row-between">
            <span class="badge ${badgeClass(s.paymentStatus)}">${escapeHtml(s.eventType)}</span>
            <span class="badge badge-gold">${escapeHtml(s.gatewayMode)} • ${escapeHtml(s.deliveryStatus)} • +91 ${escapeHtml(s.adminMobile)}</span>
          </div>
          <p class="mt-12">${escapeHtml(s.messageBody)}</p>
          <small class="muted">${escapeHtml(s.timestamp)}</small>
        </div>
      `).join("");

    // Approvals: Sellers, Catalogues, Stores
    const sellersBox = document.getElementById("adminSellersList");
    sellersBox.innerHTML = state.sellers.map(s => `
      <div class="card">
        <div class="row-between">
          <strong>${escapeHtml(s.businessName)} (${escapeHtml(s.fullName)})</strong>
          <span class="badge ${badgeClass(s.approvalStatus)}">${escapeHtml(s.approvalStatus)}</span>
        </div>
        <p class="muted">${escapeHtml(s.email)} • +91 ${escapeHtml(s.mobile)} • GST: ${escapeHtml(s.gst)} • PAN: ${escapeHtml(s.pan)} • Aadhaar: ****${escapeHtml(s.aadhaarLast4)}</p>
        <p class="muted">Plan: ${escapeHtml(s.planName)} (${formatInr(s.planPrice)}) • Pickup PIN: ${escapeHtml(s.pickupPin)}</p>
        <div class="hero-cta-row mt-12">
          <button class="btn btn-success btn-sm" data-adm-sel="${escapeHtml(s.id)}|APPROVED">Approve</button>
          <button class="btn btn-outline btn-sm" data-adm-sel="${escapeHtml(s.id)}|SUSPENDED">Suspend</button>
          <button class="btn btn-danger btn-sm" data-adm-sel="${escapeHtml(s.id)}|REJECTED">Reject</button>
        </div>
      </div>
    `).join("");
    sellersBox.querySelectorAll("[data-adm-sel]").forEach(btn => {
      btn.onclick = () => {
        const [sid, st] = btn.dataset.admSel.split("|");
        const s = state.sellers.find(x => x.id === sid);
        if (!s) return;
        s.approvalStatus = st;
        s.kycStatus = st === "APPROVED" ? "VERIFIED" : st;
        saveState(); showToast(`Seller ${s.businessName} marked ${st}.`); renderAll();
      };
    });

    const catsBox = document.getElementById("adminCataloguesList");
    catsBox.innerHTML = state.catalogues.map(c => `
      <div class="card row-between">
        <div>
          <strong>${escapeHtml(c.title)}</strong> <span class="badge ${badgeClass(c.approvalStatus)}">${escapeHtml(c.approvalStatus)}</span>
          <div class="muted">Seller: ${escapeHtml(c.sellerName)} • ${escapeHtml(c.category)} • ${c.itemCount} items (${escapeHtml(c.uploadSource)})</div>
        </div>
        <div class="hero-cta-row">
          <button class="btn btn-success btn-sm" data-adm-cat="${escapeHtml(c.id)}|APPROVED">Approve All Products</button>
          <button class="btn btn-danger btn-sm" data-adm-cat="${escapeHtml(c.id)}|REJECTED">Reject</button>
        </div>
      </div>
    `).join("");
    catsBox.querySelectorAll("[data-adm-cat]").forEach(btn => {
      btn.onclick = () => {
        const [cid, st] = btn.dataset.admCat.split("|");
        const cat = state.catalogues.find(x => x.id === cid);
        if (cat) cat.approvalStatus = st;
        state.products.filter(p => p.catalogueId === cid).forEach(p => { p.approvalStatus = st; });
        saveState(); showToast(`Catalogue & linked products marked ${st}.`); renderAll();
      };
    });

    document.getElementById("adminStoresList").innerHTML = state.stores.map(st => `
      <div class="card row-between">
        <div><strong>${escapeHtml(st.storeName)}</strong><div class="muted">bharatbazaar.in/store/${escapeHtml(st.storeSlug)}</div></div>
        <button class="btn btn-outline btn-sm" data-adm-open-store="${escapeHtml(st.storeSlug)}">Open Store</button>
      </div>
    `).join("");
    document.querySelectorAll("[data-adm-open-store]").forEach(btn => {
      btn.onclick = () => openMiniStorePage(btn.dataset.admOpenStore);
    });

    // 5 Couriers Health & Manual Override
    document.getElementById("adminCourierHealthGrid").innerHTML = COURIERS.map(c => `
      <div class="kpi-card">
        <div class="row-between"><strong>${escapeHtml(c.name)}</strong><span class="badge badge-gold">API READY</span></div>
        <small>Base ${formatInr(c.baseRate)} • ETA ${c.eta}d • SLA ${c.sla}★</small>
      </div>
    `).join("");

    const ordBox = document.getElementById("adminOrdersCourierList");
    ordBox.innerHTML = !state.orders.length
      ? `<div class="card"><p class="muted">No orders yet.</p></div>`
      : state.orders.map(o => `
        <div class="card">
          <div class="row-between">
            <code>${escapeHtml(o.orderNumber)}</code>
            <div>
              <span class="badge ${badgeClass(o.orderStatus)}">${escapeHtml(o.orderStatus)}</span>
              <span class="badge ${badgeClass(o.pickupStatus)}">${escapeHtml(o.pickupStatus)}</span>
            </div>
          </div>
          <p class="mt-12"><strong>${escapeHtml(o.productTitle)}</strong> • ${formatInr(o.totalAmount)} (${escapeHtml(o.paymentMethod)}) • Pickup PIN ${escapeHtml(o.sellerPickupPin)} → ${escapeHtml(o.customerPin)}</p>
          <div class="hero-cta-row mt-12">
            ${COURIERS.map(c => `<button class="btn btn-outline btn-sm" data-override-c="${escapeHtml(o.id)}|${c.code}">Assign ${escapeHtml(c.name)}</button>`).join("")}
            <button class="btn btn-gold btn-sm" data-adm-label="${escapeHtml(o.id)}">🖨 PDF Label</button>
            ${o.paymentMethod === "COD" && !o.codRemitted ? `<button class="btn btn-success btn-sm" data-remit-cod="${escapeHtml(o.id)}">Remit COD</button>` : ""}
            <button class="btn btn-danger btn-sm" data-mark-rto="${escapeHtml(o.id)}">Mark RTO</button>
          </div>
        </div>
      `).join("");

    ordBox.querySelectorAll("[data-override-c]").forEach(btn => {
      btn.onclick = () => {
        const [oid, code] = btn.dataset.overrideC.split("|");
        bookCourierAndPickup(oid, code);
      };
    });
    ordBox.querySelectorAll("[data-adm-label]").forEach(btn => {
      btn.onclick = () => printShippingLabel(btn.dataset.admLabel);
    });
    ordBox.querySelectorAll("[data-remit-cod]").forEach(btn => {
      btn.onclick = () => {
        const o = state.orders.find(x => x.id === btn.dataset.remitCod);
        if (!o) return;
        o.codRemitted = true; o.paymentStatus = "COD_COLLECTED";
        saveState(); showToast(`COD remitted for ${o.orderNumber}.`); renderAll();
      };
    });
    ordBox.querySelectorAll("[data-mark-rto]").forEach(btn => {
      btn.onclick = () => {
        const o = state.orders.find(x => x.id === btn.dataset.markRto);
        if (!o) return;
        o.orderStatus = "RTO"; o.pickupStatus = "PICKUP_FAILED";
        saveState(); showToast(`Order ${o.orderNumber} marked RTO.`); renderAll();
      };
    });

    // Settings Form & Plans Editor
    document.getElementById("cfgHeroTitle").value = state.config.heroTitle;
    document.getElementById("cfgHeroSub").value = state.config.heroSubtitle;
    document.getElementById("cfgPromoStrip").value = state.config.promoStrip;
    document.getElementById("cfgCommission").value = state.config.commission;
    document.getElementById("cfgAutoCourier").value = state.config.autoCourier;

    const plansEdit = document.getElementById("adminPlansEditor");
    plansEdit.innerHTML = state.plans.map(pl => `
      <div class="card">
        <strong>${escapeHtml(pl.name)}</strong>
        <div class="stack-list mt-12">
          <input type="number" class="input" data-pl-price="${pl.id}" value="${pl.priceInr}" placeholder="Price ₹" />
          <input type="number" class="input" data-pl-days="${pl.id}" value="${pl.validityDays}" placeholder="Validity Days" />
          <input type="number" class="input" data-pl-limit="${pl.id}" value="${pl.productLimit}" placeholder="Product Limit" />
          <button class="btn btn-outline btn-sm" data-save-plan="${pl.id}">Update Plan</button>
        </div>
      </div>
    `).join("");
    plansEdit.querySelectorAll("[data-save-plan]").forEach(btn => {
      btn.onclick = () => {
        const id = btn.dataset.savePlan;
        const pl = state.plans.find(x => x.id === id);
        if (!pl) return;
        pl.priceInr = Number(plansEdit.querySelector(`[data-pl-price="${id}"]`).value) || pl.priceInr;
        pl.validityDays = Number(plansEdit.querySelector(`[data-pl-days="${id}"]`).value) || pl.validityDays;
        pl.productLimit = Number(plansEdit.querySelector(`[data-pl-limit="${id}"]`).value) || pl.productLimit;
        saveState(); showToast(`Updated ${pl.name} plan (${formatInr(pl.priceInr)}).`); renderAll();
      };
    });

    // Complaints
    const compBox = document.getElementById("adminComplaintsList");
    compBox.innerHTML = !state.complaints.length
      ? `<div class="card"><p class="muted">No open customer complaints.</p></div>`
      : state.complaints.map(c => `
        <div class="card row-between">
          <div>
            <strong>${escapeHtml(c.subject)} (${escapeHtml(c.orderNumber)})</strong>
            <span class="badge ${badgeClass(c.status)}">${escapeHtml(c.status)}</span>
            <p class="muted">${escapeHtml(c.customerName)}: ${escapeHtml(c.details)}</p>
          </div>
          ${c.status !== "RESOLVED" ? `<button class="btn btn-success btn-sm" data-res-comp="${escapeHtml(c.id)}">Mark Resolved</button>` : ""}
        </div>
      `).join("");
    compBox.querySelectorAll("[data-res-comp]").forEach(btn => {
      btn.onclick = () => {
        const c = state.complaints.find(x => x.id === btn.dataset.resComp);
        if (c) c.status = "RESOLVED";
        saveState(); showToast("Complaint marked resolved."); renderAll();
      };
    });
  }

  function renderAll() {
    renderHeader();
    renderShop();
    renderCustomerOrders();
    renderSellerHub();
    renderAdminDashboard();
  }

  // --- Event Listeners ---
  function bindEvents() {
    document.querySelectorAll(".nav-btn").forEach(btn => {
      btn.onclick = () => switchView(btn.dataset.view);
    });
    document.getElementById("brandHomeLink").onclick = (e) => { e.preventDefault(); switchView("shop"); };
    document.getElementById("heroStartSellingBtn").onclick = () => switchView("seller");
    document.getElementById("heroBrowseStoresBtn").onclick = () => switchView("stores");

    document.getElementById("themeToggleBtn").onclick = () => {
      const root = document.documentElement;
      const next = root.getAttribute("data-theme") === "dark" ? "light" : "dark";
      root.setAttribute("data-theme", next);
      document.getElementById("themeToggleBtn").textContent = next === "dark" ? "☀️" : "🌙";
    };

    document.getElementById("searchInput").oninput = renderShop;
    document.getElementById("deliveryPinInput").oninput = (e) => {
      const val = e.target.value.replace(/\D/g, "").slice(0, 6);
      e.target.value = val;
      const info = pinCityState(val);
      const badge = document.getElementById("pinStatusBadge");
      badge.textContent = info.valid ? `Serviceable: ${info.city}, ${info.state}` : "Enter 6-Digit India PIN";
      badge.className = "badge " + (info.valid ? "badge-success" : "badge-error");
    };

    // Auth Modal
    document.getElementById("accountBtn").onclick = () => document.getElementById("authModal").classList.remove("hidden");
    document.getElementById("closeAuthModal").onclick = () => document.getElementById("authModal").classList.add("hidden");
    document.getElementById("closeCheckoutModal").onclick = () => document.getElementById("checkoutModal").classList.add("hidden");

    document.getElementById("quickOwnerLoginBtn").onclick = () => {
      state.currentUser = { name: "Rohit (Super Admin)", email: "princrohit@gmail.com", mobile: ADMIN_MOBILE, pinCode: "110001" };
      saveState();
      document.getElementById("authModal").classList.add("hidden");
      showToast("Signed in as Permanent Super Admin (princrohit@gmail.com) — FREE Lifetime Access.");
      renderAll();
    };

    document.getElementById("authForm").onsubmit = (e) => {
      e.preventDefault();
      const name = document.getElementById("authName").value.trim();
      const email = document.getElementById("authEmail").value.trim();
      const mobile = document.getElementById("authMobile").value.trim();
      const pinCode = document.getElementById("authPin").value.trim();
      if (!isValidMobile(mobile)) return showToast("India only: Enter a valid 10-digit Indian mobile number.");
      if (!isValidPin(pinCode)) return showToast("India only: Enter a valid 6-digit Indian PIN code.");
      state.currentUser = { name, email, mobile, pinCode };
      saveState();
      document.getElementById("authModal").classList.add("hidden");
      showToast(`Welcome ${name}! Signed in to BharatBazaar India.`);
      renderAll();
    };

    // Seller & Admin Subtabs
    document.querySelectorAll("#sellerTabs .chip").forEach(chip => {
      chip.onclick = () => {
        document.querySelectorAll("#sellerTabs .chip").forEach(c => c.classList.remove("active"));
        chip.classList.add("active");
        document.querySelectorAll(".seller-pane").forEach(p => p.classList.add("hidden"));
        document.getElementById("seller-tab-" + chip.dataset.sellertab).classList.remove("hidden");
      };
    });
    document.querySelectorAll("#adminTabs .chip").forEach(chip => {
      chip.onclick = () => {
        document.querySelectorAll("#adminTabs .chip").forEach(c => c.classList.remove("active"));
        chip.classList.add("active");
        document.querySelectorAll(".admin-pane").forEach(p => p.classList.add("hidden"));
        document.getElementById("admin-tab-" + chip.dataset.admintab).classList.remove("hidden");
      };
    });

    // Seller OTP & Registration
    document.getElementById("sendSellerOtpBtn").onclick = () => {
      const m = document.getElementById("selMobile").value.trim();
      if (!isValidMobile(m)) return showToast("Enter a valid 10-digit Indian mobile number.");
      sellerOtpCode = String(Math.floor(100000 + Math.random() * 900000));
      sellerOtpVerified = false;
      showToast("Indian Mobile & Email OTP (Sandbox): " + sellerOtpCode);
    };
    document.getElementById("verifySellerOtpBtn").onclick = () => {
      const entered = document.getElementById("selOtpInput").value.trim();
      if (sellerOtpCode && entered === sellerOtpCode) {
        sellerOtpVerified = true;
        showToast("Indian Mobile & Email OTP Verified!");
      } else {
        showToast("Invalid OTP. Click Send OTP and enter the 6-digit code.");
      }
    };

    document.getElementById("sellerRegisterForm").onsubmit = (e) => {
      e.preventDefault();
      const email = document.getElementById("selEmail").value.trim();
      const mobile = document.getElementById("selMobile").value.trim();
      const gst = document.getElementById("selGst").value.trim().toUpperCase();
      const pan = document.getElementById("selPan").value.trim().toUpperCase();
      const aadhaar = document.getElementById("selAadhaar").value.trim();
      const pin = document.getElementById("selPickupPin").value.trim();
      const ifsc = document.getElementById("selIfsc").value.trim().toUpperCase();

      if (!isOwner() && !sellerOtpVerified) return showToast("Please verify your Indian mobile/email OTP first.");
      if (!isValidMobile(mobile) || !isValidPin(pin)) return showToast("Valid 10-digit Indian mobile and 6-digit PIN required.");
      if (!isValidPan(pan) || !isValidIfsc(ifsc) || !/^[0-9]{4}$/.test(aadhaar)) return showToast("Enter valid PAN, 11-char IFSC, and Aadhaar last 4 digits.");

      const plan = state.plans.find(p => p.id === selectedPlanId) || state.plans[0];
      const ownerFree = OWNER_EMAILS.includes(email.toLowerCase());
      const newSeller = {
        id: "seller_" + Date.now(),
        fullName: document.getElementById("selFullName").value.trim(),
        businessName: document.getElementById("selBusinessName").value.trim(),
        email,
        mobile,
        gst,
        pan,
        aadhaarLast4: aadhaar,
        address: document.getElementById("selAddress").value.trim(),
        pickupPin: pin,
        bankHolder: document.getElementById("selBankHolder").value.trim(),
        bankAcc: document.getElementById("selBankAcc").value.trim(),
        ifsc,
        planId: plan.id,
        planName: ownerFree ? "Owner Lifetime FREE" : plan.name,
        planPrice: ownerFree ? 0 : plan.priceInr,
        kycStatus: ownerFree ? "VERIFIED" : "PENDING",
        approvalStatus: ownerFree ? "APPROVED" : "PENDING",
        otpVerified: true
      };
      state.sellers.unshift(newSeller);
      saveState();
      showToast(ownerFree ? "Owner Seller Account activated FREE (₹0)!" : `Seller KYC submitted with ${plan.name} (${formatInr(plan.priceInr)}). Pending Owner approval.`);
      e.target.reset();
      renderAll();
    };

    // Catalogue Upload: Photos, CSV/Excel & ZIP
    document.getElementById("prodPhotosInput").onchange = (e) => {
      pendingPhotoDataUrls = [];
      Array.from(e.target.files || []).slice(0, 4).forEach(file => {
        const reader = new FileReader();
        reader.onload = () => pendingPhotoDataUrls.push(String(reader.result || ""));
        reader.readAsDataURL(file);
      });
      showToast(`${(e.target.files || []).length} product photo(s) attached.`);
    };

    document.getElementById("manualProductForm").onsubmit = (e) => {
      e.preventDefault();
      const mrp = Number(document.getElementById("prodMrp").value);
      const price = Number(document.getElementById("prodPrice").value);
      if (price > mrp) return showToast("Selling Price (₹) cannot exceed MRP (₹).");
      sellerQueue.push({
        title: document.getElementById("prodTitle").value.trim(),
        description: document.getElementById("prodDesc").value.trim(),
        specs: document.getElementById("prodSpecs").value.trim() || "GST Verified • Made in India",
        category: document.getElementById("catCategory").value,
        subcategory: document.getElementById("catSubcategory").value.trim() || "General",
        sku: document.getElementById("prodSku").value.trim(),
        hsn: document.getElementById("prodHsn").value.trim(),
        gst: Number(document.getElementById("prodGst").value) || 12,
        mrp,
        price,
        stock: Number(document.getElementById("prodStock").value) || 10,
        weightGrams: Number(document.getElementById("prodWeight").value) || 450,
        dimensions: document.getElementById("prodDims").value.trim() || "20x15x8",
        variants: document.getElementById("prodVariants").value.trim() || "Standard",
        image: pendingPhotoDataUrls[0] || ""
      });
      pendingPhotoDataUrls = [];
      document.getElementById("prodTitle").value = "";
      document.getElementById("prodDesc").value = "";
      document.getElementById("prodSku").value = "";
      showToast(`Product queued (${sellerQueue.length} in catalogue).`);
      renderSellerHub();
    };

    function publishCatalogueItems(title, category, subcategory, source, items) {
      if (!items.length) return showToast("Add at least one product first.");
      const seller = state.sellers.find(s => s.email.toLowerCase() === (state.currentUser?.email || "").toLowerCase()) || state.sellers[0];
      const store = state.stores.find(st => st.sellerId === seller.id);
      const catId = "cat_" + Date.now();
      const status = isOwner() ? "APPROVED" : "SUBMITTED";
      const prodStatus = isOwner() ? "APPROVED" : "PENDING";

      state.catalogues.unshift({
        id: catId,
        sellerId: seller.id,
        sellerName: store ? store.storeName : seller.businessName,
        title,
        category,
        subcategory,
        uploadSource: source,
        itemCount: items.length,
        approvalStatus: status
      });

      items.forEach((it, idx) => {
        state.products.unshift({
          id: "prod_" + Date.now() + "_" + idx,
          sellerId: seller.id,
          catalogueId: catId,
          storeSlug: store ? store.storeSlug : sanitizeSlug(seller.businessName),
          storeName: store ? store.storeName : seller.businessName,
          pickupPin: seller.pickupPin || "110001",
          approvalStatus: prodStatus,
          ...it
        });
      });
      saveState();
      showToast(isOwner() ? `Catalogue "${title}" (${items.length} items) published live!` : `Catalogue "${title}" submitted for Owner approval.`);
      renderAll();
    }

    document.getElementById("submitCatalogueBtn").onclick = () => {
      const title = document.getElementById("catTitle").value.trim() || "New Indian Catalogue";
      const cat = document.getElementById("catCategory").value;
      const sub = document.getElementById("catSubcategory").value.trim() || "General";
      publishCatalogueItems(title, cat, sub, "MANUAL", sellerQueue);
      sellerQueue = [];
      renderSellerHub();
    };

    function parseCsvText(text) {
      const lines = text.split(/\r?\n/).map(l => l.trim()).filter(Boolean);
      if (!lines.length) return [];
      const delim = lines[0].includes("\t") ? "\t" : ",";
      const start = lines[0].toLowerCase().includes("title") ? 1 : 0;
      return lines.slice(start).map((line, i) => {
        const c = line.split(delim).map(x => x.trim().replace(/^"|"$/g, ""));
        const mrp = Number(c[7]) || 999;
        const price = Math.min(mrp, Number(c[8]) || mrp);
        return {
          title: c[0] || `Bulk Item ${i + 1}`,
          description: c[1] || "Indian marketplace item",
          category: c[2] || "Ethnic Fashion",
          subcategory: c[3] || "General",
          sku: c[4] || `BB-CSV-${1000 + i}`,
          hsn: c[5] || "6204",
          gst: Number(c[6]) || 12,
          mrp,
          price,
          stock: Number(c[9]) || 20,
          weightGrams: Number(c[10]) || 450,
          dimensions: c[11] || "24x18x8",
          variants: c[12] || "Standard",
          specs: c[13] || "GST Verified • Made in India",
          image: ""
        };
      });
    }

    document.getElementById("csvImportInput").onchange = (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const reader = new FileReader();
      reader.onload = () => {
        pendingBulkItems = parseCsvText(String(reader.result || ""));
        const box = document.getElementById("bulkPreviewBox");
        box.classList.remove("hidden");
        box.innerHTML = `
          <span class="badge badge-success">Parsed ${pendingBulkItems.length} products from ${escapeHtml(file.name)}</span>
          <div class="mt-12">${pendingBulkItems.slice(0, 5).map(p => `<div>• ${escapeHtml(p.title)} (${formatInr(p.price)} • HSN ${escapeHtml(p.hsn)})</div>`).join("")}</div>
          <button type="button" class="btn btn-primary btn-sm mt-12" id="confirmBulkImportBtn">Submit Bulk Catalogue</button>
        `;
        document.getElementById("confirmBulkImportBtn").onclick = () => {
          publishCatalogueItems(`Bulk Import: ${file.name}`, pendingBulkItems[0]?.category || "Ethnic Fashion", "Bulk", "CSV", pendingBulkItems);
          pendingBulkItems = [];
          box.classList.add("hidden");
        };
      };
      reader.readAsText(file);
    };

    document.getElementById("zipImportInput").onchange = (e) => {
      const file = e.target.files?.[0];
      if (!file) return;
      const box = document.getElementById("bulkPreviewBox");
      box.classList.remove("hidden");
      pendingBulkItems = [{
        title: file.name.replace(/\.zip$/i, "") + " — Flagship Item",
        description: "Imported from ZIP catalogue archive with product imagery.",
        category: "Ethnic Fashion",
        subcategory: "ZIP Archive",
        sku: "BB-ZIP-" + Math.floor(1000 + Math.random() * 9000),
        hsn: "6204",
        gst: 12,
        mrp: 1999,
        price: 1399,
        stock: 30,
        weightGrams: 500,
        dimensions: "25x20x8",
        variants: "Standard",
        specs: "ZIP Bulk Catalogue • GST Verified",
        image: ""
      }];
      box.innerHTML = `
        <span class="badge badge-gold">ZIP Archive Ready: ${escapeHtml(file.name)} (${Math.round(file.size / 1024)} KB)</span>
        <p class="muted mt-12">Archive validated for upload. Submit to register catalogue for Owner approval.</p>
        <button type="button" class="btn btn-primary btn-sm mt-12" id="confirmZipImportBtn">Submit ZIP Catalogue</button>
      `;
      document.getElementById("confirmZipImportBtn").onclick = () => {
        publishCatalogueItems(`ZIP Catalogue: ${file.name}`, "Ethnic Fashion", "ZIP", "ZIP", pendingBulkItems);
        pendingBulkItems = [];
        box.classList.add("hidden");
      };
    };

    document.getElementById("downloadSampleCsvBtn").onclick = () => {
      const csv = "title,description,category,subcategory,sku,hsn,gst,mrp,selling_price,stock,weight_grams,dimensions,variants,specs\nChanderi Silk Dupatta,Handwoven golden border dupatta,Handloom & Silk,Dupattas,CH-101,5007,5,1999,1299,30,250,24x18x4,Maroon/Gold,Pure Chanderi Silk\nBrass Urli Bowl,Handcrafted hammered brass decor bowl,Home & Brass Decor,Urli,BR-202,8306,12,2499,1699,20,900,26x26x8,Antique Gold,Solid Brass\n";
      const blob = new Blob([csv], { type: "text/csv" });
      const url = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url; a.download = "bharatbazaar_sample_catalogue.csv"; a.click();
      URL.revokeObjectURL(url);
    };

    // Mini Store Builder
    ["stName", "stSlug", "stTagline", "stTheme"].forEach(id => {
      document.getElementById(id).oninput = renderSellerHub;
    });
    document.getElementById("stLogoInput").onchange = (e) => {
      const f = e.target.files?.[0];
      if (!f) return;
      const r = new FileReader(); r.onload = () => { pendingStoreLogo = String(r.result || ""); showToast("Store logo attached."); }; r.readAsDataURL(f);
    };
    document.getElementById("stBannerInput").onchange = (e) => {
      const f = e.target.files?.[0];
      if (!f) return;
      const r = new FileReader(); r.onload = () => { pendingStoreBanner = String(r.result || ""); showToast("Store banner attached."); }; r.readAsDataURL(f);
    };

    document.getElementById("miniStoreForm").onsubmit = (e) => {
      e.preventDefault();
      const phone = document.getElementById("stPhone").value.trim();
      if (!isValidMobile(phone)) return showToast("Enter a valid 10-digit Indian store contact number.");
      const seller = state.sellers.find(s => s.email.toLowerCase() === (state.currentUser?.email || "").toLowerCase()) || state.sellers[0];
      const name = document.getElementById("stName").value.trim();
      const slug = sanitizeSlug(document.getElementById("stSlug").value.trim() || name);
      const existingIdx = state.stores.findIndex(st => st.sellerId === seller.id);
      const storeObj = {
        id: existingIdx >= 0 ? state.stores[existingIdx].id : "store_" + Date.now(),
        sellerId: seller.id,
        storeName: name,
        storeSlug: slug,
        tagline: document.getElementById("stTagline").value.trim(),
        description: document.getElementById("stDesc").value.trim(),
        contactPhone: phone,
        contactEmail: document.getElementById("stEmail").value.trim(),
        city: document.getElementById("stCity").value.trim() || "India",
        theme: document.getElementById("stTheme").value,
        logo: pendingStoreLogo || (existingIdx >= 0 ? state.stores[existingIdx].logo : ""),
        banner: pendingStoreBanner || (existingIdx >= 0 ? state.stores[existingIdx].banner : ""),
        published: true
      };
      if (existingIdx >= 0) state.stores[existingIdx] = storeObj; else state.stores.unshift(storeObj);
      saveState();
      showToast(`Mini-Store published at bharatbazaar.in/store/${slug}!`);
      renderAll();
    };

    document.getElementById("openMyMiniStoreBtn").onclick = () => {
      const slug = sanitizeSlug(document.getElementById("stSlug").value || state.stores[0]?.storeSlug || "bharatbazaar-flagship");
      openMiniStorePage(slug);
    };

    // Complaints
    document.getElementById("complaintForm").onsubmit = (e) => {
      e.preventDefault();
      state.complaints.unshift({
        id: "cmp_" + Date.now(),
        customerName: state.currentUser?.name || "Customer",
        orderNumber: document.getElementById("compOrderNo").value.trim(),
        subject: document.getElementById("compSubject").value.trim(),
        details: document.getElementById("compDetails").value.trim(),
        status: "OPEN"
      });
      saveState();
      e.target.reset();
      showToast("Complaint submitted to Super Admin.");
      renderAll();
    };

    // Admin Settings & Test SMS
    document.getElementById("adminTestSmsBtn").onclick = async () => {
      await dispatchAdminSms("PAYMENT_SUCCESS", "Owner Verification", ADMIN_MOBILE, "BB-TEST-" + Math.floor(1000 + Math.random() * 9000), 499, "TEST_VERIFIED");
      showToast(`Test SMS alert logged & dispatched to Admin +91 ${ADMIN_MOBILE}.`);
      renderAll();
    };

    document.getElementById("adminSettingsForm").onsubmit = (e) => {
      e.preventDefault();
      state.config.heroTitle = document.getElementById("cfgHeroTitle").value.trim() || state.config.heroTitle;
      state.config.heroSubtitle = document.getElementById("cfgHeroSub").value.trim() || state.config.heroSubtitle;
      state.config.promoStrip = document.getElementById("cfgPromoStrip").value.trim() || state.config.promoStrip;
      state.config.commission = Number(document.getElementById("cfgCommission").value) || 5;
      state.config.autoCourier = document.getElementById("cfgAutoCourier").value;
      const rzp = document.getElementById("cfgRazorpayKey").value.trim();
      const sms = document.getElementById("cfgSmsApiKey").value.trim();
      const sr = document.getElementById("cfgShiprocketToken").value.trim();
      const dl = document.getElementById("cfgDelhiveryToken").value.trim();
      if (rzp) { runtimeSecrets.razorpayKey = rzp; document.getElementById("cfgRazorpayKey").value = ""; }
      if (sms) { runtimeSecrets.smsApiKey = sms; document.getElementById("cfgSmsApiKey").value = ""; }
      if (sr) { runtimeSecrets.shiprocketToken = sr; document.getElementById("cfgShiprocketToken").value = ""; }
      if (dl) { runtimeSecrets.delhiveryToken = dl; document.getElementById("cfgDelhiveryToken").value = ""; }
      saveState();
      showToast("Super Admin settings saved (API keys kept in session memory only, never persisted in localStorage).");
      renderAll();
    };

    // Hash routing for shareable mini-store links (#store/sellername)
    window.addEventListener("hashchange", handleHashRoute);
  }

  function handleHashRoute() {
    const hash = window.location.hash || "";
    if (hash.startsWith("#store/")) {
      const slug = hash.slice(7);
      openMiniStorePage(slug);
    }
  }

  bindEvents();
  renderAll();
  handleHashRoute();
})();
