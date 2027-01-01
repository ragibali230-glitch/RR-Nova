/* =====================================================================
   RR Nova by Ragib Rehan — Zero-Build GitHub Pages E-Commerce PWA
   Storage: Seamless localStorage fallback + Firebase Auth/Firestore ready
   Admin check: users/{uid}.role === "admin" OR designated admin email
   ===================================================================== */

(function () {
  "use strict";

  const STORAGE_KEYS = {
    products: "rrnova_products_v2",
    categories: "rrnova_categories_v2",
    orders: "rrnova_orders_v2",
    settings: "rrnova_settings_v2",
    enquiries: "rrnova_enquiries_v2",
    user: "rrnova_user_v2",
    demoAdmin: "rrnova_demo_admin_v2",
    orderSeq: "rrnova_order_seq_v2"
  };

  const DEFAULT_CATEGORIES = [
    "Kurti",
    "Plazo Set",
    "Suit",
    "Dupatta",
    "T-Shirt",
    "Pant / Trousers",
    "Nighty"
  ];

  const ALL_SIZES = ["S", "M", "L", "XL", "XXL", "Free Size"];
  const ORDER_FLOW = ["Pending Verification", "Confirmed", "Packed", "Dispatched", "Delivered"];
  const COURIERS = ["Local Delivery", "Shiprocket", "Delhivery", "India Post", "BlueDart", "DTDC", "XpressBees"];

  const SIZE_CHART = [
    { size: "S", chest: "36 in", waist: "32 in", length: "42 in", bottom: "37 in" },
    { size: "M", chest: "38 in", waist: "34 in", length: "44 in", bottom: "38 in" },
    { size: "L", chest: "40 in", waist: "36 in", length: "44 in", bottom: "38 in" },
    { size: "XL", chest: "42 in", waist: "38 in", length: "45 in", bottom: "39 in" },
    { size: "XXL", chest: "44 in", waist: "40 in", length: "45 in", bottom: "39 in" },
    { size: "Free Size", chest: "36–46 in", waist: "30–42 in", length: "Adjustable", bottom: "Adjustable" }
  ];

  const POLICY_TEXT =
    "I have checked the Size Chart. I agree to No Return / No Refund / No Cancellation once confirmed. Size exchange is only eligible with an Unboxing Video (customer bears return/exchange shipping fees for size issues).";

  const DEFAULT_SETTINGS = {
    appName: "RR Nova",
    tagline: "by Ragib Rehan",
    logoUrl: "./assets/rr-nova-logo.svg",
    upiId: "rrnova.ragib@upi",
    qrUrl: "./assets/upi-qr.svg",
    adminEmail: (window.RRNOVA_CONFIG && window.RRNOVA_CONFIG.DESIGNATED_ADMIN_EMAIL) || "ragibali230@gmail.com",
    banners: [
      {
        id: "bnr-1",
        kicker: "RR Nova Festive Edit",
        title: "Maroon & Gold Luxe Styles",
        subtitle: "Handpicked Kurtis, Suits, T-Shirts & Trousers delivered pan-India.",
        cta: "Shop Now",
        targetCategory: "All",
        image: "./assets/hero-festive.jpg"
      },
      {
        id: "bnr-2",
        kicker: "New Arrivals",
        title: "Ivory Block-Print Plazo Sets",
        subtitle: "Direct boutique pricing with 100% in-app prepaid UPI checkout.",
        cta: "Explore Plazo Sets",
        targetCategory: "Plazo Set",
        image: "./assets/product-plazo.jpg"
      }
    ]
  };

  const DEFAULT_PRODUCTS = [
    {
      id: "p-101",
      code: "RRN-101",
      title: "Royal Maroon Zari Straight Kurti",
      category: "Kurti",
      price: 799,
      mrp: 1499,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Cotton-Silk Blend",
      description: "Tailored deep maroon straight kurti featuring refined antique gold neckline embroidery and soft breathable lining.",
      image: "./assets/product-kurti.jpg",
      videoUrl: ""
    },
    {
      id: "p-102",
      code: "RRN-102",
      title: "Ivory Gold Block-Print Plazo Set",
      category: "Plazo Set",
      price: 1299,
      mrp: 2299,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Pure Mul Cotton",
      description: "2-piece ivory cream kurta paired with airy wide-leg palazzo trousers and delicate gold paisley block print.",
      image: "./assets/product-plazo.jpg",
      videoUrl: ""
    },
    {
      id: "p-103",
      code: "RRN-103",
      title: "Burgundy Festive Embroidered Suit",
      category: "Suit",
      price: 1899,
      mrp: 3299,
      sizes: ["M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Silk Blend + Organza Dupatta",
      description: "3-piece festive salwar suit with intricate gold yoke embroidery and a sheer scalloped organza dupatta.",
      image: "./assets/product-suit.jpg",
      videoUrl: ""
    },
    {
      id: "p-104",
      code: "RRN-104",
      title: "Heritage Zari Silk Festive Set",
      category: "Suit",
      price: 2199,
      mrp: 3799,
      sizes: ["M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Chanderi Silk Blend",
      description: "Statement festive maroon kurta set with woven border detail and shimmering cream-gold sheer dupatta.",
      image: "./assets/product-festive-set.jpg",
      videoUrl: ""
    },
    {
      id: "p-105",
      code: "RRN-105",
      title: "Sheer Organza Gold Buti Dupatta",
      category: "Dupatta",
      price: 549,
      mrp: 999,
      sizes: ["Free Size"],
      inStock: true,
      fabric: "Soft Organza (2.25m)",
      description: "Lightweight wine-rose organza dupatta finished with antique gold embroidered border and woven buti accents.",
      image: "./assets/product-dupatta.jpg",
      videoUrl: ""
    },
    {
      id: "p-106",
      code: "RRN-106",
      title: "Nova Essential Relaxed Cotton T-Shirt",
      category: "T-Shirt",
      price: 499,
      mrp: 999,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "100% Combed Bio-Wash Cotton",
      description: "Crisp everyday tailored tee crafted for soft all-day comfort and clean modern drape.",
      image: "./assets/product-kurti-detail.jpg",
      videoUrl: ""
    },
    {
      id: "p-107",
      code: "RRN-107",
      title: "Tailored Wide-Leg Pleated Trousers",
      category: "Pant / Trousers",
      price: 899,
      mrp: 1599,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Breathable Cotton Twill",
      description: "Versatile high-waist ivory pleated trousers with side pockets and relaxed tapered hem.",
      image: "./assets/product-plazo.jpg",
      videoUrl: ""
    },
    {
      id: "p-108",
      code: "RRN-108",
      title: "Soft Ivory Lounge Cotton Nighty",
      category: "Nighty",
      price: 649,
      mrp: 1099,
      sizes: ["M", "L", "XL", "XXL", "Free Size"],
      inStock: true,
      fabric: "100% Combed Cotton",
      description: "Relaxed-fit breathable printed cotton nighty designed for effortless comfort across warm Indian nights.",
      image: "./assets/product-nighty.jpg",
      videoUrl: ""
    },
    {
      id: "p-109",
      code: "RRN-109",
      title: "Classic Maroon Yoke Daily Kurti",
      category: "Kurti",
      price: 699,
      mrp: 1299,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: false,
      fabric: "Rayon Slub",
      description: "Refined everyday maroon kurti with crisp buttoned placket and minimal antique gold trim. Restocking soon.",
      image: "./assets/product-kurti-detail.jpg",
      videoUrl: ""
    }
  ];

  // ---------- Helpers ----------
  function escapeHtml(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function safeUrl(url) {
    const t = String(url || "").trim();
    if (!t) return "";
    if (t.startsWith("./") || t.startsWith("data:image/")) return t;
    try {
      const p = new URL(t, window.location.href);
      if (p.protocol === "https:" || p.protocol === "http:") return t;
    } catch (_) {}
    return "";
  }

  function formatINR(n) {
    return "₹" + (Number(n) || 0).toLocaleString("en-IN");
  }

  function discountPct(price, mrp) {
    const p = Number(price) || 0;
    const m = Number(mrp) || 0;
    return m > p && m > 0 ? Math.round(((m - p) / m) * 100) : 0;
  }

  function readStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function writeStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
      return true;
    } catch (_) {
      showToast("Storage full — try uploading a smaller image.");
      return false;
    }
  }

  function showToast(msg) {
    const el = document.getElementById("toast");
    if (!el) return;
    el.textContent = msg;
    el.classList.add("show");
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.remove("show"), 2700);
  }

  function copyText(text, label) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(
        () => showToast(`${label || "Copied"}: ${text}`),
        () => fallbackCopy(text, label)
      );
    } else {
      fallbackCopy(text, label);
    }
  }

  function fallbackCopy(text, label) {
    const ta = document.createElement("textarea");
    ta.value = text;
    ta.style.position = "fixed";
    ta.style.opacity = "0";
    document.body.appendChild(ta);
    ta.select();
    try {
      document.execCommand("copy");
      showToast(`${label || "Copied"}: ${text}`);
    } catch (_) {
      showToast(text);
    }
    document.body.removeChild(ta);
  }

  function readLogoOrImageFile(file, maxSide = 760, quality = 0.78) {
    return new Promise((resolve, reject) => {
      if (!file || !file.type.startsWith("image/")) {
        return reject(new Error("Select a valid PNG, JPG, or SVG image."));
      }
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("Could not read file."));
      // Preserve crisp vector SVG directly
      if (file.type === "image/svg+xml") {
        reader.onload = () => resolve(reader.result);
        reader.readAsDataURL(file);
        return;
      }
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error("Could not decode image."));
        img.onload = () => {
          let w = img.naturalWidth || img.width;
          let h = img.naturalHeight || img.height;
          if (w > maxSide || h > maxSide) {
            if (w >= h) {
              h = Math.round((h * maxSide) / w);
              w = maxSide;
            } else {
              w = Math.round((w * maxSide) / h);
              h = maxSide;
            }
          }
          const canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          const ctx = canvas.getContext("2d");
          ctx.drawImage(img, 0, 0, w, h);
          resolve(file.type === "image/png" ? canvas.toDataURL("image/png") : canvas.toDataURL("image/jpeg", quality));
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  function generateOrderId() {
    let seq = Number(readStorage(STORAGE_KEYS.orderSeq, 1041)) || 1041;
    seq += 1;
    while (state.orders.some((o) => o.orderId === `RRN-${seq}`)) seq += 1;
    writeStorage(STORAGE_KEYS.orderSeq, seq);
    return `RRN-${seq}`;
  }

  function formatDate(iso) {
    try {
      return new Date(iso).toLocaleString("en-IN", {
        day: "numeric",
        month: "short",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit"
      });
    } catch (_) {
      return String(iso || "");
    }
  }

  function statusClass(status) {
    switch (status) {
      case "Confirmed": return "status-confirmed";
      case "Packed": return "status-packed";
      case "Dispatched": return "status-dispatched";
      case "Delivered": return "status-delivered";
      case "Rejected": return "status-rejected";
      default: return "status-pending";
    }
  }

  function getCategoryThumb(cat) {
    const map = {
      "Kurti": "./assets/product-kurti.jpg",
      "Plazo Set": "./assets/product-plazo.jpg",
      "Suit": "./assets/product-suit.jpg",
      "Dupatta": "./assets/product-dupatta.jpg",
      "Nighty": "./assets/product-nighty.jpg",
      "T-Shirt": "./assets/product-kurti-detail.jpg",
      "Pant / Trousers": "./assets/product-plazo.jpg"
    };
    return map[cat] || "";
  }

  function initialsOf(name) {
    const parts = String(name || "G").trim().split(/\s+/);
    return ((parts[0] && parts[0][0]) || "R").toUpperCase() + ((parts[1] && parts[1][0]) || "").toUpperCase();
  }

  // ---------- App State ----------
  const state = {
    products: readStorage(STORAGE_KEYS.products, null) || DEFAULT_PRODUCTS,
    categories: readStorage(STORAGE_KEYS.categories, null) || [...DEFAULT_CATEGORIES],
    orders: readStorage(STORAGE_KEYS.orders, []),
    settings: { ...DEFAULT_SETTINGS, ...(readStorage(STORAGE_KEYS.settings, {}) || {}) },
    enquiries: readStorage(STORAGE_KEYS.enquiries, []),
    userProfile: readStorage(STORAGE_KEYS.user, null), // { uid?, email?, fullName, mobile, address, role? }
    demoAdmin: Boolean(readStorage(STORAGE_KEYS.demoAdmin, false)),
    activeTab: "home",
    selectedCategory: "All",
    searchQuery: "",
    adminSubTab: "orders", // "orders" | "products" | "categories" | "settings"
    heroIndex: 0,
    deferredInstallPrompt: null,
    modalStack: []
  };

  if (!readStorage(STORAGE_KEYS.products, null)) writeStorage(STORAGE_KEYS.products, state.products);
  if (!readStorage(STORAGE_KEYS.categories, null)) writeStorage(STORAGE_KEYS.categories, state.categories);
  if (!readStorage(STORAGE_KEYS.settings, null)) writeStorage(STORAGE_KEYS.settings, state.settings);

  function saveProducts() { writeStorage(STORAGE_KEYS.products, state.products); }
  function saveCategories() { writeStorage(STORAGE_KEYS.categories, state.categories); }
  function saveOrders() { writeStorage(STORAGE_KEYS.orders, state.orders); }
  function saveSettings() { writeStorage(STORAGE_KEYS.settings, state.settings); }
  function saveEnquiries() { writeStorage(STORAGE_KEYS.enquiries, state.enquiries); }
  function saveUserProfile() { writeStorage(STORAGE_KEYS.user, state.userProfile); }

  // Admin gate: ONLY users with role === "admin" (Firestore) OR designated admin email OR Demo Admin toggle
  function isAdminAuthorized() {
    if (state.demoAdmin) return true;
    const u = state.userProfile;
    if (!u) return false;
    if (String(u.role || "").toLowerCase() === "admin") return true;
    const designated = String(state.settings.adminEmail || "").trim().toLowerCase();
    const userEmail = String(u.email || "").trim().toLowerCase();
    return Boolean(designated && userEmail && designated === userEmail);
  }

  // ---------- Dynamic Branding Sync ----------
  function applyDynamicBranding() {
    const name = state.settings.appName || "RR Nova";
    const tagline = state.settings.tagline || "by Ragib Rehan";
    const logo = safeUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg";

    document.title = `${name} — ${tagline}`;
    document.querySelectorAll(".js-brand-name").forEach((el) => { el.textContent = name; });
    document.querySelectorAll(".js-brand-tagline").forEach((el) => { el.textContent = tagline; });
    document.querySelectorAll(".js-brand-logo").forEach((el) => { el.src = logo; });

    const strip = document.getElementById("promoStrip");
    if (strip) {
      strip.innerHTML = `<span>${escapeHtml(name)} Festive Edit</span> &nbsp;&bull;&nbsp; 100% Prepaid In-App Checkout &nbsp;&bull;&nbsp; Pan-India Shipping`;
    }
  }

  function syncAdminVisibility() {
    const allowed = isAdminAuthorized();
    const navAdmin = document.getElementById("navAdminTab");
    const panelAdmin = document.getElementById("tab-admin");
    const activeDot = document.getElementById("adminActiveDot");
    const pendingBadge = document.getElementById("adminPendingBadge");

    if (navAdmin) navAdmin.classList.toggle("hidden", !allowed);
    if (panelAdmin) panelAdmin.classList.toggle("hidden", !allowed || state.activeTab !== "admin");
    if (activeDot) activeDot.classList.toggle("hidden", !allowed);

    const pendingCount = state.orders.filter((o) => o.status === "Pending Verification").length;
    if (pendingBadge) {
      pendingBadge.textContent = String(pendingCount);
      pendingBadge.classList.toggle("hidden", !allowed || pendingCount === 0);
    }

    const ordersBadge = document.getElementById("ordersNavBadge");
    if (ordersBadge) {
      ordersBadge.textContent = String(state.orders.length);
      ordersBadge.classList.toggle("hidden", state.orders.length === 0);
    }

    if (!allowed && state.activeTab === "admin") switchTab("home");
  }

  function switchTab(tab) {
    if (tab === "admin" && !isAdminAuthorized()) {
      showToast("Admin access required.");
      return;
    }
    state.activeTab = tab;

    document.querySelectorAll(".tab-panel").forEach((el) => {
      const isMatch = el.id === `tab-${tab}`;
      el.classList.toggle("active", isMatch);
      if (el.id === "tab-admin") {
        el.classList.toggle("hidden", !isMatch || !isAdminAuthorized());
      }
    });

    document.querySelectorAll("#bottomNav .nav-item").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.nav === tab);
    });

    if (tab === "home") renderHome();
    if (tab === "categories") renderCategories();
    if (tab === "orders") renderOrders();
    if (tab === "admin") renderAdmin();

    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  // ---------- Modal Manager ----------
  const modalRoot = document.getElementById("modalRoot");

  function openModal({ title, bodyHtml, footerHtml = "", center = false, onMount = null }) {
    const backdrop = document.createElement("div");
    backdrop.className = "modal-backdrop" + (center ? " center" : "");
    backdrop.innerHTML = `
      <div class="modal-sheet" role="dialog" aria-modal="true" aria-label="${escapeHtml(title)}">
        <div class="modal-header">
          <h3 class="modal-title">${escapeHtml(title)}</h3>
          <button type="button" class="icon-btn" data-close-modal aria-label="Close">
            <svg viewBox="0 0 24 24"><path d="M18 6 6 18M6 6l12 12" /></svg>
          </button>
        </div>
        <div class="modal-body">${bodyHtml}</div>
        ${footerHtml ? `<div class="modal-footer">${footerHtml}</div>` : ""}
      </div>
    `;
    backdrop.addEventListener("click", (e) => {
      if (e.target === backdrop || e.target.closest("[data-close-modal]")) closeTopModal();
    });
    modalRoot.appendChild(backdrop);
    state.modalStack.push(backdrop);
    document.body.style.overflow = "hidden";
    if (typeof onMount === "function") onMount(backdrop);
    return backdrop;
  }

  function closeTopModal() {
    const last = state.modalStack.pop();
    if (last && last.parentNode) last.parentNode.removeChild(last);
    if (state.modalStack.length === 0) document.body.style.overflow = "";
  }

  function closeAllModals() {
    while (state.modalStack.length) closeTopModal();
  }

  // ---------- Render: Home ----------
  function renderHero() {
    const track = document.getElementById("heroTrack");
    const dots = document.getElementById("heroDots");
    if (!track || !dots) return;

    const banners = Array.isArray(state.settings.banners) && state.settings.banners.length
      ? state.settings.banners
      : DEFAULT_SETTINGS.banners;

    track.innerHTML = banners
      .map(
        (b) => `
      <div class="hero-card">
        <img src="${escapeHtml(safeUrl(b.image) || "./assets/hero-festive.jpg")}" alt="${escapeHtml(b.title)}" />
        <div class="hero-overlay">
          <div class="hero-kicker">${escapeHtml(b.kicker || "New Arrival")}</div>
          <h1 class="hero-title">${escapeHtml(b.title)}</h1>
          <p class="hero-subtitle">${escapeHtml(b.subtitle)}</p>
          <button type="button" class="hero-cta" data-banner-cat="${escapeHtml(b.targetCategory || "All")}">${escapeHtml(b.cta || "Shop Now")}</button>
        </div>
      </div>
    `
      )
      .join("");

    dots.innerHTML = banners
      .map((_, i) => `<button type="button" class="hero-dot ${i === state.heroIndex ? "active" : ""}" aria-label="Banner ${i + 1}" data-dot="${i}"></button>`)
      .join("");

    track.querySelectorAll("[data-banner-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selectedCategory = btn.dataset.bannerCat || "All";
        switchTab("categories");
      });
    });

    dots.querySelectorAll("[data-dot]").forEach((dot) => {
      dot.addEventListener("click", () => {
        const idx = Number(dot.dataset.dot) || 0;
        state.heroIndex = idx;
        track.scrollTo({ left: idx * track.clientWidth, behavior: "smooth" });
        dots.querySelectorAll(".hero-dot").forEach((d, i) => d.classList.toggle("active", i === idx));
      });
    });
  }

  function renderCategoryBubbles() {
    const strip = document.getElementById("homeCategoryStrip");
    if (!strip) return;

    const items = [...state.categories, "Wholesale"];
    strip.innerHTML = items
      .map((cat) => {
        if (cat === "Wholesale") {
          return `
            <button type="button" class="cat-bubble" data-quick-cat="Wholesale">
              <span class="cat-bubble-ring wholesale">BULK</span>
              <span class="cat-bubble-label">Wholesale</span>
            </button>
          `;
        }
        const thumb = getCategoryThumb(cat);
        return `
          <button type="button" class="cat-bubble" data-quick-cat="${escapeHtml(cat)}">
            ${
              thumb
                ? `<span class="cat-bubble-ring"><img src="${escapeHtml(thumb)}" alt="${escapeHtml(cat)}" /></span>`
                : `<span class="cat-bubble-ring text-ring">${escapeHtml(cat.slice(0, 3))}</span>`
            }
            <span class="cat-bubble-label">${escapeHtml(cat)}</span>
          </button>
        `;
      })
      .join("");

    strip.querySelectorAll("[data-quick-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selectedCategory = btn.dataset.quickCat;
        switchTab("categories");
      });
    });
  }

  function productCardHtml(p) {
    const pct = discountPct(p.price, p.mrp);
    const imgSrc = safeUrl(p.image) || "./assets/product-kurti.jpg";
    const hasVideo = Boolean(safeUrl(p.videoUrl));
    const sizesStr = (Array.isArray(p.sizes) ? p.sizes : ALL_SIZES).join(", ");

    return `
      <article class="product-card">
        <div class="product-media" data-open-product="${escapeHtml(p.id)}">
          <img src="${escapeHtml(imgSrc)}" alt="${escapeHtml(p.title)}" loading="lazy" />
          <span class="code-chip">${escapeHtml(p.code)}</span>
          ${pct > 0 ? `<span class="discount-chip">${pct}% OFF</span>` : ""}
          ${hasVideo ? `<button type="button" class="video-chip-btn" data-watch-video="${escapeHtml(p.id)}">&#9654; Video</button>` : ""}
          ${!p.inStock ? `<div class="stock-overlay">Out of Stock</div>` : ""}
        </div>
        <div class="product-body">
          <div class="product-cat-meta">
            <span>${escapeHtml(p.category)}</span>
            <span class="${p.inStock ? "stock-text-in" : "stock-text-out"}">${p.inStock ? "In Stock" : "Sold Out"}</span>
          </div>
          <div class="product-title" data-open-product="${escapeHtml(p.id)}">${escapeHtml(p.title)}</div>
          <div class="price-row">
            <span class="price-now">${formatINR(p.price)}</span>
            ${p.mrp > p.price ? `<span class="price-mrp">${formatINR(p.mrp)}</span>` : ""}
          </div>
          <div class="sizes-preview">Sizes: ${escapeHtml(sizesStr)}</div>
          <button type="button" class="card-cta" data-open-product="${escapeHtml(p.id)}">${p.inStock ? "Select Size & Order" : "View Details"}</button>
        </div>
      </article>
    `;
  }

  function bindProductCards(container) {
    if (!container) return;
    container.querySelectorAll("[data-watch-video]").forEach((btn) => {
      btn.addEventListener("click", (e) => {
        e.stopPropagation();
        const prod = state.products.find((x) => x.id === btn.dataset.watchVideo);
        if (prod) openVideoModal(prod);
      });
    });
    container.querySelectorAll("[data-open-product]").forEach((el) => {
      el.addEventListener("click", () => {
        const prod = state.products.find((x) => x.id === el.dataset.openProduct);
        if (prod) openProductDetail(prod);
      });
    });
  }

  function renderHome() {
    applyDynamicBranding();
    renderHero();
    renderCategoryBubbles();

    const grid = document.getElementById("homeProductGrid");
    const heading = document.getElementById("homeGridHeading");
    const count = document.getElementById("homeProductCount");
    const clearBtn = document.getElementById("homeSearchClear");
    if (!grid) return;

    const q = state.searchQuery.trim().toLowerCase();
    if (clearBtn) clearBtn.classList.toggle("hidden", !q);

    const list = q
      ? state.products.filter(
          (p) =>
            p.title.toLowerCase().includes(q) ||
            p.code.toLowerCase().includes(q) ||
            p.category.toLowerCase().includes(q)
        )
      : state.products;

    if (heading) {
      heading.innerHTML = q ? `Results for <span class="accent">"${escapeHtml(state.searchQuery.trim())}"</span>` : `Trending <span class="accent">Now</span>`;
    }
    if (count) count.textContent = `${list.length} item${list.length === 1 ? "" : "s"}`;

    if (!list.length) {
      grid.innerHTML = `
        <div class="empty-state" style="grid-column:1 / -1;">
          <h3 class="empty-title">No products found</h3>
          <p class="empty-sub">Try searching Kurti, T-Shirt, Trousers, Suit, or a code like RRN-101.</p>
          <button type="button" class="btn-outline" id="btnResetSearch">Show All Styles</button>
        </div>
      `;
      const reset = document.getElementById("btnResetSearch");
      if (reset) {
        reset.addEventListener("click", () => {
          state.searchQuery = "";
          document.getElementById("homeSearchInput").value = "";
          renderHome();
        });
      }
      return;
    }

    grid.innerHTML = list.map(productCardHtml).join("");
    bindProductCards(grid);
  }

  // ---------- Render: Categories & Wholesale ----------
  function renderCategories() {
    const pills = document.getElementById("categoryPills");
    const content = document.getElementById("categoryContent");
    if (!pills || !content) return;

    const allCats = ["All", ...state.categories, "Wholesale"];
    pills.innerHTML = allCats
      .map(
        (cat) =>
          `<button type="button" class="pill ${state.selectedCategory === cat ? "active" : ""}" data-cat="${escapeHtml(cat)}">${escapeHtml(cat === "Wholesale" ? "Wholesale / Bulk" : cat)}</button>`
      )
      .join("");

    pills.querySelectorAll("[data-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selectedCategory = btn.dataset.cat;
        renderCategories();
      });
    });

    if (state.selectedCategory === "Wholesale") {
      const u = state.userProfile || {};
      content.innerHTML = `
        <div class="wholesale-card">
          <div class="wholesale-banner">
            <h3>Wholesale &amp; Boutique Bulk Enquiry</h3>
            <p>Direct factory pricing for shops &amp; resellers (min 10 sets). Submit inside ${escapeHtml(state.settings.appName)} — no WhatsApp required.</p>
          </div>
          <form id="wholesaleForm">
            <div class="form-group">
              <label class="form-label">Business / Your Name <span class="req">*</span></label>
              <input class="form-input" name="name" required value="${escapeHtml(u.fullName || "")}" placeholder="e.g. Nova Boutique" />
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">Mobile Number <span class="req">*</span></label>
                <input class="form-input" name="phone" type="tel" maxlength="10" required value="${escapeHtml(u.mobile || "")}" placeholder="10-digit mobile" />
              </div>
              <div class="form-group">
                <label class="form-label">Qty (Pieces) <span class="req">*</span></label>
                <input class="form-input" name="qty" type="number" min="10" value="20" required />
              </div>
            </div>
            <div class="form-group">
              <label class="form-label">Category</label>
              <select class="form-select" name="category">
                <option value="Mixed Catalog">Mixed Catalog (All Styles)</option>
                ${state.categories.map((c) => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("")}
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">City &amp; Notes</label>
              <textarea class="form-textarea" name="notes" placeholder="City, preferred codes (e.g. RRN-101, RRN-106)"></textarea>
            </div>
            <button type="submit" class="btn-primary">Submit Bulk Enquiry</button>
          </form>
        </div>
      `;
      const form = document.getElementById("wholesaleForm");
      form.addEventListener("submit", (e) => {
        e.preventDefault();
        const fd = new FormData(form);
        const enquiry = {
          id: "ENQ-" + Date.now().toString().slice(-5),
          name: String(fd.get("name") || "").trim(),
          phone: String(fd.get("phone") || "").trim(),
          qty: Number(fd.get("qty")) || 10,
          category: String(fd.get("category") || "Mixed Catalog"),
          notes: String(fd.get("notes") || "").trim(),
          createdAt: new Date().toISOString()
        };
        state.enquiries.unshift(enquiry);
        saveEnquiries();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("enquiries", enquiry.id, enquiry);
        form.reset();
        showToast(`Enquiry ${enquiry.id} received!`);
      });
      return;
    }

    const filtered = state.selectedCategory === "All"
      ? state.products
      : state.products.filter((p) => p.category === state.selectedCategory);

    if (!filtered.length) {
      content.innerHTML = `
        <div class="empty-state">
          <h3 class="empty-title">No items in ${escapeHtml(state.selectedCategory)} yet</h3>
          <p class="empty-sub">Admin can add unlimited products to this category anytime.</p>
        </div>
      `;
      return;
    }

    content.innerHTML = `<div class="product-grid" id="catProductGrid">${filtered.map(productCardHtml).join("")}</div>`;
    bindProductCards(document.getElementById("catProductGrid"));
  }

  // ---------- Video & Size Chart ----------
  function openVideoModal(product) {
    const url = safeUrl(product.videoUrl);
    if (!url) return showToast("No video link added for this product.");
    const isDirectVideo = /\.(mp4|webm|ogg)(\?.*)?$/i.test(url);
    openModal({
      title: `Real Video • ${product.code}`,
      center: true,
      bodyHtml: isDirectVideo
        ? `<video controls playsinline style="width:100%;border-radius:14px;background:#000;max-height:60vh;" src="${escapeHtml(url)}"></video>`
        : `<div style="text-align:center;padding:14px 6px;">
             <img src="${escapeHtml(safeUrl(product.image) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(product.title)}" style="width:140px;height:186px;object-fit:cover;border-radius:14px;margin:0 auto 14px;" />
             <p style="font-size:13.5px;color:var(--ink-secondary);margin:0 0 16px;">Watch real fabric video for <strong>${escapeHtml(product.title)}</strong>.</p>
             <a href="${escapeHtml(url)}" target="_blank" rel="noopener noreferrer" class="btn-primary" style="text-decoration:none;">Open Real Video</a>
           </div>`
    });
  }

  function openSizeChartModal(activeSize = "M", onSelectSize = null) {
    const rows = SIZE_CHART.map(
      (r) => `
      <tr class="${r.size === activeSize ? "selected-row" : ""}" ${onSelectSize ? `data-pick-size="${escapeHtml(r.size)}" style="cursor:pointer;"` : ""}>
        <td><strong>${escapeHtml(r.size)}</strong></td>
        <td>${escapeHtml(r.chest)}</td>
        <td>${escapeHtml(r.waist)}</td>
        <td>${escapeHtml(r.length)}</td>
        <td>${escapeHtml(r.bottom)}</td>
      </tr>
    `
    ).join("");

    openModal({
      title: "Interactive Size Chart (Inches)",
      center: true,
      bodyHtml: `
        <p style="font-size:12.5px;color:var(--ink-secondary);margin:0 0 12px;">
          Measure across the chest flat and double it. ${onSelectSize ? "Tap any row to select that size." : ""}
        </p>
        <table class="size-table">
          <thead>
            <tr><th>Size</th><th>Chest</th><th>Waist</th><th>Length</th><th>Bottom</th></tr>
          </thead>
          <tbody>${rows}</tbody>
        </table>
        <div class="policy-box" style="margin-top:14px;cursor:default;">
          <span>Size exchange is only eligible with an Unboxing Video. Customer bears return/exchange shipping fees for size issues.</span>
        </div>
      `,
      onMount: (backdrop) => {
        if (!onSelectSize) return;
        backdrop.querySelectorAll("[data-pick-size]").forEach((tr) => {
          tr.addEventListener("click", () => {
            onSelectSize(tr.dataset.pickSize);
            closeTopModal();
          });
        });
      }
    });
  }

  // ---------- Product Detail Modal ----------
  function openProductDetail(product) {
    const availableSizes = Array.isArray(product.sizes) && product.sizes.length ? product.sizes : ALL_SIZES;
    let selectedSize = availableSizes[0];
    const pct = discountPct(product.price, product.mrp);
    const hasVideo = Boolean(safeUrl(product.videoUrl));

    openModal({
      title: `${product.code} • ${product.category}`,
      bodyHtml: `
        <div class="detail-hero">
          <img src="${escapeHtml(safeUrl(product.image) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(product.title)}" />
          ${pct > 0 ? `<span class="discount-chip" style="font-size:11px;padding:5px 9px;">${pct}% OFF</span>` : ""}
          ${hasVideo ? `<button type="button" class="video-chip-btn" id="detailWatchVideo" style="bottom:12px;left:12px;padding:6px 12px;font-size:11px;">&#9654; Watch Real Video</button>` : ""}
        </div>

        <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;margin-bottom:4px;">
          <span style="font-size:11px;font-weight:700;letter-spacing:0.08em;color:var(--gold-deep);text-transform:uppercase;">${escapeHtml(product.fabric || "Premium Fabric")}</span>
          <span class="status-badge ${product.inStock ? "status-delivered" : "status-rejected"}">${product.inStock ? "In Stock" : "Out of Stock"}</span>
        </div>

        <h2 style="margin:0 0 8px;font-size:20px;font-weight:800;">${escapeHtml(product.title)}</h2>

        <div class="price-row" style="margin-bottom:12px;">
          <span class="price-now" style="font-size:22px;">${formatINR(product.price)}</span>
          ${product.mrp > product.price ? `<span class="price-mrp" style="font-size:14px;">${formatINR(product.mrp)}</span>` : ""}
          ${pct > 0 ? `<span style="font-size:12px;font-weight:700;color:var(--success);">Save ${formatINR(product.mrp - product.price)}</span>` : ""}
        </div>

        <p style="font-size:13px;color:var(--ink-secondary);line-height:1.55;margin:0 0 14px;">${escapeHtml(product.description || "")}</p>

        <div style="display:flex;align-items:center;justify-content:space-between;">
          <span style="font-size:13px;font-weight:800;">Select Size</span>
          <button type="button" id="btnOpenSizeChartDetail" style="font-size:12px;font-weight:700;color:var(--maroon);text-decoration:underline;min-height:36px;">Size Chart (in inches)</button>
        </div>

        <div class="size-row" id="detailSizeRow">
          ${availableSizes.map((sz) => `<button type="button" class="size-chip ${sz === selectedSize ? "active" : ""}" data-size="${escapeHtml(sz)}">${escapeHtml(sz)}</button>`).join("")}
        </div>
        <div class="form-hint" id="selectedSizeHint"></div>
      `,
      footerHtml: `
        <button type="button" class="btn-primary" id="btnProceedCheckout" ${product.inStock ? "" : "disabled"}>
          ${product.inStock ? `Order Now • ${formatINR(product.price)}` : "Currently Out of Stock"}
        </button>
      `,
      onMount: (backdrop) => {
        const updateSizeUI = () => {
          backdrop.querySelectorAll("#detailSizeRow .size-chip").forEach((b) => b.classList.toggle("active", b.dataset.size === selectedSize));
          const info = SIZE_CHART.find((r) => r.size === selectedSize);
          const hint = backdrop.querySelector("#selectedSizeHint");
          if (hint && info) hint.textContent = `Size ${info.size}: Chest ${info.chest} • Length ${info.length}`;
        };
        updateSizeUI();
        backdrop.querySelectorAll("#detailSizeRow .size-chip").forEach((b) => {
          b.addEventListener("click", () => { selectedSize = b.dataset.size; updateSizeUI(); });
        });
        backdrop.querySelector("#btnOpenSizeChartDetail").addEventListener("click", () => {
          openSizeChartModal(selectedSize, (picked) => {
            if (availableSizes.includes(picked)) { selectedSize = picked; updateSizeUI(); }
          });
        });
        const vidBtn = backdrop.querySelector("#detailWatchVideo");
        if (vidBtn) vidBtn.addEventListener("click", () => openVideoModal(product));
        const orderBtn = backdrop.querySelector("#btnProceedCheckout");
        if (orderBtn && product.inStock) orderBtn.addEventListener("click", () => openCheckoutModal(product, selectedSize));
      }
    });
  }

  // ---------- 100% In-App Prepaid Checkout ----------
  function openCheckoutModal(product, size) {
    let proofDataUrl = "";
    const qrSrc = safeUrl(state.settings.qrUrl) || "./assets/upi-qr.svg";
    const u = state.userProfile || {};

    openModal({
      title: "In-App Prepaid Checkout",
      bodyHtml: `
        <div style="display:flex;gap:12px;align-items:center;background:var(--surface);border:1px solid var(--border);border-radius:14px;padding:10px;margin-bottom:14px;">
          <img src="${escapeHtml(safeUrl(product.image) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(product.title)}" style="width:52px;height:68px;border-radius:8px;object-fit:cover;object-position:top;" />
          <div style="flex:1;min-width:0;">
            <div style="font-size:13px;font-weight:800;">${escapeHtml(product.title)}</div>
            <div style="font-size:11.5px;color:var(--ink-secondary);margin-top:2px;">Code: ${escapeHtml(product.code)} &middot; Size: <strong>${escapeHtml(size)}</strong></div>
            <div style="font-size:15px;font-weight:800;color:var(--maroon);margin-top:3px;">Total Payable: ${formatINR(product.price)}</div>
          </div>
        </div>

        <div class="upi-card">
          <div style="font-size:11px;font-weight:800;letter-spacing:0.12em;text-transform:uppercase;color:var(--maroon);">Step 1 &bull; Pay ${formatINR(product.price)} via UPI</div>
          <div class="upi-qr-wrap">
            <img src="${escapeHtml(qrSrc)}" alt="Admin UPI QR Code" />
          </div>
          <div style="font-size:11.5px;color:var(--ink-secondary);">Scan with GPay / PhonePe / Paytm or pay to UPI ID:</div>
          <div class="upi-id-row">
            <span class="upi-id-text">${escapeHtml(state.settings.upiId)}</span>
            <button type="button" class="copy-btn" id="btnCopyUpi">Copy</button>
          </div>
        </div>

        <form id="checkoutForm" novalidate>
          <div id="checkoutError" class="form-error hidden"></div>
          <div style="font-size:12px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;color:var(--maroon);margin:14px 0 8px;">Step 2 &bull; Delivery Details</div>

          <div class="form-group">
            <label class="form-label">Full Name <span class="req">*</span></label>
            <input class="form-input" name="customerName" required value="${escapeHtml(u.fullName || "")}" placeholder="Enter receiver's real full name" />
          </div>
          <div class="form-group">
            <label class="form-label">Mobile Number <span class="req">*</span></label>
            <input class="form-input" name="mobile" type="tel" inputmode="numeric" maxlength="10" required value="${escapeHtml(u.mobile || "")}" placeholder="10-digit mobile number" />
          </div>
          <div class="form-group">
            <label class="form-label">Full Delivery Address (with Pincode &amp; Landmark) <span class="req">*</span></label>
            <textarea class="form-textarea" name="address" required placeholder="House No., Street, Area, Landmark, City, State - Pincode">${escapeHtml(u.address || "")}</textarea>
          </div>

          <div style="font-size:12px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;color:var(--maroon);margin:14px 0 8px;">Step 3 &bull; Payment Proof</div>

          <div class="form-group">
            <label class="form-label">12-Digit UTR / Transaction ID <span class="req">*</span></label>
            <input class="form-input" name="utr" inputmode="numeric" maxlength="12" required placeholder="e.g. 432198765432" />
          </div>

          <div class="form-group">
            <label class="form-label">Payment Proof Screenshot <span class="req">*</span></label>
            <label class="upload-box" id="proofUploadLabel">
              <input type="file" id="proofFileInput" accept="image/*" />
              <div style="font-size:13px;font-weight:700;color:var(--maroon);">Tap to Upload Screenshot</div>
              <div style="font-size:11px;color:var(--ink-muted);margin-top:3px;">JPG or PNG clearly showing Amount &amp; UTR</div>
            </label>
            <div id="proofPreviewWrap" class="hidden" style="text-align:center;">
              <div class="upload-preview">
                <img id="proofPreviewImg" alt="Payment screenshot preview" />
                <button type="button" class="upload-remove" id="btnRemoveProof" aria-label="Remove screenshot">&times;</button>
              </div>
            </div>
          </div>

          <label class="policy-box">
            <input type="checkbox" id="policyCheckbox" />
            <span>${escapeHtml(POLICY_TEXT)}</span>
          </label>
        </form>
      `,
      footerHtml: `<button type="button" class="btn-primary" id="btnSubmitOrder" disabled>Place Prepaid Order &bull; ${formatINR(product.price)}</button>`,
      onMount: (backdrop) => {
        const form = backdrop.querySelector("#checkoutForm");
        const errBox = backdrop.querySelector("#checkoutError");
        const submitBtn = backdrop.querySelector("#btnSubmitOrder");
        const policyCb = backdrop.querySelector("#policyCheckbox");
        const fileInput = backdrop.querySelector("#proofFileInput");
        const previewWrap = backdrop.querySelector("#proofPreviewWrap");
        const previewImg = backdrop.querySelector("#proofPreviewImg");
        const uploadLabel = backdrop.querySelector("#proofUploadLabel");

        backdrop.querySelector("#btnCopyUpi").addEventListener("click", () => copyText(state.settings.upiId, "UPI ID copied"));
        policyCb.addEventListener("change", () => { submitBtn.disabled = !policyCb.checked; });

        fileInput.addEventListener("change", async () => {
          const file = fileInput.files && fileInput.files[0];
          if (!file) return;
          try {
            proofDataUrl = await readLogoOrImageFile(file, 760, 0.72);
            previewImg.src = proofDataUrl;
            previewWrap.classList.remove("hidden");
            uploadLabel.classList.add("hidden");
          } catch (err) {
            showToast(err.message || "Could not load screenshot.");
          }
        });

        backdrop.querySelector("#btnRemoveProof").addEventListener("click", () => {
          proofDataUrl = "";
          fileInput.value = "";
          previewWrap.classList.add("hidden");
          uploadLabel.classList.remove("hidden");
        });

        const showErr = (msg) => {
          errBox.textContent = msg;
          errBox.classList.remove("hidden");
          errBox.scrollIntoView({ behavior: "smooth", block: "center" });
        };

        submitBtn.addEventListener("click", () => {
          errBox.classList.add("hidden");
          if (!policyCb.checked) return showErr("Please accept the mandatory order policy checkbox.");
          const fd = new FormData(form);
          const customerName = String(fd.get("customerName") || "").trim();
          const mobile = String(fd.get("mobile") || "").replace(/\D/g, "");
          const address = String(fd.get("address") || "").trim();
          const utr = String(fd.get("utr") || "").replace(/\D/g, "");

          if (customerName.length < 2) return showErr("Please enter your real full name.");
          if (mobile.length !== 10) return showErr("Please enter a valid 10-digit mobile number.");
          if (address.length < 10) return showErr("Please enter full delivery address with pincode & landmark.");
          if (utr.length !== 12) return showErr("Please enter the exact 12-digit UTR / Transaction ID.");
          if (!proofDataUrl) return showErr("Please upload your payment proof screenshot.");

          // Also keep user profile updated with their real name/phone/address
          state.userProfile = {
            ...(state.userProfile || {}),
            fullName: customerName,
            mobile,
            address,
            role: (state.userProfile && state.userProfile.role) || "customer"
          };
          saveUserProfile();

          const orderId = generateOrderId();
          const order = {
            orderId,
            userId: (state.userProfile && state.userProfile.uid) || "",
            productId: product.id,
            productCode: product.code,
            productTitle: product.title,
            productImage: product.image,
            size,
            price: product.price,
            customerName,
            mobile,
            address,
            utr,
            screenshot: proofDataUrl,
            policyAccepted: true,
            status: "Pending Verification",
            courier: "",
            trackingId: "",
            trackingUrl: "",
            rejectionNote: "",
            createdAt: new Date().toISOString()
          };

          state.orders.unshift(order);
          if (!saveOrders()) return;
          if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", order.orderId, order);

          syncAdminVisibility();
          closeAllModals();

          openModal({
            title: "Order Placed Successfully",
            center: true,
            bodyHtml: `
              <div style="text-align:center;padding:8px 4px;">
                <div style="width:60px;height:60px;margin:0 auto 12px;border-radius:50%;background:var(--success-bg);color:var(--success);display:flex;align-items:center;justify-content:center;font-size:28px;font-weight:800;">&#10003;</div>
                <div style="font-size:12px;text-transform:uppercase;letter-spacing:0.1em;color:var(--ink-muted);font-weight:700;">Your Order ID</div>
                <div style="font-size:26px;font-weight:800;color:var(--maroon);margin:4px 0 8px;">${escapeHtml(orderId)}</div>
                <span class="status-badge status-pending">Pending Verification</span>
                <p style="font-size:13px;color:var(--ink-secondary);line-height:1.5;margin:14px 0 0;">
                  UTR <strong>${escapeHtml(utr)}</strong> and payment screenshot saved. Track live status right inside your Orders tab.
                </p>
              </div>
            `,
            footerHtml: `<button type="button" class="btn-primary" id="btnGoOrders">View My Orders</button>`,
            onMount: (b) => b.querySelector("#btnGoOrders").addEventListener("click", () => { closeAllModals(); switchTab("orders"); })
          });
        });
      }
    });
  }

  function openImageLightbox(src, title = "Payment Proof") {
    openModal({
      title,
      center: true,
      bodyHtml: `<img class="lightbox-img" src="${escapeHtml(safeUrl(src))}" alt="${escapeHtml(title)}" />`
    });
  }

  // ---------- Orders Tab (Displays Real User Name, Mobile & Address) ----------
  function orderStepperHtml(status) {
    if (status === "Rejected") {
      return `<div class="form-error" style="margin:8px 0 0;">Order could not be verified / was rejected by store admin.</div>`;
    }
    const idx = ORDER_FLOW.indexOf(status);
    const activeIdx = idx >= 0 ? idx : 0;
    const labels = ["Pending", "Confirmed", "Packed", "Dispatched", "Delivered"];
    return `
      <div class="stepper">
        ${labels.map((lbl, i) => `
          <div class="step ${i < activeIdx ? "done" : i === activeIdx ? "current" : ""}">
            <div class="step-dot">${i <= activeIdx ? "✓" : ""}</div>
            <div class="step-label">${lbl}</div>
          </div>
        `).join("")}
      </div>
    `;
  }

  function renderOrders() {
    const profileBanner = document.getElementById("userProfileBanner");
    const list = document.getElementById("ordersList");
    const countLabel = document.getElementById("ordersCountLabel");
    if (!profileBanner || !list) return;

    const u = state.userProfile;
    if (u && (u.fullName || u.mobile || u.address)) {
      profileBanner.innerHTML = `
        <div class="profile-summary-card">
          <div class="profile-summary-head">
            <div style="display:flex;align-items:center;gap:10px;min-width:0;">
              <div class="profile-avatar">${escapeHtml(initialsOf(u.fullName || u.email))}</div>
              <div style="min-width:0;">
                <div style="font-size:15px;font-weight:800;color:var(--ink);">${escapeHtml(u.fullName || "Customer")}</div>
                <div style="font-size:12px;color:var(--maroon);font-weight:700;">${escapeHtml(u.mobile || "Add mobile number")}</div>
              </div>
            </div>
            <button type="button" class="btn-outline btn-sm" id="btnEditProfileFromOrders">Edit</button>
          </div>
          <div class="profile-detail-line">
            <strong>Delivery Address:</strong> ${escapeHtml(u.address || "Not added yet — tap Edit to save your address.")}
          </div>
          ${u.email ? `<div class="profile-detail-line" style="margin-top:3px;font-size:11.5px;color:var(--ink-muted);">${escapeHtml(u.email)}</div>` : ""}
        </div>
      `;
    } else {
      profileBanner.innerHTML = `
        <div class="profile-summary-card" style="background:var(--surface-warm);text-align:center;">
          <div style="font-size:14px;font-weight:800;color:var(--maroon);">Save Your Real Name &amp; Delivery Address</div>
          <div class="profile-detail-line" style="margin:4px 0 10px;">Sign in or create your profile for faster checkout and personalized order tracking.</div>
          <button type="button" class="btn-primary btn-sm" id="btnEditProfileFromOrders" style="width:auto;padding:0 20px;">Sign In / Create Account</button>
        </div>
      `;
    }
    const editBtn = document.getElementById("btnEditProfileFromOrders");
    if (editBtn) editBtn.addEventListener("click", openAccountModal);

    if (countLabel) countLabel.textContent = `${state.orders.length} order${state.orders.length === 1 ? "" : "s"}`;

    if (!state.orders.length) {
      list.innerHTML = `
        <div class="empty-state">
          <h3 class="empty-title">No orders placed yet</h3>
          <p class="empty-sub">Shop Kurtis, Plazo Sets, T-Shirts, Trousers &amp; more. Every order with live tracking appears here.</p>
          <button type="button" class="btn-primary" style="width:auto;padding:0 24px;" id="btnExploreOrders">Start Shopping</button>
        </div>
      `;
      document.getElementById("btnExploreOrders").addEventListener("click", () => switchTab("home"));
      return;
    }

    list.innerHTML = state.orders
      .map(
        (o) => `
      <article class="order-card">
        <div class="order-head">
          <div>
            <div class="order-id">${escapeHtml(o.orderId)}</div>
            <div class="order-date">${escapeHtml(formatDate(o.createdAt))}</div>
          </div>
          <span class="status-badge ${statusClass(o.status)}">${escapeHtml(o.status)}</span>
        </div>
        <div class="order-product-row">
          <img class="order-thumb" src="${escapeHtml(safeUrl(o.productImage) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(o.productTitle)}" />
          <div class="order-meta">
            <div class="order-prod-title">${escapeHtml(o.productTitle)}</div>
            <div class="order-prod-sub">${escapeHtml(o.productCode)} &middot; Size <strong>${escapeHtml(o.size)}</strong> &middot; <strong>${formatINR(o.price)}</strong></div>
            <div class="order-prod-sub" style="font-size:11px;">${escapeHtml(o.customerName)} &middot; ${escapeHtml(o.mobile)}</div>
            <span class="order-utr">UTR: ${escapeHtml(o.utr)}</span>
          </div>
        </div>
        ${orderStepperHtml(o.status)}
        ${o.rejectionNote ? `<div class="form-hint" style="color:var(--danger);font-weight:600;margin-top:4px;">Reason: ${escapeHtml(o.rejectionNote)}</div>` : ""}
        ${
          o.courier || o.trackingId
            ? `<div class="tracking-box">
                 <div>
                   <div style="font-weight:800;color:var(--maroon);">${escapeHtml(o.courier || "Courier Assigned")}</div>
                   <div style="color:var(--ink-secondary);margin-top:2px;">Tracking ID: <strong>${escapeHtml(o.trackingId || "Updating soon")}</strong></div>
                 </div>
                 ${
                   safeUrl(o.trackingUrl)
                     ? `<a class="tracking-link" href="${escapeHtml(safeUrl(o.trackingUrl))}" target="_blank" rel="noopener noreferrer">Track &rsaquo;</a>`
                     : o.trackingId
                     ? `<button type="button" class="copy-btn" data-copy-track="${escapeHtml(o.trackingId)}">Copy ID</button>`
                     : ""
                 }
               </div>`
            : ""
        }
      </article>
    `
      )
      .join("");

    list.querySelectorAll("[data-copy-track]").forEach((btn) => {
      btn.addEventListener("click", () => copyText(btn.dataset.copyTrack, "Tracking ID copied"));
    });
  }

  // ---------- Full Admin Dashboard ----------
  function renderAdmin() {
    const root = document.getElementById("adminPanelRoot");
    if (!root || !isAdminAuthorized()) return;

    const pendingCount = state.orders.filter((o) => o.status === "Pending Verification").length;
    const revenue = state.orders
      .filter((o) => o.status !== "Rejected" && o.status !== "Pending Verification")
      .reduce((s, o) => s + (Number(o.price) || 0), 0);
    const outOfStockCount = state.products.filter((p) => !p.inStock).length;

    root.innerHTML = `
      <div class="admin-hero">
        <div style="display:flex;align-items:center;gap:10px;min-width:0;">
          <img src="${escapeHtml(safeUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="Logo" style="width:42px;height:42px;object-fit:contain;border-radius:10px;background:#fff;padding:2px;" />
          <div style="min-width:0;">
            <h2>${escapeHtml(state.settings.appName)} Admin</h2>
            <p>${escapeHtml((state.userProfile && state.userProfile.email) || "Demo Admin Mode")}</p>
          </div>
        </div>
        <button type="button" class="btn-gold btn-sm" id="btnExitAdmin">Lock</button>
      </div>

      <div class="kpi-grid-5">
        <div class="kpi-card"><div class="kpi-value">${state.orders.length}</div><div class="kpi-label">Total Orders</div></div>
        <div class="kpi-card"><div class="kpi-value">${pendingCount}</div><div class="kpi-label">Pending Payment Approvals</div></div>
        <div class="kpi-card"><div class="kpi-value">${formatINR(revenue)}</div><div class="kpi-label">Total Revenue (INR)</div></div>
        <div class="kpi-card"><div class="kpi-value">${state.products.length}</div><div class="kpi-label">Total Products</div></div>
        <div class="kpi-card"><div class="kpi-value">${outOfStockCount}</div><div class="kpi-label">Out of Stock Products</div></div>
      </div>

      <div class="seg-tabs-4">
        <button type="button" class="seg-tab ${state.adminSubTab === "orders" ? "active" : ""}" data-atab="orders">Orders</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "products" ? "active" : ""}" data-atab="products">Products</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "categories" ? "active" : ""}" data-atab="categories">Categories</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "settings" ? "active" : ""}" data-atab="settings">Branding</button>
      </div>

      <div id="adminSubContent"></div>
    `;

    root.querySelector("#btnExitAdmin").addEventListener("click", () => {
      state.demoAdmin = false;
      writeStorage(STORAGE_KEYS.demoAdmin, false);
      syncAdminVisibility();
      switchTab("home");
      showToast("Admin dashboard locked.");
    });

    root.querySelectorAll("[data-atab]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.adminSubTab = btn.dataset.atab;
        renderAdmin();
      });
    });

    const sub = root.querySelector("#adminSubContent");
    if (state.adminSubTab === "orders") renderAdminOrders(sub);
    if (state.adminSubTab === "products") renderAdminProducts(sub);
    if (state.adminSubTab === "categories") renderAdminCategories(sub);
    if (state.adminSubTab === "settings") renderAdminSettings(sub);
  }

  function renderAdminOrders(container) {
    let html = "";
    if (!state.orders.length) {
      html += `<div class="empty-state"><h3 class="empty-title">No incoming orders yet</h3><p class="empty-sub">Placed prepaid orders appear here with UTR and payment screenshot preview.</p></div>`;
    } else {
      html += state.orders
        .map(
          (o) => `
        <div class="admin-item-card">
          <div class="order-head" style="padding-bottom:8px;">
            <div>
              <div class="order-id">${escapeHtml(o.orderId)} &bull; ${formatINR(o.price)}</div>
              <div class="order-date">${escapeHtml(o.productCode)} &middot; Size ${escapeHtml(o.size)} &middot; ${escapeHtml(formatDate(o.createdAt))}</div>
            </div>
            <span class="status-badge ${statusClass(o.status)}">${escapeHtml(o.status)}</span>
          </div>
          <div style="font-size:12.5px;margin-top:8px;line-height:1.45;">
            <strong>${escapeHtml(o.customerName)}</strong> (${escapeHtml(o.mobile)})<br />
            <span style="color:var(--ink-secondary);">${escapeHtml(o.address)}</span>
          </div>
          <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:8px;margin-top:6px;">
            <span class="order-utr" style="margin:0;">UTR: ${escapeHtml(o.utr)}</span>
            ${
              o.screenshot
                ? `<button type="button" class="proof-thumb-btn" style="margin:0;" data-view-proof="${escapeHtml(o.orderId)}"><img src="${escapeHtml(o.screenshot)}" alt="Proof" /> View Proof</button>`
                : ""
            }
          </div>

          <div class="quick-status-row">
            <button type="button" class="btn-success btn-sm" data-quick-status="Confirmed" data-oid="${escapeHtml(o.orderId)}">Approve / Confirm</button>
            <button type="button" class="btn-danger btn-sm" data-reject-oid="${escapeHtml(o.orderId)}">Reject</button>
            <button type="button" class="btn-gold-sm" data-quick-status="Packed" data-oid="${escapeHtml(o.orderId)}">Mark Packed</button>
            <button type="button" class="btn-info-sm" data-quick-status="Dispatched" data-oid="${escapeHtml(o.orderId)}">Mark Dispatched</button>
            <button type="button" class="btn-outline btn-sm" data-quick-status="Delivered" data-oid="${escapeHtml(o.orderId)}">Mark Delivered</button>
          </div>

          <div style="margin-top:12px;padding-top:10px;border-top:1px solid var(--border);">
            <div class="form-row">
              <div class="form-group" style="margin-bottom:8px;">
                <label class="form-label">Delivery Partner</label>
                <select class="form-select" data-ord-courier="${escapeHtml(o.orderId)}" style="min-height:38px;font-size:12.5px;">
                  <option value="">Select partner</option>
                  ${COURIERS.map((c) => `<option value="${c}" ${o.courier === c ? "selected" : ""}>${c}</option>`).join("")}
                </select>
              </div>
              <div class="form-group" style="margin-bottom:8px;">
                <label class="form-label">Tracking ID</label>
                <input class="form-input" data-ord-trackid="${escapeHtml(o.orderId)}" value="${escapeHtml(o.trackingId || "")}" placeholder="e.g. DLH987654" style="min-height:38px;font-size:12.5px;" />
              </div>
            </div>
            <div class="form-group" style="margin-bottom:8px;">
              <label class="form-label">Tracking Link (optional)</label>
              <input class="form-input" data-ord-trackurl="${escapeHtml(o.orderId)}" value="${escapeHtml(o.trackingUrl || "")}" placeholder="https://..." style="min-height:38px;font-size:12.5px;" />
            </div>
            <button type="button" class="btn-outline btn-sm" data-save-tracking="${escapeHtml(o.orderId)}" style="width:100%;">Save Tracking Details</button>
          </div>
        </div>
      `
        )
        .join("");
    }

    if (state.enquiries.length) {
      html += `<h3 style="font-size:15px;font-weight:800;margin:16px 0 8px;">Wholesale Enquiries (${state.enquiries.length})</h3>`;
      html += state.enquiries
        .map(
          (q) => `<div class="admin-item-card">
            <div style="display:flex;justify-content:space-between;font-weight:800;font-size:13px;"><span>${escapeHtml(q.name)} (${q.qty} pcs)</span><span style="color:var(--maroon);">${escapeHtml(q.id)}</span></div>
            <div style="font-size:12px;color:var(--ink-secondary);margin-top:4px;">Phone: ${escapeHtml(q.phone)} &middot; ${escapeHtml(q.category)}<br />${escapeHtml(q.notes || "No notes.")}</div>
          </div>`
        )
        .join("");
    }

    container.innerHTML = html;

    container.querySelectorAll("[data-view-proof]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const ord = state.orders.find((x) => x.orderId === btn.dataset.viewProof);
        if (ord && ord.screenshot) openImageLightbox(ord.screenshot, `Payment Proof • ${ord.orderId}`);
      });
    });

    container.querySelectorAll("[data-quick-status]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const ord = state.orders.find((x) => x.orderId === btn.dataset.oid);
        if (!ord) return;
        ord.status = btn.dataset.quickStatus;
        ord.rejectionNote = "";
        saveOrders();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
        syncAdminVisibility();
        renderAdmin();
        showToast(`${ord.orderId} marked ${ord.status}!`);
      });
    });

    container.querySelectorAll("[data-reject-oid]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const ord = state.orders.find((x) => x.orderId === btn.dataset.rejectOid);
        if (!ord) return;
        const reason = window.prompt("Rejection reason (shown to customer):", "UTR / payment screenshot mismatch");
        if (reason === null) return;
        ord.status = "Rejected";
        ord.rejectionNote = reason.trim();
        saveOrders();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
        syncAdminVisibility();
        renderAdmin();
        showToast(`${ord.orderId} Rejected.`);
      });
    });

    container.querySelectorAll("[data-save-tracking]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.dataset.saveTracking;
        const ord = state.orders.find((x) => x.orderId === id);
        if (!ord) return;
        ord.courier = container.querySelector(`[data-ord-courier="${id}"]`).value;
        ord.trackingId = container.querySelector(`[data-ord-trackid="${id}"]`).value.trim();
        ord.trackingUrl = container.querySelector(`[data-ord-trackurl="${id}"]`).value.trim();
        saveOrders();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
        renderAdmin();
        showToast(`Tracking updated for ${ord.orderId}!`);
      });
    });
  }

  function renderAdminProducts(container) {
    container.innerHTML = `
      <button type="button" class="btn-primary" id="btnAddProduct" style="margin-bottom:12px;">+ Add New Product (Unlimited)</button>
      ${state.products
        .map(
          (p) => `
        <div class="admin-item-card">
          <div class="admin-prod-row">
            <img src="${escapeHtml(safeUrl(p.image) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(p.title)}" />
            <div style="flex:1;min-width:0;">
              <div style="font-size:11px;font-weight:700;color:var(--gold-deep);">${escapeHtml(p.code)} &middot; ${escapeHtml(p.category)}</div>
              <div style="font-size:13.5px;font-weight:800;">${escapeHtml(p.title)}</div>
              <div style="font-size:13px;font-weight:800;color:var(--maroon);">${formatINR(p.price)} <span style="font-size:11px;color:var(--ink-muted);text-decoration:line-through;">${formatINR(p.mrp)}</span></div>
              <div style="font-size:11px;color:var(--ink-secondary);">Sizes: ${(p.sizes || ALL_SIZES).join(", ")}</div>
            </div>
          </div>
          <div class="admin-actions-row">
            <button type="button" class="btn-outline btn-sm" data-toggle-stock="${escapeHtml(p.id)}">${p.inStock ? "Mark Out of Stock" : "Mark In Stock"}</button>
            <button type="button" class="btn-outline btn-sm" data-edit-prod="${escapeHtml(p.id)}">Edit</button>
            <button type="button" class="btn-danger btn-sm" data-del-prod="${escapeHtml(p.id)}">Delete</button>
          </div>
        </div>
      `
        )
        .join("")}
    `;

    container.querySelector("#btnAddProduct").addEventListener("click", () => openProductEditor(null));
    container.querySelectorAll("[data-toggle-stock]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const p = state.products.find((x) => x.id === btn.dataset.toggleStock);
        if (!p) return;
        p.inStock = !p.inStock;
        saveProducts();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("products", p.id, p);
        renderAdmin();
        showToast(`${p.code} marked ${p.inStock ? "In Stock" : "Out of Stock"}.`);
      });
    });
    container.querySelectorAll("[data-edit-prod]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const p = state.products.find((x) => x.id === btn.dataset.editProd);
        if (p) openProductEditor(p);
      });
    });
    container.querySelectorAll("[data-del-prod]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const p = state.products.find((x) => x.id === btn.dataset.delProd);
        if (!p || !window.confirm(`Delete ${p.code} — ${p.title}?`)) return;
        state.products = state.products.filter((x) => x.id !== p.id);
        saveProducts();
        if (window.RRNovaCloud) window.RRNovaCloud.syncDeleteDoc("products", p.id);
        renderAdmin();
        showToast(`${p.code} deleted.`);
      });
    });
  }

  function renderAdminCategories(container) {
    container.innerHTML = `
      <form id="addCatForm" class="admin-item-card">
        <h3 style="margin:0 0 10px;font-size:14.5px;font-weight:800;color:var(--maroon);">Add Unlimited Categories</h3>
        <div style="display:flex;gap:8px;">
          <input class="form-input" name="catName" required placeholder="e.g. Sarees, Kids Wear, Footwear" />
          <button type="submit" class="btn-primary" style="width:auto;padding:0 18px;">Add</button>
        </div>
      </form>
      <div style="font-size:12px;font-weight:700;color:var(--ink-muted);margin:10px 0 8px;">Active Categories (${state.categories.length}) + Wholesale / Bulk</div>
      ${state.categories
        .map(
          (cat) => `
        <div class="cat-manage-row">
          <div>
            <strong>${escapeHtml(cat)}</strong>
            <div style="font-size:11px;color:var(--ink-muted);">${state.products.filter((p) => p.category === cat).length} products</div>
          </div>
          <button type="button" class="btn-danger btn-sm" data-del-cat="${escapeHtml(cat)}">Remove</button>
        </div>
      `
        )
        .join("")}
    `;

    container.querySelector("#addCatForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const val = String(new FormData(e.target).get("catName") || "").trim();
      if (!val) return;
      if (state.categories.some((c) => c.toLowerCase() === val.toLowerCase())) {
        return showToast("Category already exists.");
      }
      state.categories.push(val);
      saveCategories();
      if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("settings", "categories", { list: state.categories });
      renderAdmin();
      showToast(`Category "${val}" added!`);
    });

    container.querySelectorAll("[data-del-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const cat = btn.dataset.delCat;
        if (!window.confirm(`Remove category "${cat}"?`)) return;
        state.categories = state.categories.filter((c) => c !== cat);
        saveCategories();
        if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("settings", "categories", { list: state.categories });
        renderAdmin();
        showToast(`Removed "${cat}".`);
      });
    });
  }

  function openProductEditor(existing) {
    const isEdit = Boolean(existing);
    const p = existing || {
      id: "p-" + Date.now(),
      code: "RRN-" + (101 + state.products.length),
      title: "",
      category: state.categories[0] || "Kurti",
      price: 799,
      mrp: 1499,
      sizes: ["S", "M", "L", "XL", "XXL"],
      inStock: true,
      fabric: "Cotton-Silk Blend",
      description: "",
      image: "./assets/product-kurti.jpg",
      videoUrl: ""
    };
    let uploadedImg = p.image;

    openModal({
      title: isEdit ? `Edit ${p.code}` : "Add New Product",
      bodyHtml: `
        <form id="prodEditorForm">
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Product Code *</label>
              <input class="form-input" name="code" required value="${escapeHtml(p.code)}" />
            </div>
            <div class="form-group">
              <label class="form-label">Category *</label>
              <select class="form-select" name="category">
                ${state.categories.map((c) => `<option value="${escapeHtml(c)}" ${p.category === c ? "selected" : ""}>${escapeHtml(c)}</option>`).join("")}
              </select>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Title *</label>
            <input class="form-input" name="title" required value="${escapeHtml(p.title)}" placeholder="e.g. Royal Gold Silk Kurti" />
          </div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">Selling Price (₹) *</label><input class="form-input" name="price" type="number" min="1" required value="${escapeHtml(p.price)}" /></div>
            <div class="form-group"><label class="form-label">MRP (₹)</label><input class="form-input" name="mrp" type="number" min="0" value="${escapeHtml(p.mrp)}" /></div>
          </div>
          <div class="form-group">
            <label class="form-label">Available Sizes</label>
            <div style="display:flex;gap:10px;flex-wrap:wrap;padding:4px 0;">
              ${ALL_SIZES.map((sz) => `<label style="display:inline-flex;align-items:center;gap:5px;font-weight:700;font-size:12.5px;"><input type="checkbox" name="sizes" value="${sz}" ${(p.sizes || ALL_SIZES).includes(sz) ? "checked" : ""} style="width:17px;height:17px;accent-color:var(--maroon);" />${sz}</label>`).join("")}
            </div>
          </div>
          <div class="form-group"><label class="form-label">Fabric</label><input class="form-input" name="fabric" value="${escapeHtml(p.fabric || "")}" /></div>
          <div class="form-group">
            <label class="form-label">Product Image URL or Upload</label>
            <input class="form-input" name="image" id="prodImageUrl" value="${escapeHtml(p.image)}" placeholder="./assets/product-kurti.jpg or https://..." />
            <label class="btn-outline btn-sm" style="margin-top:6px;cursor:pointer;">
              <input type="file" id="prodImageFile" accept="image/*" style="display:none;" />
              Upload Product Photo
            </label>
          </div>
          <div class="form-group"><label class="form-label">Watch Real Video Link (Optional)</label><input class="form-input" name="videoUrl" value="${escapeHtml(p.videoUrl || "")}" placeholder="https://... (.mp4, YouTube, Reel)" /></div>
          <div class="form-group"><label class="form-label">Description</label><textarea class="form-textarea" name="description">${escapeHtml(p.description || "")}</textarea></div>
          <div class="switch-row">
            <div><div class="switch-label">In Stock</div><div class="switch-sub">Turn off to display Out of Stock</div></div>
            <label class="toggle"><input type="checkbox" name="inStock" ${p.inStock ? "checked" : ""} /><span class="toggle-slider"></span></label>
          </div>
        </form>
      `,
      footerHtml: `<button type="button" class="btn-primary" id="btnSaveProduct">${isEdit ? "Save Changes" : "Add to Store"}</button>`,
      onMount: (backdrop) => {
        const urlInput = backdrop.querySelector("#prodImageUrl");
        backdrop.querySelector("#prodImageFile").addEventListener("change", async (e) => {
          const f = e.target.files && e.target.files[0];
          if (!f) return;
          try {
            uploadedImg = await readLogoOrImageFile(f, 750, 0.78);
            urlInput.value = uploadedImg;
            showToast("Product photo ready!");
          } catch (err) {
            showToast(err.message);
          }
        });
        backdrop.querySelector("#btnSaveProduct").addEventListener("click", () => {
          const form = backdrop.querySelector("#prodEditorForm");
          if (!form.reportValidity()) return;
          const fd = new FormData(form);
          const sizes = fd.getAll("sizes");
          const updated = {
            id: p.id,
            code: String(fd.get("code") || "").trim(),
            category: String(fd.get("category") || state.categories[0] || "Kurti"),
            title: String(fd.get("title") || "").trim(),
            price: Number(fd.get("price")) || 0,
            mrp: Number(fd.get("mrp")) || 0,
            sizes: sizes.length ? sizes : [...ALL_SIZES],
            fabric: String(fd.get("fabric") || "").trim(),
            image: String(fd.get("image") || "").trim() || "./assets/product-kurti.jpg",
            videoUrl: String(fd.get("videoUrl") || "").trim(),
            description: String(fd.get("description") || "").trim(),
            inStock: Boolean(form.querySelector('[name="inStock"]').checked)
          };
          if (isEdit) {
            const idx = state.products.findIndex((x) => x.id === p.id);
            if (idx >= 0) state.products[idx] = updated;
          } else {
            state.products.unshift(updated);
          }
          saveProducts();
          if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("products", updated.id, updated);
          closeTopModal();
          renderAdmin();
          showToast(`${updated.code} saved!`);
        });
      }
    });
  }

  function renderAdminSettings(container) {
    const primary = (state.settings.banners && state.settings.banners[0]) || DEFAULT_SETTINGS.banners[0];

    container.innerHTML = `
      <form id="adminSettingsForm" class="admin-item-card">
        <h3 style="margin:0 0 12px;font-size:15px;font-weight:800;color:var(--maroon);">Dynamic App Branding &amp; Logo</h3>

        <div class="logo-preview-box">
          <img id="settingsLogoPreview" src="${escapeHtml(safeUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="Logo Preview" class="logo-preview-img" />
          <div style="flex:1;min-width:0;">
            <div style="font-size:13px;font-weight:800;">Live App Logo Preview</div>
            <div style="font-size:11px;color:var(--ink-muted);margin:2px 0 8px;">Scales cleanly (object-fit: contain) in Header, Login, and Footer.</div>
            <label class="btn-outline btn-sm" style="cursor:pointer;">
              <input type="file" id="logoFileInput" accept="image/png,image/jpeg,image/svg+xml" style="display:none;" />
              Upload PNG / JPG / SVG
            </label>
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">Logo URL (or Data URI)</label>
          <input class="form-input" name="logoUrl" id="logoUrlInput" value="${escapeHtml(state.settings.logoUrl)}" />
        </div>
        <div class="form-row">
          <div class="form-group"><label class="form-label">App Name</label><input class="form-input" name="appName" required value="${escapeHtml(state.settings.appName)}" /></div>
          <div class="form-group"><label class="form-label">Tagline</label><input class="form-input" name="tagline" value="${escapeHtml(state.settings.tagline)}" /></div>
        </div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">UPI Payment &amp; Admin Access</h3>
        <div class="form-group"><label class="form-label">Admin UPI ID</label><input class="form-input" name="upiId" value="${escapeHtml(state.settings.upiId)}" required /></div>
        <div class="form-group">
          <label class="form-label">QR Code Image URL or Upload</label>
          <input class="form-input" name="qrUrl" id="qrUrlInput" value="${escapeHtml(state.settings.qrUrl)}" />
          <label class="btn-outline btn-sm" style="margin-top:6px;cursor:pointer;">
            <input type="file" id="qrFileInput" accept="image/*" style="display:none;" />
            Upload UPI QR Image
          </label>
        </div>
        <div class="form-group"><label class="form-label">Designated Admin Email (Firestore role=admin)</label><input class="form-input" name="adminEmail" type="email" value="${escapeHtml(state.settings.adminEmail)}" /></div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">Primary Home Banner</h3>
        <div class="form-group"><label class="form-label">Badge / Kicker</label><input class="form-input" name="bKicker" value="${escapeHtml(primary.kicker)}" /></div>
        <div class="form-group"><label class="form-label">Title</label><input class="form-input" name="bTitle" value="${escapeHtml(primary.title)}" /></div>
        <div class="form-group"><label class="form-label">Subtitle</label><input class="form-input" name="bSubtitle" value="${escapeHtml(primary.subtitle)}" /></div>
        <div class="form-group"><label class="form-label">Banner Image URL</label><input class="form-input" name="bImage" value="${escapeHtml(primary.image)}" /></div>

        <button type="submit" class="btn-primary">Save All Branding &amp; Settings</button>
      </form>
    `;

    const logoPreview = container.querySelector("#settingsLogoPreview");
    const logoUrlInput = container.querySelector("#logoUrlInput");
    const qrUrlInput = container.querySelector("#qrUrlInput");

    container.querySelector("#logoFileInput").addEventListener("change", async (e) => {
      const f = e.target.files && e.target.files[0];
      if (!f) return;
      try {
        const dataUrl = await readLogoOrImageFile(f, 360, 0.9);
        logoUrlInput.value = dataUrl;
        logoPreview.src = dataUrl;
        showToast("Logo loaded — tap Save to apply globally!");
      } catch (err) {
        showToast(err.message);
      }
    });

    logoUrlInput.addEventListener("input", () => {
      const v = safeUrl(logoUrlInput.value);
      if (v) logoPreview.src = v;
    });

    container.querySelector("#qrFileInput").addEventListener("change", async (e) => {
      const f = e.target.files && e.target.files[0];
      if (!f) return;
      try {
        qrUrlInput.value = await readLogoOrImageFile(f, 520, 0.85);
        showToast("UPI QR loaded — tap Save to apply!");
      } catch (err) {
        showToast(err.message);
      }
    });

    container.querySelector("#adminSettingsForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      state.settings.appName = String(fd.get("appName") || "").trim() || "RR Nova";
      state.settings.tagline = String(fd.get("tagline") || "").trim();
      state.settings.logoUrl = String(fd.get("logoUrl") || "").trim() || "./assets/rr-nova-logo.svg";
      state.settings.upiId = String(fd.get("upiId") || "").trim();
      state.settings.qrUrl = String(fd.get("qrUrl") || "").trim() || "./assets/upi-qr.svg";
      state.settings.adminEmail = String(fd.get("adminEmail") || "").trim();
      state.settings.banners[0] = {
        ...primary,
        kicker: String(fd.get("bKicker") || "").trim(),
        title: String(fd.get("bTitle") || "").trim(),
        subtitle: String(fd.get("bSubtitle") || "").trim(),
        image: String(fd.get("bImage") || "").trim() || "./assets/hero-festive.jpg"
      };
      saveSettings();
      applyDynamicBranding();
      syncAdminVisibility();
      if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("settings", "store", state.settings);
      renderAdmin();
      showToast("Branding & store settings updated!");
    });
  }

  // ---------- User Account / Sign In / Settings Modal ----------
  function openAccountModal() {
    const cloudMode = (window.RRNovaCloud && window.RRNovaCloud.mode) || "local";
    const u = state.userProfile || {};
    const savedCfg = window.RRNovaCloud ? window.RRNovaCloud.getSavedFirebaseConfig() : null;

    openModal({
      title: "Account & Settings",
      bodyHtml: `
        <div style="text-align:center;margin-bottom:14px;">
          <img src="${escapeHtml(safeUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="${escapeHtml(state.settings.appName)}" class="login-hero-logo" />
          <div style="font-size:18px;font-weight:800;color:var(--maroon);letter-spacing:0.12em;">${escapeHtml(state.settings.appName)}</div>
          <div style="font-size:11px;color:var(--gold-deep);font-weight:700;letter-spacing:0.12em;text-transform:uppercase;">${escapeHtml(state.settings.tagline)}</div>
        </div>

        <form id="userProfileForm" class="admin-item-card">
          <div style="font-size:13.5px;font-weight:800;color:var(--maroon);margin-bottom:10px;">
            ${u.fullName ? "Update Your Profile & Address" : "Create Account / Save Profile"}
          </div>
          <div class="form-group">
            <label class="form-label">Real Full Name *</label>
            <input class="form-input" name="fullName" required value="${escapeHtml(u.fullName || "")}" placeholder="Enter your real full name" />
          </div>
          <div class="form-row">
            <div class="form-group">
              <label class="form-label">Mobile Number *</label>
              <input class="form-input" name="mobile" type="tel" maxlength="10" required value="${escapeHtml(u.mobile || "")}" placeholder="10-digit mobile" />
            </div>
            <div class="form-group">
              <label class="form-label">Email</label>
              <input class="form-input" name="email" type="email" value="${escapeHtml(u.email || "")}" placeholder="name@email.com" />
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Full Delivery Address (Pincode &amp; Landmark) *</label>
            <textarea class="form-textarea" name="address" required placeholder="House No., Street, Landmark, City, State - Pincode">${escapeHtml(u.address || "")}</textarea>
          </div>
          <button type="submit" class="btn-primary">Save Account Profile</button>
        </form>

        <div class="switch-row">
          <div>
            <div class="switch-label">Demo Admin Mode</div>
            <div class="switch-sub">Unlocks hidden Admin tab (auto-unlocked when Firestore users/{uid}.role === "admin")</div>
          </div>
          <label class="toggle">
            <input type="checkbox" id="toggleDemoAdmin" ${state.demoAdmin ? "checked" : ""} />
            <span class="toggle-slider"></span>
          </label>
        </div>

        ${
          cloudMode === "firebase"
            ? `<div class="admin-item-card">
                 <div style="font-size:13px;font-weight:800;margin-bottom:8px;">Firebase Cloud Auth</div>
                 ${
                   u.uid
                     ? `<div style="font-size:12.5px;margin-bottom:10px;">Signed in: <strong>${escapeHtml(u.email || u.fullName)}</strong> (role: ${escapeHtml(u.role || "customer")})</div>
                        <button type="button" class="btn-outline" id="btnFbSignOut" style="width:100%;">Sign Out</button>`
                     : `<button type="button" class="btn-primary" id="btnFbGoogle">Sign in with Google</button>`
                 }
               </div>`
            : ""
        }

        <div class="admin-item-card">
          <div style="font-size:13px;font-weight:800;margin-bottom:6px;">Firebase Config JSON (Optional)</div>
          <div class="form-hint" style="margin:0 0 6px;">Mode: <strong>${cloudMode === "firebase" ? "Firebase Connected" : "Local Preview (localStorage)"}</strong></div>
          <textarea class="form-textarea" id="fbConfigInput" placeholder='{"apiKey":"...","authDomain":"...","projectId":"..."}' style="font-family:monospace;font-size:11px;">${savedCfg ? escapeHtml(JSON.stringify(savedCfg, null, 2)) : ""}</textarea>
          <div class="admin-actions-row">
            <button type="button" class="btn-outline btn-sm" id="btnSaveFbConfig">Connect Firebase</button>
            <button type="button" class="btn-danger btn-sm" id="btnClearFbConfig">Local Only</button>
          </div>
        </div>

        <button type="button" class="btn-outline" id="btnResetDemoData" style="width:100%;">Reset Store Catalog to Default</button>
      `,
      onMount: (backdrop) => {
        backdrop.querySelector("#userProfileForm").addEventListener("submit", (e) => {
          e.preventDefault();
          const fd = new FormData(e.target);
          const fullName = String(fd.get("fullName") || "").trim();
          const mobile = String(fd.get("mobile") || "").replace(/\D/g, "");
          const email = String(fd.get("email") || "").trim();
          const address = String(fd.get("address") || "").trim();
          if (fullName.length < 2) return showToast("Enter your real full name.");
          if (mobile.length !== 10) return showToast("Enter a valid 10-digit mobile.");
          if (address.length < 8) return showToast("Enter your full delivery address.");

          state.userProfile = {
            ...(state.userProfile || {}),
            fullName,
            mobile,
            email,
            address,
            role: (state.userProfile && state.userProfile.role) || "customer"
          };
          saveUserProfile();
          if (window.RRNovaCloud && state.userProfile.uid) {
            window.RRNovaCloud.syncSaveDoc("users", state.userProfile.uid, state.userProfile);
          }
          syncAdminVisibility();
          if (state.activeTab === "orders") renderOrders();
          closeTopModal();
          showToast("Profile saved! Shown in your Orders tab.");
        });

        backdrop.querySelector("#toggleDemoAdmin").addEventListener("change", (e) => {
          state.demoAdmin = Boolean(e.target.checked);
          writeStorage(STORAGE_KEYS.demoAdmin, state.demoAdmin);
          syncAdminVisibility();
          showToast(state.demoAdmin ? "Admin dashboard unlocked!" : "Admin tab hidden.");
        });

        const gBtn = backdrop.querySelector("#btnFbGoogle");
        if (gBtn) {
          gBtn.addEventListener("click", async () => {
            try {
              await window.RRNovaCloud.signInWithGoogle();
              closeTopModal();
              showToast("Signed in with Google!");
            } catch (err) {
              showToast(err.message);
            }
          });
        }

        const outBtn = backdrop.querySelector("#btnFbSignOut");
        if (outBtn) {
          outBtn.addEventListener("click", async () => {
            await window.RRNovaCloud.signOut();
            state.userProfile = null;
            saveUserProfile();
            syncAdminVisibility();
            closeTopModal();
            showToast("Signed out.");
          });
        }

        backdrop.querySelector("#btnSaveFbConfig").addEventListener("click", async () => {
          try {
            const parsed = JSON.parse(backdrop.querySelector("#fbConfigInput").value.trim());
            if (!parsed.apiKey || !parsed.projectId) throw new Error("Missing apiKey or projectId.");
            writeStorage("rrnova_firebase_config_v1", parsed);
            const res = await window.RRNovaCloud.init(onCloudAuthChanged);
            showToast(res.mode === "firebase" ? "Firebase connected!" : "Using localStorage.");
            closeTopModal();
          } catch (err) {
            showToast("Invalid JSON: " + err.message);
          }
        });

        backdrop.querySelector("#btnClearFbConfig").addEventListener("click", () => {
          localStorage.removeItem("rrnova_firebase_config_v1");
          if (window.RRNovaCloud) window.RRNovaCloud.mode = "local";
          closeTopModal();
          showToast("Switched to localStorage mode.");
        });

        backdrop.querySelector("#btnResetDemoData").addEventListener("click", () => {
          if (!window.confirm("Reset catalog & branding to default RR Nova items? Placed orders stay safe.")) return;
          state.products = [...DEFAULT_PRODUCTS];
          state.categories = [...DEFAULT_CATEGORIES];
          state.settings = JSON.parse(JSON.stringify(DEFAULT_SETTINGS));
          saveProducts();
          saveCategories();
          saveSettings();
          applyDynamicBranding();
          renderHome();
          closeTopModal();
          showToast("Default RR Nova catalog restored.");
        });
      }
    });
  }

  async function onCloudAuthChanged(profile) {
    if (profile) {
      state.userProfile = { ...(state.userProfile || {}), ...profile };
      saveUserProfile();
    }
    syncAdminVisibility();
    if (window.RRNovaCloud && window.RRNovaCloud.mode === "firebase") {
      const rp = await window.RRNovaCloud.pullCollection("products");
      if (rp && rp.length) { state.products = rp; saveProducts(); renderHome(); }
      const ro = await window.RRNovaCloud.pullCollection("orders");
      if (ro && ro.length) {
        state.orders = ro.sort((a, b) => (b.createdAt || "").localeCompare(a.createdAt || ""));
        saveOrders();
        syncAdminVisibility();
        if (state.activeTab === "orders") renderOrders();
        if (state.activeTab === "admin") renderAdmin();
      }
    }
  }

  // ---------- Boot ----------
  function bindEvents() {
    document.querySelectorAll("[data-nav]").forEach((btn) => btn.addEventListener("click", () => switchTab(btn.dataset.nav)));
    document.getElementById("btnBrandHome").addEventListener("click", () => switchTab("home"));
    document.getElementById("btnOpenSizeChartHeader").addEventListener("click", () => openSizeChartModal("M"));
    document.getElementById("btnOpenAccount").addEventListener("click", openAccountModal);
    document.getElementById("btnBulkShortcut").addEventListener("click", () => { state.selectedCategory = "Wholesale"; switchTab("categories"); });

    const sIn = document.getElementById("homeSearchInput");
    const sClr = document.getElementById("homeSearchClear");
    sIn.addEventListener("input", () => { state.searchQuery = sIn.value; renderHome(); });
    sClr.addEventListener("click", () => { state.searchQuery = ""; sIn.value = ""; renderHome(); sIn.focus(); });

    const track = document.getElementById("heroTrack");
    if (track) {
      let timer = null;
      track.addEventListener("scroll", () => {
        clearTimeout(timer);
        timer = setTimeout(() => {
          const idx = Math.round(track.scrollLeft / (track.clientWidth || 1));
          state.heroIndex = idx;
          document.querySelectorAll("#heroDots .hero-dot").forEach((d, i) => d.classList.toggle("active", i === idx));
        }, 80);
      });
    }

    const installBtn = document.getElementById("btnInstallPwa");
    window.addEventListener("beforeinstallprompt", (e) => {
      e.preventDefault();
      state.deferredInstallPrompt = e;
      if (installBtn) installBtn.hidden = false;
    });
    if (installBtn) {
      installBtn.addEventListener("click", async () => {
        if (!state.deferredInstallPrompt) return;
        state.deferredInstallPrompt.prompt();
        await state.deferredInstallPrompt.userChoice;
        state.deferredInstallPrompt = null;
        installBtn.hidden = true;
      });
    }

    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape" && state.modalStack.length > 0) closeTopModal();
    });
  }

  function registerSW() {
    if (!("serviceWorker" in navigator)) return;
    if (window.location.protocol !== "https:" && window.location.hostname !== "localhost") return;
    navigator.serviceWorker.register("./sw.js").catch(() => {});
  }

  async function init() {
    bindEvents();
    applyDynamicBranding();
    syncAdminVisibility();
    renderHome();
    registerSW();
    if (window.RRNovaCloud) await window.RRNovaCloud.init(onCloudAuthChanged);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }
})();
