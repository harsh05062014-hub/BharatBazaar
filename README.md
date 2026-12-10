# BharatBazaar India — Multi-Vendor E-Commerce Marketplace (INR ₹)

Pure static HTML, CSS, and Vanilla JavaScript website (no React, no build step) + Android app.

## GitHub पर Website Public कैसे करें (3 आसान स्टेप्स)

1. AI Studio के ऊपर **Settings / Export** मेन्यू से **Push to GitHub** करें (या **Download ZIP** करके अपनी नई GitHub repository में `index.html`, `docs/styles.css`, `docs/app.js` अपलोड करें)।
2. अपनी GitHub repository में जाएं → **Settings** → **Pages**।
3. **Build and deployment → Source** में **Deploy from a branch** चुनें, **Branch: `main`** और **Folder: `/ (root)`** (या **`/docs`**) चुनकर **Save** दबाएं।

1–2 मिनट में आपकी वेबसाइट इस लिंक पर लाइव हो जाएगी:
`https://<your-github-username>.github.io/<your-repository-name>/`

---

## Website Files Included
- `index.html` — Root entry page (works with GitHub Pages default `/ (root)`)
- `docs/index.html` — Alternate entry page (works with GitHub Pages `/docs` folder)
- `docs/styles.css` — Complete White & Dark responsive stylesheet + Printable Shipping Label CSS
- `docs/app.js` — Complete Vanilla JavaScript marketplace engine (Shop, UPI/COD Checkout, 5 Couriers, Seller KYC/Plans/Catalogue/Mini-Store, Super Admin `princrohit@gmail.com` & SMS alerts `6204879354`)
- `.github/workflows/deploy-pages.yml` — Optional automatic GitHub Actions Pages deployment
