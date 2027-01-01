/* =====================================================================
   RR Nova by Ragib Rehan — Zero-Build GitHub Pages E-Commerce PWA
   Storage: Seamless localStorage fallback + Firebase Auth/Firestore ready
   Payments: Mode A Direct UPI Intent + Bank Match (Default),
             Mode B Optional WhatsApp Multi-Number Rotation,
             Mode C Razorpay Gateway Ready
   ===================================================================== */

(function () {
  "use strict";

  const STORAGE_KEYS = {
    products: "rrnova_products_v4",
    categories: "rrnova_categories_v4",
    orders: "rrnova_orders_v4",
    settings: "rrnova_settings_v4",
    enquiries: "rrnova_enquiries_v4",
    user: "rrnova_user_v4",
    demoAdmin: "rrnova_demo_admin_v4",
    orderSeq: "rrnova_order_seq_v4",
    wishlist: "rrnova_wishlist_v4",
    cart: "rrnova_cart_v4"
  };

  const PLACEHOLDER_IMG = "./assets/product-placeholder.svg";
  const IMG_ERR = `onerror="this.onerror=null;this.src='${PLACEHOLDER_IMG}';"`;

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
  const ORDER_FLOW = ["Awaiting Bank Match", "Confirmed", "Packed", "Dispatched", "Delivered"];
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
    // Payment Mode B — Optional WhatsApp with 3 backup numbers & active rotation
    whatsappEnabled: false,
    waNum1: "",
    waNum2: "",
    waNum3: "",
    waActiveSlot: 1,
    // Payment Mode C — Razorpay Gateway Ready
    razorpayEnabled: false,
    razorpayKeyId: "",
    banners: [
      {
        id: "bnr-1",
        kicker: "RR Nova Festive Edit",
        title: "Maroon & Gold Luxe Styles",
        subtitle: "Handpicked Kurtis, Plazo Sets, T-Shirts & Trousers delivered pan-India.",
        cta: "Shop Now",
        targetCategory: "All",
        image: "./assets/hero-festive.jpg"
      },
      {
        id: "bnr-2",
        kicker: "New Arrivals",
        title: "Everyday Tees & Pleated Trousers",
        subtitle: "Direct boutique pricing with instant UPI intent & calm order receipts.",
        cta: "Explore T-Shirts",
        targetCategory: "T-Shirt",
        image: "./assets/product-plazo.jpg"
      }
    ]
  };

  const DEFAULT_PRODUCTS = [
    // Kurti (2 distinct ethnic kurti model photos)
    {
      id: "p-101", code: "RRN-101", title: "Royal Maroon Zari Straight Kurti", category: "Kurti",
      price: 799, mrp: 1499, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "Cotton-Silk Blend",
      description: "Tailored deep maroon straight kurti featuring refined antique gold neckline embroidery and soft breathable lining.",
      image: "./assets/product-kurti.jpg", videoUrl: ""
    },
    {
      id: "p-102", code: "RRN-102", title: "Classic Maroon Yoke Daily Kurti", category: "Kurti",
      price: 699, mrp: 1299, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "Rayon Slub",
      description: "Refined everyday maroon kurti with crisp buttoned placket and minimal antique gold trim for office & casual wear.",
      image: "./assets/product-kurti-detail.jpg", videoUrl: ""
    },
    // Plazo Set (2 distinct plazo suit model photos)
    {
      id: "p-103", code: "RRN-103", title: "Ivory Gold Block-Print Plazo Set", category: "Plazo Set",
      price: 1299, mrp: 2299, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "Pure Mul Cotton",
      description: "2-piece ivory cream kurta paired with airy wide-leg palazzo trousers and delicate gold paisley block print.",
      image: "./assets/product-plazo.jpg", videoUrl: ""
    },
    {
      id: "p-104", code: "RRN-104", title: "Festive Cream Zari Plazo Co-Ord", category: "Plazo Set",
      price: 1499, mrp: 2599, sizes: ["M", "L", "XL", "XXL"], inStock: true,
      fabric: "Cotton-Chanderi Blend",
      description: "Embroidered maroon kurta set paired with wide palazzo bottoms and shimmering cream-gold sheer dupatta.",
      image: "./assets/product-festive-set.jpg", videoUrl: ""
    },
    // Suit (2 distinct festive salwar suit model photos)
    {
      id: "p-105", code: "RRN-105", title: "Burgundy Festive Embroidered Suit", category: "Suit",
      price: 1899, mrp: 3299, sizes: ["M", "L", "XL", "XXL"], inStock: true,
      fabric: "Silk Blend + Organza Dupatta",
      description: "3-piece festive salwar suit with intricate gold yoke embroidery and a sheer scalloped organza dupatta.",
      image: "./assets/product-suit.jpg", videoUrl: ""
    },
    {
      id: "p-106", code: "RRN-106", title: "Heritage Zari Silk Festive Suit", category: "Suit",
      price: 2199, mrp: 3799, sizes: ["M", "L", "XL", "XXL"], inStock: true,
      fabric: "Chanderi Silk Blend",
      description: "Statement festive maroon kurta suit with woven border detail and champagne gold sheer organza dupatta.",
      image: "./assets/product-festive-set.jpg", videoUrl: ""
    },
    // Dupatta (2 distinct draped dupatta model photos)
    {
      id: "p-107", code: "RRN-107", title: "Sheer Organza Gold Buti Dupatta", category: "Dupatta",
      price: 549, mrp: 999, sizes: ["Free Size"], inStock: true,
      fabric: "Soft Organza (2.25m)",
      description: "Lightweight wine-rose organza dupatta finished with antique gold embroidered border and woven buti accents.",
      image: "./assets/product-dupatta.jpg", videoUrl: ""
    },
    {
      id: "p-108", code: "RRN-108", title: "Wine Zari Border Festive Dupatta", category: "Dupatta",
      price: 649, mrp: 1199, sizes: ["Free Size"], inStock: true,
      fabric: "Tissue Organza (2.5m)",
      description: "Gracefully draped deep burgundy festive dupatta edged with fine zari scallop trim for bridal & festive suits.",
      image: "./assets/product-suit.jpg", videoUrl: ""
    },
    // T-Shirt (2 BRAND NEW real streetwear T-shirt model photos!)
    {
      id: "p-109", code: "RRN-109", title: "Nova Ivory Oversized Cotton T-Shirt", category: "T-Shirt",
      price: 499, mrp: 999, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "220 GSM Combed Cotton",
      description: "Crisp heavyweight ivory oversized streetwear tee crafted for structured drop-shoulder fit and breathable comfort.",
      image: "./assets/product-tshirt-oversized.jpg", videoUrl: ""
    },
    {
      id: "p-110", code: "RRN-110", title: "Classic Maroon Drop-Shoulder T-Shirt", category: "T-Shirt",
      price: 599, mrp: 1099, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "240 GSM French Terry Cotton",
      description: "Rich deep maroon relaxed crewneck T-shirt with durable ribbed collar and effortless modern everyday drape.",
      image: "./assets/product-tshirt-maroon.jpg", videoUrl: ""
    },
    // Pant / Trousers (2 BRAND NEW real tailored trousers & cargo model photos!)
    {
      id: "p-111", code: "RRN-111", title: "Tailored Beige Wide-Leg Pleated Trousers", category: "Pant / Trousers",
      price: 899, mrp: 1599, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "Breathable Cotton Twill",
      description: "High-waisted beige pleated wide-leg trousers with tailored front creases, side pockets, and crisp drape.",
      image: "./assets/product-trousers-pleated.jpg", videoUrl: ""
    },
    {
      id: "p-112", code: "RRN-112", title: "Charcoal Tapered Utility Cargo Pants", category: "Pant / Trousers",
      price: 949, mrp: 1699, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true,
      fabric: "Stretch Cotton Ripstop",
      description: "Modern charcoal black tapered cargo trousers featuring dual flap utility pockets and comfortable mid-high rise.",
      image: "./assets/product-trousers-cargo.jpg", videoUrl: ""
    },
    // Nighty (2 loungewear / cotton nighty photos)
    {
      id: "p-113", code: "RRN-113", title: "Soft Ivory Paisley Cotton Nighty", category: "Nighty",
      price: 649, mrp: 1099, sizes: ["M", "L", "XL", "XXL", "Free Size"], inStock: true,
      fabric: "100% Combed Cotton",
      description: "Relaxed-fit breathable gold paisley printed cotton nighty designed for effortless comfort across warm Indian nights.",
      image: "./assets/product-nighty.jpg", videoUrl: ""
    },
    {
      id: "p-114", code: "RRN-114", title: "Airy Block-Print Lounge Nighty Set", category: "Nighty",
      price: 749, mrp: 1299, sizes: ["M", "L", "XL", "XXL", "Free Size"], inStock: false,
      fabric: "Pure Mulmul Cotton",
      description: "Feather-light breathable ivory loungewear set with relaxed straight silhouette. Restocking soon.",
      image: "./assets/product-plazo.jpg", videoUrl: ""
    }
  ];

  // ---------- Google Drive Share-Link Auto-Converter ----------
  function formatImageUrl(rawUrl) {
    const url = String(rawUrl || "").trim();
    if (!url) return "";
    if (url.startsWith("./") || url.startsWith("data:image/")) return url;

    // Match drive.google.com/file/d/FILE_ID/...
    const fileMatch = url.match(/drive\.google\.com\/file\/d\/([a-zA-Z0-9_-]+)/i);
    if (fileMatch && fileMatch[1]) {
      return `https://lh3.googleusercontent.com/d/${fileMatch[1]}`;
    }
    // Match drive.google.com/open?id=FILE_ID or drive.google.com/uc?id=FILE_ID
    const idMatch = url.match(/drive\.google\.com\/(?:open|uc)\?(?:[^#]*&)?id=([a-zA-Z0-9_-]+)/i);
    if (idMatch && idMatch[1]) {
      return `https://lh3.googleusercontent.com/d/${idMatch[1]}`;
    }
    try {
      const p = new URL(url, window.location.href);
      if (p.protocol === "https:" || p.protocol === "http:") return url;
    } catch (_) {}
    return "";
  }
  window.formatImageUrl = formatImageUrl;

  // ---------- Utilities ----------
  function escapeHtml(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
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
      showToast("Storage full — try a smaller file or URL.");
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
    try { document.execCommand("copy"); showToast(`${label || "Copied"}: ${text}`); }
    catch (_) { showToast(text); }
    document.body.removeChild(ta);
  }

  function readLogoOrImageFile(file, maxSide = 720, quality = 0.78) {
    return new Promise((resolve, reject) => {
      if (!file || !file.type.startsWith("image/")) return reject(new Error("Select a valid PNG, JPG, or SVG image."));
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("Could not read file."));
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
            if (w >= h) { h = Math.round((h * maxSide) / w); w = maxSide; }
            else { w = Math.round((w * maxSide) / h); h = maxSide; }
          }
          const c = document.createElement("canvas");
          c.width = w; c.height = h;
          c.getContext("2d").drawImage(img, 0, 0, w, h);
          resolve(file.type === "image/png" ? c.toDataURL("image/png") : c.toDataURL("image/jpeg", quality));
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
      return new Date(iso).toLocaleString("en-IN", { day: "numeric", month: "short", year: "numeric", hour: "2-digit", minute: "2-digit" });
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
      default: return "status-awaiting"; // Calm reassuring green!
    }
  }

  function getActiveWhatsappNumber() {
    const slot = Number(state.settings.waActiveSlot) || 1;
    const raw = slot === 2 ? state.settings.waNum2 : slot === 3 ? state.settings.waNum3 : state.settings.waNum1;
    return String(raw || state.settings.waNum1 || state.settings.waNum2 || state.settings.waNum3 || "").replace(/\D/g, "");
  }

  function buildWhatsappUrl(order) {
    const num = getActiveWhatsappUrlNumber();
    if (!num) return "";
    const msg =
      `Hello ${state.settings.appName}, sharing payment screenshot / enquiry for my order:\n` +
      `Order ID: ${order.orderId}\n` +
      `Name: ${order.customerName}\n` +
      `Amount: ${formatINR(order.price)}\n` +
      `Payer / Bank: ${order.payerBank || "N/A"}`;
    return `https://wa.me/${num}?text=${encodeURIComponent(msg)}`;
  }

  function getActiveWhatsappUrlNumber() {
    const digits = getActiveWhatsappNumber();
    if (!digits) return "";
    return digits.length === 10 ? "91" + digits : digits;
  }

  function getUpiIntentUrl(amount) {
    const pa = encodeURIComponent(state.settings.upiId || "rrnova.ragib@upi");
    const pn = encodeURIComponent(state.settings.appName || "RR Nova");
    const am = encodeURIComponent(Number(amount || 0).toFixed(2));
    return `upi://pay?pa=${pa}&pn=${pn}&am=${am}&cu=INR`;
  }

  function getCategoryThumb(cat) {
    const map = {
      "Kurti": "./assets/product-kurti.jpg",
      "Plazo Set": "./assets/product-plazo.jpg",
      "Suit": "./assets/product-suit.jpg",
      "Dupatta": "./assets/product-dupatta.jpg",
      "Nighty": "./assets/product-nighty.jpg",
      "T-Shirt": "./assets/product-tshirt-oversized.jpg",
      "Pant / Trousers": "./assets/product-trousers-pleated.jpg",
      "Wholesale": "./assets/product-wholesale-rack.jpg"
    };
    return map[cat] || "";
  }

  function initialsOf(name) {
    const parts = String(name || "G").trim().split(/\s+/);
    return ((parts[0] && parts[0][0]) || "R").toUpperCase() + ((parts[1] && parts[1][0]) || "").toUpperCase();
  }

  // ---------- App State (with smooth migration from v3 orders/user) ----------
  const state = {
    products: readStorage(STORAGE_KEYS.products, null) || [...DEFAULT_PRODUCTS],
    categories: readStorage(STORAGE_KEYS.categories, null) || [...DEFAULT_CATEGORIES],
    orders: readStorage(STORAGE_KEYS.orders, null) || readStorage("rrnova_orders_v3", []),
    settings: { ...DEFAULT_SETTINGS, ...(readStorage(STORAGE_KEYS.settings, {}) || {}) },
    enquiries: readStorage(STORAGE_KEYS.enquiries, null) || readStorage("rrnova_enquiries_v3", []),
    userProfile: readStorage(STORAGE_KEYS.user, null) || readStorage("rrnova_user_v3", null),
    demoAdmin: Boolean(readStorage(STORAGE_KEYS.demoAdmin, null) ?? readStorage("rrnova_demo_admin_v3", false)),
    wishlistIds: readStorage(STORAGE_KEYS.wishlist, []),
    cartItems: readStorage(STORAGE_KEYS.cart, []),
    activeTab: "home",
    selectedCategory: "All",
    searchQuery: "",
    adminSubTab: "orders",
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
  function saveWishlist() { writeStorage(STORAGE_KEYS.wishlist, state.wishlistIds); syncHeaderBadges(); }
  function saveCart() { writeStorage(STORAGE_KEYS.cart, state.cartItems); syncHeaderBadges(); }

  function syncHeaderBadges() {
    const wishBadge = document.getElementById("wishlistCountBadge");
    if (wishBadge) {
      const wc = state.wishlistIds.length;
      wishBadge.textContent = String(wc);
      wishBadge.classList.toggle("hidden", wc === 0);
    }
    const cartBadge = document.getElementById("cartCountBadge");
    if (cartBadge) {
      const cc = state.cartItems.reduce((s, item) => s + (Number(item.qty) || 1), 0);
      cartBadge.textContent = String(cc);
      cartBadge.classList.toggle("hidden", cc === 0);
    }
  }

  function isAdminAuthorized() {
    if (state.demoAdmin) return true;
    const u = state.userProfile;
    if (!u) return false;
    if (String(u.role || "").toLowerCase() === "admin") return true;
    const designated = String(state.settings.adminEmail || "").trim().toLowerCase();
    const userEmail = String(u.email || "").trim().toLowerCase();
    return Boolean(designated && userEmail && designated === userEmail);
  }

  function applyDynamicBranding() {
    const name = state.settings.appName || "RR Nova";
    const tagline = state.settings.tagline || "by Ragib Rehan";
    const logo = formatImageUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg";

    document.title = `${name} — ${tagline}`;
    document.querySelectorAll(".js-brand-name").forEach((el) => { el.textContent = name; });
    document.querySelectorAll(".js-brand-tagline").forEach((el) => { el.textContent = tagline; });
    document.querySelectorAll(".js-brand-logo").forEach((el) => { el.src = logo; });

    const strip = document.getElementById("promoStrip");
    if (strip) {
      strip.innerHTML = `<span>${escapeHtml(name)} Festive Edit</span> &nbsp;&bull;&nbsp; Direct UPI Checkout &nbsp;&bull;&nbsp; Pan-India Shipping`;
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

    const awaitingCount = state.orders.filter((o) => o.status === "Awaiting Bank Match" || o.status === "Pending Verification").length;
    if (pendingBadge) {
      pendingBadge.textContent = String(awaitingCount);
      pendingBadge.classList.toggle("hidden", !allowed || awaitingCount === 0);
    }

    const ordersBadge = document.getElementById("ordersNavBadge");
    if (ordersBadge) {
      ordersBadge.textContent = String(state.orders.length);
      ordersBadge.classList.toggle("hidden", state.orders.length === 0);
    }

    if (!allowed && state.activeTab === "admin") switchTab("home");
  }

  function switchTab(tab) {
    if (tab === "admin" && !isAdminAuthorized()) return showToast("Admin access required.");
    state.activeTab = tab;

    document.querySelectorAll(".tab-panel").forEach((el) => {
      const isMatch = el.id === `tab-${tab}`;
      el.classList.toggle("active", isMatch);
      if (el.id === "tab-admin") el.classList.toggle("hidden", !isMatch || !isAdminAuthorized());
    });

    document.querySelectorAll("#bottomNav .nav-item").forEach((btn) => btn.classList.toggle("active", btn.dataset.nav === tab));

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

    track.innerHTML = banners.map((b) => `
      <div class="hero-card">
        <img src="${escapeHtml(formatImageUrl(b.image) || "./assets/hero-festive.jpg")}" alt="${escapeHtml(b.title)}" ${IMG_ERR} />
        <div class="hero-overlay">
          <div class="hero-kicker">${escapeHtml(b.kicker || "New Arrival")}</div>
          <h1 class="hero-title">${escapeHtml(b.title)}</h1>
          <p class="hero-subtitle">${escapeHtml(b.subtitle)}</p>
          <button type="button" class="hero-cta" data-banner-cat="${escapeHtml(b.targetCategory || "All")}">${escapeHtml(b.cta || "Shop Now")}</button>
        </div>
      </div>
    `).join("");

    dots.innerHTML = banners.map((_, i) => `<button type="button" class="hero-dot ${i === state.heroIndex ? "active" : ""}" aria-label="Banner ${i + 1}" data-dot="${i}"></button>`).join("");

    track.querySelectorAll("[data-banner-cat]").forEach((btn) => {
      btn.addEventListener("click", () => { state.selectedCategory = btn.dataset.bannerCat || "All"; switchTab("categories"); });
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
    strip.innerHTML = items.map((cat) => {
      const thumb = getCategoryThumb(cat);
      if (cat === "Wholesale") {
        return `<button type="button" class="cat-bubble" data-quick-cat="Wholesale"><span class="cat-bubble-ring wholesale-img"><img src="${escapeHtml(thumb)}" alt="Wholesale & Bulk" ${IMG_ERR} /></span><span class="cat-bubble-label">Wholesale</span></button>`;
      }
      return `<button type="button" class="cat-bubble" data-quick-cat="${escapeHtml(cat)}">${thumb ? `<span class="cat-bubble-ring"><img src="${escapeHtml(thumb)}" alt="${escapeHtml(cat)}" ${IMG_ERR} /></span>` : `<span class="cat-bubble-ring text-ring">${escapeHtml(cat.slice(0, 3))}</span>`}<span class="cat-bubble-label">${escapeHtml(cat)}</span></button>`;
    }).join("");

    strip.querySelectorAll("[data-quick-cat]").forEach((btn) => {
      btn.addEventListener("click", () => { state.selectedCategory = btn.dataset.quickCat; switchTab("categories"); });
    });
  }

  function toggleWishlist(productId) {
    const exists = state.wishlistIds.includes(productId);
    state.wishlistIds = exists
      ? state.wishlistIds.filter((id) => id !== productId)
      : [productId, ...state.wishlistIds];
    saveWishlist();
    showToast(exists ? "Removed from Wishlist" : "Saved to Wishlist ♥");
    document.querySelectorAll(`[data-wish-toggle="${CSS.escape(productId)}"]`).forEach((btn) => {
      btn.classList.toggle("active", !exists);
      btn.setAttribute("aria-pressed", String(!exists));
    });
  }

  function addToCart(product, size) {
    const idx = state.cartItems.findIndex((i) => i.productId === product.id && i.size === size);
    if (idx >= 0) {
      state.cartItems[idx].qty = Math.min(10, (Number(state.cartItems[idx].qty) || 1) + 1);
    } else {
      state.cartItems.unshift({ productId: product.id, size, qty: 1 });
    }
    saveCart();
    showToast(`${product.code} (${size}) added to Bag ✓`);
  }

  function openWishlistModal() {
    const items = state.wishlistIds.map((id) => state.products.find((p) => p.id === id)).filter(Boolean);
    openModal({
      title: `My Wishlist (${items.length})`,
      bodyHtml: items.length
        ? items.map((p) => `
            <div class="mini-list-item">
              <img src="${escapeHtml(formatImageUrl(p.image) || PLACEHOLDER_IMG)}" alt="${escapeHtml(p.title)}" ${IMG_ERR} />
              <div style="flex:1;min-width:0;">
                <div style="font-size:13px;font-weight:800;">${escapeHtml(p.title)}</div>
                <div style="font-size:11.5px;color:var(--ink-secondary);">${escapeHtml(p.code)} &middot; <strong style="color:var(--maroon);">${formatINR(p.price)}</strong></div>
                <div style="display:flex;gap:6px;margin-top:6px;">
                  <button type="button" class="btn-outline btn-sm" data-wish-view="${escapeHtml(p.id)}">View</button>
                  <button type="button" class="btn-danger btn-sm" data-wish-rm="${escapeHtml(p.id)}">Remove</button>
                </div>
              </div>
            </div>
          `).join("")
        : `<div class="empty-state"><h3 class="empty-title">No saved items yet</h3><p class="empty-sub">Tap the heart icon on any style to save it here.</p><button type="button" class="btn-primary btn-sm" style="width:auto;padding:0 20px;" data-close-modal>Explore Styles</button></div>`,
      onMount: (b) => {
        b.querySelectorAll("[data-wish-view]").forEach((btn) => btn.addEventListener("click", () => {
          const prod = state.products.find((x) => x.id === btn.dataset.wishView);
          closeTopModal();
          if (prod) openProductDetail(prod);
        }));
        b.querySelectorAll("[data-wish-rm]").forEach((btn) => btn.addEventListener("click", () => {
          toggleWishlist(btn.dataset.wishRm);
          closeTopModal();
          openWishlistModal();
        }));
      }
    });
  }

  function openCartModal() {
    const entries = state.cartItems
      .map((ci) => ({ ...ci, product: state.products.find((p) => p.id === ci.productId) }))
      .filter((e) => Boolean(e.product));
    const subtotal = entries.reduce((sum, e) => sum + e.product.price * (Number(e.qty) || 1), 0);

    openModal({
      title: `Shopping Bag (${entries.reduce((s, e) => s + (Number(e.qty) || 1), 0)})`,
      bodyHtml: entries.length
        ? entries.map((e, idx) => `
            <div class="mini-list-item">
              <img src="${escapeHtml(formatImageUrl(e.product.image) || PLACEHOLDER_IMG)}" alt="${escapeHtml(e.product.title)}" ${IMG_ERR} />
              <div style="flex:1;min-width:0;">
                <div style="font-size:13px;font-weight:800;">${escapeHtml(e.product.title)}</div>
                <div style="font-size:11.5px;color:var(--ink-secondary);">${escapeHtml(e.product.code)} &middot; Size <strong>${escapeHtml(e.size)}</strong></div>
                <div style="font-size:13.5px;font-weight:800;color:var(--maroon);margin-top:2px;">${formatINR(e.product.price * e.qty)}</div>
                <div style="display:flex;align-items:center;justify-content:space-between;margin-top:6px;gap:6px;">
                  <div class="qty-stepper">
                    <button type="button" data-cart-dec="${idx}" aria-label="Decrease quantity">&minus;</button>
                    <span>${e.qty}</span>
                    <button type="button" data-cart-inc="${idx}" aria-label="Increase quantity">+</button>
                  </div>
                  <div style="display:flex;gap:6px;">
                    <button type="button" class="btn-outline btn-sm" data-cart-buy="${idx}">Order</button>
                    <button type="button" class="btn-danger btn-sm" data-cart-rm="${idx}">&times;</button>
                  </div>
                </div>
              </div>
            </div>
          `).join("") + `<div style="display:flex;justify-content:space-between;align-items:center;padding:10px 4px;font-size:15px;font-weight:800;border-top:1px solid var(--border);margin-top:6px;"><span>Bag Subtotal</span><span style="color:var(--maroon);">${formatINR(subtotal)}</span></div>`
        : `<div class="empty-state"><h3 class="empty-title">Your Bag is empty</h3><p class="empty-sub">Tap any outfit and hit "Add to Bag" to save it for quick checkout.</p><button type="button" class="btn-primary btn-sm" style="width:auto;padding:0 20px;" data-close-modal>Start Shopping</button></div>`,
      footerHtml: entries.length
        ? `<div class="detail-footer-row"><button type="button" class="btn-outline" id="btnClearCart">Clear Bag</button><button type="button" class="btn-primary" id="btnCheckoutFirst">Checkout &bull; ${formatINR(entries[0].product.price)}</button></div>`
        : "",
      onMount: (b) => {
        b.querySelectorAll("[data-cart-dec]").forEach((btn) => btn.addEventListener("click", () => {
          const i = Number(btn.dataset.cartDec);
          if (state.cartItems[i].qty > 1) state.cartItems[i].qty -= 1;
          else state.cartItems.splice(i, 1);
          saveCart(); closeTopModal(); openCartModal();
        }));
        b.querySelectorAll("[data-cart-inc]").forEach((btn) => btn.addEventListener("click", () => {
          const i = Number(btn.dataset.cartInc);
          state.cartItems[i].qty = Math.min(10, (state.cartItems[i].qty || 1) + 1);
          saveCart(); closeTopModal(); openCartModal();
        }));
        b.querySelectorAll("[data-cart-rm]").forEach((btn) => btn.addEventListener("click", () => {
          state.cartItems.splice(Number(btn.dataset.cartRm), 1);
          saveCart(); closeTopModal(); openCartModal();
        }));
        b.querySelectorAll("[data-cart-buy]").forEach((btn) => btn.addEventListener("click", () => {
          const entry = entries[Number(btn.dataset.cartBuy)];
          closeTopModal();
          if (entry && entry.product) openCheckoutModal(entry.product, entry.size);
        }));
        const clr = b.querySelector("#btnClearCart");
        if (clr) clr.addEventListener("click", () => { state.cartItems = []; saveCart(); closeTopModal(); showToast("Bag cleared."); });
        const chk = b.querySelector("#btnCheckoutFirst");
        if (chk) chk.addEventListener("click", () => { closeTopModal(); openCheckoutModal(entries[0].product, entries[0].size); });
      }
    });
  }

  function productCardHtml(p) {
    const pct = discountPct(p.price, p.mrp);
    const imgSrc = formatImageUrl(p.image) || PLACEHOLDER_IMG;
    const hasVideo = Boolean(formatImageUrl(p.videoUrl));
    const sizesStr = (Array.isArray(p.sizes) ? p.sizes : ALL_SIZES).join(", ");
    const wished = state.wishlistIds.includes(p.id);
    return `
      <article class="product-card">
        <div class="product-media" data-open-product="${escapeHtml(p.id)}">
          <img src="${escapeHtml(imgSrc)}" alt="${escapeHtml(p.title)}" loading="lazy" ${IMG_ERR} />
          <span class="code-chip">${escapeHtml(p.code)}</span>
          ${pct > 0 ? `<span class="discount-chip">${pct}% OFF</span>` : ""}
          ${hasVideo ? `<button type="button" class="video-chip-btn" data-watch-video="${escapeHtml(p.id)}">&#9654; Video</button>` : ""}
          <button type="button" class="wish-btn ${wished ? "active" : ""}" data-wish-toggle="${escapeHtml(p.id)}" aria-label="Save to Wishlist" aria-pressed="${wished}">
            <svg viewBox="0 0 24 24"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" /></svg>
          </button>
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
    container.querySelectorAll("[data-wish-toggle]").forEach((btn) => {
      btn.addEventListener("click", (e) => {
        e.stopPropagation();
        toggleWishlist(btn.dataset.wishToggle);
      });
    });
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
      ? state.products.filter((p) => p.title.toLowerCase().includes(q) || p.code.toLowerCase().includes(q) || p.category.toLowerCase().includes(q))
      : state.products;

    if (heading) heading.innerHTML = q ? `Results for <span class="accent">"${escapeHtml(state.searchQuery.trim())}"</span>` : `Trending <span class="accent">Now</span>`;
    if (count) count.textContent = `${list.length} item${list.length === 1 ? "" : "s"}`;

    if (!list.length) {
      grid.innerHTML = `<div class="empty-state" style="grid-column:1/-1;"><h3 class="empty-title">No products found</h3><p class="empty-sub">Try Kurti, T-Shirt, Trousers, Suit, or RRN-101.</p><button type="button" class="btn-outline" id="btnResetSearch">Show All Styles</button></div>`;
      const rb = document.getElementById("btnResetSearch");
      if (rb) rb.addEventListener("click", () => { state.searchQuery = ""; document.getElementById("homeSearchInput").value = ""; renderHome(); });
      return;
    }
    grid.innerHTML = list.map(productCardHtml).join("");
    bindProductCards(grid);
  }

  // ---------- Categories & Wholesale ----------
  function renderCategories() {
    const pills = document.getElementById("categoryPills");
    const content = document.getElementById("categoryContent");
    if (!pills || !content) return;

    const allCats = ["All", ...state.categories, "Wholesale"];
    pills.innerHTML = allCats.map((cat) => `<button type="button" class="pill ${state.selectedCategory === cat ? "active" : ""}" data-cat="${escapeHtml(cat)}">${escapeHtml(cat === "Wholesale" ? "Wholesale / Bulk" : cat)}</button>`).join("");
    pills.querySelectorAll("[data-cat]").forEach((btn) => btn.addEventListener("click", () => { state.selectedCategory = btn.dataset.cat; renderCategories(); }));

    if (state.selectedCategory === "Wholesale") {
      const u = state.userProfile || {};
      content.innerHTML = `
        <div class="wholesale-card">
          <img src="./assets/product-wholesale-rack.jpg" alt="Curated Wholesale Fashion Rack" class="wholesale-showcase" ${IMG_ERR} />
          <div class="wholesale-banner">
            <h3>Wholesale &amp; Boutique Bulk Enquiry</h3>
            <p>Direct pricing for boutiques &amp; resellers (min 10 sets). Submit inside ${escapeHtml(state.settings.appName)}.</p>
          </div>
          <form id="wholesaleForm">
            <div class="form-group"><label class="form-label">Business / Your Name *</label><input class="form-input" name="name" required value="${escapeHtml(u.fullName || "")}" placeholder="e.g. Nova Boutique" /></div>
            <div class="form-row">
              <div class="form-group"><label class="form-label">Mobile *</label><input class="form-input" name="phone" type="tel" maxlength="10" required value="${escapeHtml(u.mobile || "")}" /></div>
              <div class="form-group"><label class="form-label">Qty (Pcs)</label><input class="form-input" name="qty" type="number" min="10" value="20" required /></div>
            </div>
            <div class="form-group"><label class="form-label">Category</label><select class="form-select" name="category"><option value="Mixed Catalog">Mixed Catalog</option>${state.categories.map((c) => `<option value="${escapeHtml(c)}">${escapeHtml(c)}</option>`).join("")}</select></div>
            <div class="form-group"><label class="form-label">City &amp; Notes</label><textarea class="form-textarea" name="notes" placeholder="City, preferred codes"></textarea></div>
            <button type="submit" class="btn-primary">Submit Bulk Enquiry</button>
          </form>
        </div>
      `;
      document.getElementById("wholesaleForm").addEventListener("submit", (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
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
        e.target.reset();
        showToast(`Enquiry ${enquiry.id} received!`);
      });
      return;
    }

    const filtered = state.selectedCategory === "All" ? state.products : state.products.filter((p) => p.category === state.selectedCategory);
    if (!filtered.length) {
      content.innerHTML = `<div class="empty-state"><h3 class="empty-title">No items in ${escapeHtml(state.selectedCategory)} yet</h3><p class="empty-sub">Admin can add unlimited products to this category anytime.</p></div>`;
      return;
    }
    content.innerHTML = `<div class="product-grid" id="catProductGrid">${filtered.map(productCardHtml).join("")}</div>`;
    bindProductCards(document.getElementById("catProductGrid"));
  }

  // ---------- Video & Size Chart ----------
  function openVideoModal(product) {
    const url = formatImageUrl(product.videoUrl);
    if (!url) return showToast("No video link added for this product.");
    const isDirect = /\.(mp4|webm|ogg)(\?.*)?$/i.test(url);
    openModal({
      title: `Real Video • ${product.code}`,
      center: true,
      bodyHtml: isDirect
        ? `<video controls playsinline style="width:100%;border-radius:14px;background:#000;max-height:60vh;" src="${escapeHtml(url)}"></video>`
        : `<div style="text-align:center;padding:12px;"><p style="font-size:13.5px;color:var(--ink-secondary);margin:0 0 16px;">Watch real video for <strong>${escapeHtml(product.title)}</strong>.</p><a href="${escapeHtml(url)}" target="_blank" rel="noopener noreferrer" class="btn-primary" style="text-decoration:none;">Open Real Video</a></div>`
    });
  }

  function openSizeChartModal(activeSize = "M", onSelectSize = null) {
    const rows = SIZE_CHART.map((r) => `
      <tr class="${r.size === activeSize ? "selected-row" : ""}" ${onSelectSize ? `data-pick-size="${escapeHtml(r.size)}" style="cursor:pointer;"` : ""}>
        <td><strong>${escapeHtml(r.size)}</strong></td>
        <td>${escapeHtml(r.chest)}</td>
        <td>${escapeHtml(r.waist)}</td>
        <td>${escapeHtml(r.length)}</td>
        <td>${escapeHtml(r.bottom)}</td>
      </tr>
    `).join("");
    openModal({
      title: "Interactive Size Chart (Inches)",
      center: true,
      bodyHtml: `
        <p style="font-size:12.5px;color:var(--ink-secondary);margin:0 0 12px;">Measure chest flat and double it. ${onSelectSize ? "Tap a row to select." : ""}</p>
        <table class="size-table"><thead><tr><th>Size</th><th>Chest</th><th>Waist</th><th>Length</th><th>Bottom</th></tr></thead><tbody>${rows}</tbody></table>
        <div class="policy-box" style="margin-top:14px;cursor:default;"><span>Size exchange is only eligible with an Unboxing Video. Customer bears return/exchange shipping fees for size issues.</span></div>
      `,
      onMount: (backdrop) => {
        if (!onSelectSize) return;
        backdrop.querySelectorAll("[data-pick-size]").forEach((tr) => tr.addEventListener("click", () => { onSelectSize(tr.dataset.pickSize); closeTopModal(); }));
      }
    });
  }

  // ---------- Product Detail ----------
  function openProductDetail(product) {
    const availableSizes = Array.isArray(product.sizes) && product.sizes.length ? product.sizes : ALL_SIZES;
    let selectedSize = availableSizes[0];
    const pct = discountPct(product.price, product.mrp);
    const hasVideo = Boolean(formatImageUrl(product.videoUrl));

    openModal({
      title: `${product.code} • ${product.category}`,
      bodyHtml: `
        <div class="detail-hero">
          <img src="${escapeHtml(formatImageUrl(product.image) || PLACEHOLDER_IMG)}" alt="${escapeHtml(product.title)}" ${IMG_ERR} />
          ${pct > 0 ? `<span class="discount-chip" style="font-size:11px;padding:5px 9px;">${pct}% OFF</span>` : ""}
          ${hasVideo ? `<button type="button" class="video-chip-btn" id="detailWatchVideo" style="bottom:12px;left:12px;padding:6px 12px;font-size:11px;">&#9654; Watch Real Video</button>` : ""}
        </div>
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:4px;">
          <span style="font-size:11px;font-weight:700;color:var(--gold-deep);text-transform:uppercase;">${escapeHtml(product.fabric || "Premium Fabric")}</span>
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
        <div class="size-row" id="detailSizeRow">${availableSizes.map((sz) => `<button type="button" class="size-chip ${sz === selectedSize ? "active" : ""}" data-size="${escapeHtml(sz)}">${escapeHtml(sz)}</button>`).join("")}</div>
        <div class="form-hint" id="selectedSizeHint"></div>
      `,
      footerHtml: `<div class="detail-footer-row"><button type="button" class="btn-outline" id="btnAddToBag" ${product.inStock ? "" : "disabled"}>Add to Bag</button><button type="button" class="btn-primary" id="btnProceedCheckout" ${product.inStock ? "" : "disabled"}>${product.inStock ? `Order Now • ${formatINR(product.price)}` : "Out of Stock"}</button></div>`,
      onMount: (backdrop) => {
        const update = () => {
          backdrop.querySelectorAll("#detailSizeRow .size-chip").forEach((b) => b.classList.toggle("active", b.dataset.size === selectedSize));
          const info = SIZE_CHART.find((r) => r.size === selectedSize);
          const hint = backdrop.querySelector("#selectedSizeHint");
          if (hint && info) hint.textContent = `Size ${info.size}: Chest ${info.chest} • Length ${info.length}`;
        };
        update();
        backdrop.querySelectorAll("#detailSizeRow .size-chip").forEach((b) => b.addEventListener("click", () => { selectedSize = b.dataset.size; update(); }));
        backdrop.querySelector("#btnOpenSizeChartDetail").addEventListener("click", () => openSizeChartModal(selectedSize, (picked) => { if (availableSizes.includes(picked)) { selectedSize = picked; update(); } }));
        const vidBtn = backdrop.querySelector("#detailWatchVideo");
        if (vidBtn) vidBtn.addEventListener("click", () => openVideoModal(product));
        const bagBtn = backdrop.querySelector("#btnAddToBag");
        if (bagBtn && product.inStock) bagBtn.addEventListener("click", () => { addToCart(product, selectedSize); });
        const ordBtn = backdrop.querySelector("#btnProceedCheckout");
        if (ordBtn && product.inStock) ordBtn.addEventListener("click", () => openCheckoutModal(product, selectedSize));
      }
    });
  }

  // ---------- Flexible 3-Mode Payment Checkout (NO Heavy Screenshot Storage!) ----------
  function openCheckoutModal(product, size) {
    const qrSrc = formatImageUrl(state.settings.qrUrl) || "./assets/upi-qr.svg";
    const u = state.userProfile || {};
    const upiIntent = getUpiIntentUrl(product.price);
    const todayStr = new Date().toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
    const showRazorpay = Boolean(state.settings.razorpayEnabled);

    openModal({
      title: "Confirm Order & Pay",
      bodyHtml: `
        <div style="display:flex;gap:12px;align-items:center;background:var(--surface);border:1px solid var(--border);border-radius:14px;padding:10px;margin-bottom:12px;">
          <img src="${escapeHtml(formatImageUrl(product.image) || "./assets/product-kurti.jpg")}" alt="${escapeHtml(product.title)}" style="width:52px;height:68px;border-radius:8px;object-fit:cover;object-position:top;" ${IMG_ERR} />
          <div style="flex:1;min-width:0;">
            <div style="font-size:13px;font-weight:800;">${escapeHtml(product.title)}</div>
            <div style="font-size:11.5px;color:var(--ink-secondary);margin-top:2px;">${escapeHtml(product.code)} &middot; Size <strong>${escapeHtml(size)}</strong> &middot; ${escapeHtml(todayStr)}</div>
            <div style="font-size:15.5px;font-weight:800;color:var(--maroon);margin-top:3px;">Total Payable: ${formatINR(product.price)}</div>
          </div>
        </div>

        <!-- Mode A: Direct UPI Intent + QR -->
        <div class="upi-card">
          <div style="font-size:11px;font-weight:800;letter-spacing:0.12em;text-transform:uppercase;color:var(--maroon);">Step 1 &bull; Direct UPI Payment (${formatINR(product.price)})</div>
          <div class="upi-qr-wrap"><img src="${escapeHtml(qrSrc)}" alt="Admin UPI QR Code" onerror="this.onerror=null;this.src='./assets/upi-qr.svg';" /></div>
          <div style="font-size:11.5px;color:var(--ink-secondary);">UPI ID:</div>
          <div class="upi-id-row">
            <span class="upi-id-text">${escapeHtml(state.settings.upiId)}</span>
            <button type="button" class="copy-btn" id="btnCopyUpi">Copy</button>
          </div>
          <a href="${escapeHtml(upiIntent)}" class="btn-upi" id="btnPayNowUpi">Pay Now via UPI App &rsaquo;</a>
          ${
            showRazorpay
              ? `<button type="button" class="btn-razorpay" id="btnPayRazorpay">Pay Online via Razorpay</button>`
              : ""
          }
        </div>

        <form id="checkoutForm" novalidate>
          <div id="checkoutError" class="form-error hidden"></div>
          <div style="font-size:12px;font-weight:800;letter-spacing:0.06em;text-transform:uppercase;color:var(--maroon);margin:14px 0 8px;">Step 2 &bull; Delivery Details &amp; Payer Name</div>

          <div class="form-group">
            <label class="form-label">Real Full Name <span class="req">*</span></label>
            <input class="form-input" name="customerName" required value="${escapeHtml(u.fullName || "")}" placeholder="Enter receiver's real full name" />
          </div>
          <div class="form-group">
            <label class="form-label">Mobile Number <span class="req">*</span></label>
            <input class="form-input" name="mobile" type="tel" inputmode="numeric" maxlength="10" required value="${escapeHtml(u.mobile || "")}" placeholder="10-digit mobile number" />
          </div>
          <div class="form-group">
            <label class="form-label">Full Delivery Address (Pincode &amp; Landmark) <span class="req">*</span></label>
            <textarea class="form-textarea" name="address" required placeholder="House No., Street, Area, Landmark, City, State - Pincode">${escapeHtml(u.address || "")}</textarea>
          </div>
          <div class="form-group">
            <label class="form-label">Payer / Bank Name <span class="req">*</span></label>
            <input class="form-input" name="payerBank" required placeholder="e.g. Rahul Kumar / SBI or PhonePe - Paytm" />
            <div class="form-hint">Helps us match your payment quickly without heavy screenshot uploads.</div>
          </div>

          <label class="policy-box">
            <input type="checkbox" id="policyCheckbox" />
            <span>${escapeHtml(POLICY_TEXT)}</span>
          </label>
        </form>
      `,
      footerHtml: `<button type="button" class="btn-primary" id="btnSubmitOrder" disabled>Confirm Order &bull; ${formatINR(product.price)}</button>`,
      onMount: (backdrop) => {
        const form = backdrop.querySelector("#checkoutForm");
        const errBox = backdrop.querySelector("#checkoutError");
        const submitBtn = backdrop.querySelector("#btnSubmitOrder");
        const policyCb = backdrop.querySelector("#policyCheckbox");

        backdrop.querySelector("#btnCopyUpi").addEventListener("click", () => copyText(state.settings.upiId, "Copied ✓"));
        policyCb.addEventListener("change", () => { submitBtn.disabled = !policyCb.checked; });

        const rzpBtn = backdrop.querySelector("#btnPayRazorpay");
        if (rzpBtn) {
          rzpBtn.addEventListener("click", () => {
            const key = String(state.settings.razorpayKeyId || "").trim();
            if (!key) return showToast("Razorpay Key ID not configured in Admin Settings yet.");
            showToast("Opening Razorpay gateway setup (" + key.slice(0, 10) + "...)");
          });
        }

        const showErr = (msg) => {
          errBox.textContent = msg;
          errBox.classList.remove("hidden");
          errBox.scrollIntoView({ behavior: "smooth", block: "center" });
        };

        submitBtn.addEventListener("click", () => {
          errBox.classList.add("hidden");
          if (!policyCb.checked) return showErr("Please accept the mandatory order & size policy checkbox.");
          const fd = new FormData(form);
          const customerName = String(fd.get("customerName") || "").trim();
          const mobile = String(fd.get("mobile") || "").replace(/\D/g, "");
          const address = String(fd.get("address") || "").trim();
          const payerBank = String(fd.get("payerBank") || "").trim();

          if (customerName.length < 2) return showErr("Please enter your real full name.");
          if (mobile.length !== 10) return showErr("Please enter a valid 10-digit mobile number.");
          if (address.length < 10) return showErr("Please enter full delivery address with pincode & landmark.");
          if (payerBank.length < 3) return showErr("Please enter Payer / Bank Name (e.g. Rahul Kumar / SBI).");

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
            payerBank,
            paymentMode: "UPI Intent / Bank Match",
            policyAccepted: true,
            status: "Awaiting Bank Match",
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
          openOrderReceiptModal(order);
        });
      }
    });
  }

  // ---------- Calm Reassuring Green Digital Receipt Modal ----------
  function openOrderReceiptModal(order) {
    const waUrl = state.settings.whatsappEnabled ? buildWhatsappUrl(order) : "";
    openModal({
      title: "Digital Order Receipt",
      center: true,
      bodyHtml: `
        <div class="receipt-card">
          <div class="receipt-check">&#10003;</div>
          <h3 class="receipt-headline">Order Placed &amp; Payment Entry Received &#10003;</h3>
          <div class="receipt-order-id">${escapeHtml(order.orderId)}</div>
          <div class="receipt-rows">
            <div><span class="k">Date</span><span class="v">${escapeHtml(formatDate(order.createdAt))}</span></div>
            <div><span class="k">Customer</span><span class="v">${escapeHtml(order.customerName)}</span></div>
            <div><span class="k">Item</span><span class="v">${escapeHtml(order.productCode)} &middot; Size ${escapeHtml(order.size)}</span></div>
            <div><span class="k">Amount</span><span class="v">${formatINR(order.price)}</span></div>
            <div><span class="k">Payer / Bank</span><span class="v">${escapeHtml(order.payerBank)}</span></div>
            <div><span class="k">Address</span><span class="v">${escapeHtml(order.address)}</span></div>
          </div>
          <div class="receipt-note">
            Final confirmation usually updates within 15–30 minutes after bank verification.
          </div>
          ${waUrl ? `<a href="${escapeHtml(waUrl)}" target="_blank" rel="noopener noreferrer" class="btn-whatsapp">Send Payment Screenshot / Need Help on WhatsApp</a>` : ""}
        </div>
      `,
      footerHtml: `<button type="button" class="btn-primary" id="btnGoOrders">View My Orders</button>`,
      onMount: (b) => b.querySelector("#btnGoOrders").addEventListener("click", () => { closeAllModals(); switchTab("orders"); })
    });
  }

  // ---------- Orders Tab ----------
  function orderStepperHtml(status) {
    if (status === "Rejected") {
      return `<div class="form-error" style="margin:8px 0 0;">Order could not be matched / was rejected by store admin.</div>`;
    }
    const normalized = status === "Pending Verification" ? "Awaiting Bank Match" : status;
    const idx = ORDER_FLOW.indexOf(normalized);
    const activeIdx = idx >= 0 ? idx : 0;
    const labels = ["Received", "Confirmed", "Packed", "Dispatched", "Delivered"];
    return `<div class="stepper">${labels.map((lbl, i) => `<div class="step ${i < activeIdx ? "done" : i === activeIdx ? "current" : ""}"><div class="step-dot">${i <= activeIdx ? "✓" : ""}</div><div class="step-label">${lbl}</div></div>`).join("")}</div>`;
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
                <div style="font-size:12px;color:var(--maroon);font-weight:700;">${escapeHtml(u.mobile || "Add mobile")}</div>
              </div>
            </div>
            <button type="button" class="btn-outline btn-sm" id="btnEditProfileFromOrders">Edit</button>
          </div>
          <div class="profile-detail-line"><strong>Delivery Address:</strong> ${escapeHtml(u.address || "Tap Edit to save your address.")}</div>
        </div>
      `;
    } else {
      profileBanner.innerHTML = `
        <div class="profile-summary-card" style="background:var(--surface-warm);text-align:center;">
          <div style="font-size:14px;font-weight:800;color:var(--maroon);">Save Your Real Name &amp; Delivery Address</div>
          <div class="profile-detail-line" style="margin:4px 0 10px;">Sign in or create your profile for faster checkout and personalized tracking.</div>
          <button type="button" class="btn-primary btn-sm" id="btnEditProfileFromOrders" style="width:auto;padding:0 20px;">Sign In / Create Account</button>
        </div>
      `;
    }
    document.getElementById("btnEditProfileFromOrders").addEventListener("click", openAccountModal);

    if (countLabel) countLabel.textContent = `${state.orders.length} order${state.orders.length === 1 ? "" : "s"}`;

    if (!state.orders.length) {
      list.innerHTML = `<div class="empty-state"><h3 class="empty-title">No orders placed yet</h3><p class="empty-sub">Shop Kurtis, Plazo Sets, T-Shirts, Trousers &amp; more.</p><button type="button" class="btn-primary" style="width:auto;padding:0 24px;" id="btnExploreOrders">Start Shopping</button></div>`;
      document.getElementById("btnExploreOrders").addEventListener("click", () => switchTab("home"));
      return;
    }

    list.innerHTML = state.orders.map((o) => {
      const waUrl = state.settings.whatsappEnabled ? buildWhatsappUrl(o) : "";
      const displayStatus = o.status === "Pending Verification" ? "Awaiting Bank Match" : o.status;
      return `
        <article class="order-card">
          <div class="order-head">
            <div>
              <div class="order-id">${escapeHtml(o.orderId)}</div>
              <div class="order-date">${escapeHtml(formatDate(o.createdAt))}</div>
            </div>
            <span class="status-badge ${statusClass(displayStatus)}">${escapeHtml(displayStatus)}</span>
          </div>
          <div class="order-product-row">
            <img class="order-thumb" src="${escapeHtml(formatImageUrl(o.productImage) || PLACEHOLDER_IMG)}" alt="${escapeHtml(o.productTitle)}" ${IMG_ERR} />
            <div class="order-meta">
              <div class="order-prod-title">${escapeHtml(o.productTitle)}</div>
              <div class="order-prod-sub">${escapeHtml(o.productCode)} &middot; Size <strong>${escapeHtml(o.size)}</strong> &middot; <strong>${formatINR(o.price)}</strong></div>
              <div class="order-prod-sub" style="font-size:11px;">${escapeHtml(o.customerName)} &middot; ${escapeHtml(o.mobile)}</div>
              <span class="order-utr">Payer/Bank: ${escapeHtml(o.payerBank || o.utr || "Verified")}</span>
            </div>
          </div>
          ${orderStepperHtml(displayStatus)}
          ${o.rejectionNote ? `<div class="form-hint" style="color:var(--danger);font-weight:600;margin-top:4px;">Reason: ${escapeHtml(o.rejectionNote)}</div>` : ""}
          ${
            o.courier || o.trackingId
              ? `<div class="tracking-box">
                   <div>
                     <div style="font-weight:800;color:var(--maroon);">${escapeHtml(o.courier || "Courier Assigned")}</div>
                     <div style="color:var(--ink-secondary);margin-top:2px;">Tracking ID: <strong>${escapeHtml(o.trackingId || "Updating soon")}</strong></div>
                   </div>
                   ${
                     formatImageUrl(o.trackingUrl)
                       ? `<a class="tracking-link" href="${escapeHtml(formatImageUrl(o.trackingUrl))}" target="_blank" rel="noopener noreferrer">Track &rsaquo;</a>`
                       : o.trackingId
                       ? `<button type="button" class="copy-btn" data-copy-track="${escapeHtml(o.trackingId)}">Copy ID</button>`
                       : ""
                   }
                 </div>`
              : ""
          }
          ${waUrl ? `<a href="${escapeHtml(waUrl)}" target="_blank" rel="noopener noreferrer" class="btn-whatsapp">Send Payment Screenshot / Need Help on WhatsApp</a>` : ""}
        </article>
      `;
    }).join("");

    list.querySelectorAll("[data-copy-track]").forEach((btn) => btn.addEventListener("click", () => copyText(btn.dataset.copyTrack, "Tracking ID copied")));
  }

  // ---------- Full Admin Dashboard ----------
  function renderAdmin() {
    const root = document.getElementById("adminPanelRoot");
    if (!root || !isAdminAuthorized()) return;

    const awaitingCount = state.orders.filter((o) => o.status === "Awaiting Bank Match" || o.status === "Pending Verification").length;
    const revenue = state.orders.filter((o) => o.status !== "Rejected" && o.status !== "Awaiting Bank Match" && o.status !== "Pending Verification").reduce((s, o) => s + (Number(o.price) || 0), 0);
    const outOfStockCount = state.products.filter((p) => !p.inStock).length;

    root.innerHTML = `
      <div class="admin-hero">
        <div style="display:flex;align-items:center;gap:10px;min-width:0;">
          <img src="${escapeHtml(formatImageUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="Logo" style="width:42px;height:42px;object-fit:contain;border-radius:10px;background:#fff;padding:2px;" onerror="this.onerror=null;this.src='./assets/rr-nova-logo.svg';" />
          <div style="min-width:0;"><h2>${escapeHtml(state.settings.appName)} Admin</h2><p>${escapeHtml((state.userProfile && state.userProfile.email) || "Demo Admin Mode")}</p></div>
        </div>
        <button type="button" class="btn-gold btn-sm" id="btnExitAdmin">Lock</button>
      </div>

      <div class="kpi-grid-5">
        <div class="kpi-card"><div class="kpi-value">${state.orders.length}</div><div class="kpi-label">Total Orders</div></div>
        <div class="kpi-card"><div class="kpi-value">${awaitingCount}</div><div class="kpi-label">Awaiting Bank Match</div></div>
        <div class="kpi-card"><div class="kpi-value">${formatINR(revenue)}</div><div class="kpi-label">Total Revenue (INR)</div></div>
        <div class="kpi-card"><div class="kpi-value">${state.products.length}</div><div class="kpi-label">Total Products</div></div>
        <div class="kpi-card"><div class="kpi-value">${outOfStockCount}</div><div class="kpi-label">Out of Stock Products</div></div>
      </div>

      <div class="seg-tabs-4">
        <button type="button" class="seg-tab ${state.adminSubTab === "orders" ? "active" : ""}" data-atab="orders">Orders</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "products" ? "active" : ""}" data-atab="products">Products</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "categories" ? "active" : ""}" data-atab="categories">Categories</button>
        <button type="button" class="seg-tab ${state.adminSubTab === "settings" ? "active" : ""}" data-atab="settings">Settings</button>
      </div>
      <div id="adminSubContent"></div>
    `;

    root.querySelector("#btnExitAdmin").addEventListener("click", () => { state.demoAdmin = false; writeStorage(STORAGE_KEYS.demoAdmin, false); syncAdminVisibility(); switchTab("home"); showToast("Admin dashboard locked."); });
    root.querySelectorAll("[data-atab]").forEach((btn) => btn.addEventListener("click", () => { state.adminSubTab = btn.dataset.atab; renderAdmin(); }));

    const sub = root.querySelector("#adminSubContent");
    if (state.adminSubTab === "orders") renderAdminOrders(sub);
    if (state.adminSubTab === "products") renderAdminProducts(sub);
    if (state.adminSubTab === "categories") renderAdminCategories(sub);
    if (state.adminSubTab === "settings") renderAdminSettings(sub);
  }

  function renderAdminOrders(container) {
    let html = !state.orders.length
      ? `<div class="empty-state"><h3 class="empty-title">No incoming orders yet</h3><p class="empty-sub">Orders placed with Payer/Bank Name appear here.</p></div>`
      : state.orders.map((o) => {
          const displayStatus = o.status === "Pending Verification" ? "Awaiting Bank Match" : o.status;
          return `
            <div class="admin-item-card">
              <div class="order-head" style="padding-bottom:8px;">
                <div><div class="order-id">${escapeHtml(o.orderId)} &bull; ${formatINR(o.price)}</div><div class="order-date">${escapeHtml(o.productCode)} &middot; Size ${escapeHtml(o.size)} &middot; ${escapeHtml(formatDate(o.createdAt))}</div></div>
                <span class="status-badge ${statusClass(displayStatus)}">${escapeHtml(displayStatus)}</span>
              </div>
              <div style="font-size:12.5px;margin-top:8px;line-height:1.45;">
                <strong>${escapeHtml(o.customerName)}</strong> (${escapeHtml(o.mobile)})<br />
                <span style="color:var(--ink-secondary);">${escapeHtml(o.address)}</span>
              </div>
              <div style="margin-top:6px;"><span class="order-utr" style="margin:0;">Payer / Bank: ${escapeHtml(o.payerBank || o.utr || "N/A")}</span></div>
              <div class="quick-status-row">
                <button type="button" class="btn-success btn-sm" data-quick-status="Confirmed" data-oid="${escapeHtml(o.orderId)}">Approve / Verify Paid &#10003;</button>
                <button type="button" class="btn-danger btn-sm" data-reject-oid="${escapeHtml(o.orderId)}">Reject</button>
                <button type="button" class="btn-gold-sm" data-quick-status="Packed" data-oid="${escapeHtml(o.orderId)}">Mark Packed</button>
                <button type="button" class="btn-info-sm" data-quick-status="Dispatched" data-oid="${escapeHtml(o.orderId)}">Mark Dispatched</button>
                <button type="button" class="btn-outline btn-sm" data-quick-status="Delivered" data-oid="${escapeHtml(o.orderId)}">Mark Delivered</button>
              </div>
              <div style="margin-top:12px;padding-top:10px;border-top:1px solid var(--border);">
                <div class="form-row">
                  <div class="form-group" style="margin-bottom:8px;"><label class="form-label">Delivery Partner</label><select class="form-select" data-ord-courier="${escapeHtml(o.orderId)}" style="min-height:38px;font-size:12.5px;"><option value="">Select</option>${COURIERS.map((c) => `<option value="${c}" ${o.courier === c ? "selected" : ""}>${c}</option>`).join("")}</select></div>
                  <div class="form-group" style="margin-bottom:8px;"><label class="form-label">Tracking ID</label><input class="form-input" data-ord-trackid="${escapeHtml(o.orderId)}" value="${escapeHtml(o.trackingId || "")}" style="min-height:38px;font-size:12.5px;" /></div>
                </div>
                <div class="form-group" style="margin-bottom:8px;"><label class="form-label">Tracking Link (optional)</label><input class="form-input" data-ord-trackurl="${escapeHtml(o.orderId)}" value="${escapeHtml(o.trackingUrl || "")}" style="min-height:38px;font-size:12.5px;" /></div>
                <button type="button" class="btn-outline btn-sm" data-save-tracking="${escapeHtml(o.orderId)}" style="width:100%;">Save Tracking Details</button>
              </div>
            </div>
          `;
        }).join("");

    if (state.enquiries.length) {
      html += `<h3 style="font-size:15px;font-weight:800;margin:16px 0 8px;">Wholesale Enquiries (${state.enquiries.length})</h3>` +
        state.enquiries.map((q) => `<div class="admin-item-card"><strong>${escapeHtml(q.name)} (${q.qty} pcs)</strong> &middot; ${escapeHtml(q.id)}<div style="font-size:12px;color:var(--ink-secondary);margin-top:3px;">${escapeHtml(q.phone)} &middot; ${escapeHtml(q.category)}<br />${escapeHtml(q.notes || "")}</div></div>`).join("");
    }
    container.innerHTML = html;

    container.querySelectorAll("[data-quick-status]").forEach((btn) => btn.addEventListener("click", () => {
      const ord = state.orders.find((x) => x.orderId === btn.dataset.oid);
      if (!ord) return;
      ord.status = btn.dataset.quickStatus; ord.rejectionNote = "";
      saveOrders(); if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
      syncAdminVisibility(); renderAdmin(); showToast(`${ord.orderId} marked ${ord.status}!`);
    }));
    container.querySelectorAll("[data-reject-oid]").forEach((btn) => btn.addEventListener("click", () => {
      const ord = state.orders.find((x) => x.orderId === btn.dataset.rejectOid);
      if (!ord) return;
      openModal({
        title: `Reject ${ord.orderId}`,
        center: true,
        bodyHtml: `<div class="form-group"><label class="form-label">Rejection Reason</label><textarea class="form-textarea" id="rejectReasonInput" placeholder="e.g. Bank payment entry not found">Bank payment entry not found</textarea></div>`,
        footerHtml: `<button type="button" class="btn-danger" id="btnConfirmReject" style="width:100%;">Confirm Reject</button>`,
        onMount: (b) => b.querySelector("#btnConfirmReject").addEventListener("click", () => {
          ord.status = "Rejected";
          ord.rejectionNote = String(b.querySelector("#rejectReasonInput").value || "").trim() || "Payment entry not matched";
          saveOrders(); if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
          closeTopModal(); syncAdminVisibility(); renderAdmin(); showToast(`${ord.orderId} Rejected.`);
        })
      });
    }));
    container.querySelectorAll("[data-save-tracking]").forEach((btn) => btn.addEventListener("click", () => {
      const id = btn.dataset.saveTracking;
      const ord = state.orders.find((x) => x.orderId === id);
      if (!ord) return;
      ord.courier = container.querySelector(`[data-ord-courier="${id}"]`).value;
      ord.trackingId = container.querySelector(`[data-ord-trackid="${id}"]`).value.trim();
      ord.trackingUrl = container.querySelector(`[data-ord-trackurl="${id}"]`).value.trim();
      saveOrders(); if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("orders", ord.orderId, ord);
      renderAdmin(); showToast(`Tracking updated for ${id}!`);
    }));
  }

  function renderAdminProducts(container) {
    container.innerHTML = `<button type="button" class="btn-primary" id="btnAddProduct" style="margin-bottom:12px;">+ Add New Product (Unlimited)</button>` +
      state.products.map((p) => `
        <div class="admin-item-card">
          <div class="admin-prod-row">
            <img src="${escapeHtml(formatImageUrl(p.image) || PLACEHOLDER_IMG)}" alt="${escapeHtml(p.title)}" ${IMG_ERR} />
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
      `).join("");

    container.querySelector("#btnAddProduct").addEventListener("click", () => openProductEditor(null));
    container.querySelectorAll("[data-toggle-stock]").forEach((btn) => btn.addEventListener("click", () => {
      const p = state.products.find((x) => x.id === btn.dataset.toggleStock); if (!p) return;
      p.inStock = !p.inStock; saveProducts(); if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("products", p.id, p);
      renderAdmin(); showToast(`${p.code} updated.`);
    }));
    container.querySelectorAll("[data-edit-prod]").forEach((btn) => btn.addEventListener("click", () => {
      const p = state.products.find((x) => x.id === btn.dataset.editProd); if (p) openProductEditor(p);
    }));
    container.querySelectorAll("[data-del-prod]").forEach((btn) => btn.addEventListener("click", () => {
      const p = state.products.find((x) => x.id === btn.dataset.delProd);
      if (!p || !window.confirm(`Delete ${p.code}?`)) return;
      state.products = state.products.filter((x) => x.id !== p.id); saveProducts();
      if (window.RRNovaCloud) window.RRNovaCloud.syncDeleteDoc("products", p.id);
      renderAdmin(); showToast(`${p.code} deleted.`);
    }));
  }

  function renderAdminCategories(container) {
    container.innerHTML = `
      <form id="addCatForm" class="admin-item-card">
        <h3 style="margin:0 0 10px;font-size:14.5px;font-weight:800;color:var(--maroon);">Add Unlimited Categories</h3>
        <div style="display:flex;gap:8px;"><input class="form-input" name="catName" required placeholder="e.g. Sarees, Kids Wear, Footwear" /><button type="submit" class="btn-primary" style="width:auto;padding:0 18px;">Add</button></div>
      </form>
      <div style="font-size:12px;font-weight:700;color:var(--ink-muted);margin:10px 0 8px;">Active Categories (${state.categories.length}) + Wholesale / Bulk</div>
      ${state.categories.map((cat) => `<div class="cat-manage-row"><div><strong>${escapeHtml(cat)}</strong><div style="font-size:11px;color:var(--ink-muted);">${state.products.filter((p) => p.category === cat).length} products</div></div><button type="button" class="btn-danger btn-sm" data-del-cat="${escapeHtml(cat)}">Remove</button></div>`).join("")}
    `;
    container.querySelector("#addCatForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const val = String(new FormData(e.target).get("catName") || "").trim();
      if (!val || state.categories.some((c) => c.toLowerCase() === val.toLowerCase())) return showToast("Category already exists.");
      state.categories.push(val); saveCategories();
      if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("settings", "categories", { list: state.categories });
      renderAdmin(); showToast(`Added "${val}"!`);
    });
    container.querySelectorAll("[data-del-cat]").forEach((btn) => btn.addEventListener("click", () => {
      const cat = btn.dataset.delCat;
      if (!window.confirm(`Remove "${cat}"?`)) return;
      state.categories = state.categories.filter((c) => c !== cat); saveCategories(); renderAdmin();
    }));
  }

  function openProductEditor(existing) {
    const isEdit = Boolean(existing);
    const p = existing || {
      id: "p-" + Date.now(), code: "RRN-" + (101 + state.products.length), title: "", category: state.categories[0] || "Kurti",
      price: 799, mrp: 1499, sizes: ["S", "M", "L", "XL", "XXL"], inStock: true, fabric: "Cotton-Silk Blend",
      description: "", image: "./assets/product-kurti.jpg", videoUrl: ""
    };
    openModal({
      title: isEdit ? `Edit ${p.code}` : "Add New Product",
      bodyHtml: `
        <form id="prodEditorForm">
          <div class="form-row">
            <div class="form-group"><label class="form-label">Product Code *</label><input class="form-input" name="code" required value="${escapeHtml(p.code)}" /></div>
            <div class="form-group"><label class="form-label">Category *</label><select class="form-select" name="category">${state.categories.map((c) => `<option value="${escapeHtml(c)}" ${p.category === c ? "selected" : ""}>${escapeHtml(c)}</option>`).join("")}</select></div>
          </div>
          <div class="form-group"><label class="form-label">Title *</label><input class="form-input" name="title" required value="${escapeHtml(p.title)}" /></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">Price (₹) *</label><input class="form-input" name="price" type="number" min="1" required value="${escapeHtml(p.price)}" /></div>
            <div class="form-group"><label class="form-label">MRP (₹)</label><input class="form-input" name="mrp" type="number" min="0" value="${escapeHtml(p.mrp)}" /></div>
          </div>
          <div class="form-group"><label class="form-label">Sizes</label><div style="display:flex;gap:10px;flex-wrap:wrap;">${ALL_SIZES.map((sz) => `<label style="display:inline-flex;align-items:center;gap:5px;font-weight:700;font-size:12.5px;"><input type="checkbox" name="sizes" value="${sz}" ${(p.sizes || ALL_SIZES).includes(sz) ? "checked" : ""} style="width:17px;height:17px;accent-color:var(--maroon);" />${sz}</label>`).join("")}</div></div>
          <div class="form-group"><label class="form-label">Fabric</label><input class="form-input" name="fabric" value="${escapeHtml(p.fabric || "")}" /></div>
          <div class="form-group">
            <label class="form-label">Image URL (auto-converts Google Drive share links!)</label>
            <input class="form-input" name="image" id="prodImageUrl" value="${escapeHtml(p.image)}" placeholder="https://drive.google.com/file/d/... or ./assets/..." />
            <label class="btn-outline btn-sm" style="margin-top:6px;cursor:pointer;"><input type="file" id="prodImageFile" accept="image/*" style="display:none;" />Upload Photo</label>
          </div>
          <div class="form-group"><label class="form-label">Watch Real Video Link (Optional)</label><input class="form-input" name="videoUrl" value="${escapeHtml(p.videoUrl || "")}" /></div>
          <div class="form-group"><label class="form-label">Description</label><textarea class="form-textarea" name="description">${escapeHtml(p.description || "")}</textarea></div>
          <div class="switch-row"><div><div class="switch-label">In Stock</div></div><label class="toggle"><input type="checkbox" name="inStock" ${p.inStock ? "checked" : ""} /><span class="toggle-slider"></span></label></div>
        </form>
      `,
      footerHtml: `<button type="button" class="btn-primary" id="btnSaveProduct">${isEdit ? "Save Changes" : "Add to Store"}</button>`,
      onMount: (backdrop) => {
        const imgIn = backdrop.querySelector("#prodImageUrl");
        backdrop.querySelector("#prodImageFile").addEventListener("change", async (e) => {
          const f = e.target.files && e.target.files[0]; if (!f) return;
          try { imgIn.value = await readLogoOrImageFile(f, 750, 0.78); showToast("Photo ready!"); } catch (err) { showToast(err.message); }
        });
        backdrop.querySelector("#btnSaveProduct").addEventListener("click", () => {
          const form = backdrop.querySelector("#prodEditorForm"); if (!form.reportValidity()) return;
          const fd = new FormData(form);
          const sizes = fd.getAll("sizes");
          const updated = {
            id: p.id, code: String(fd.get("code") || "").trim(), category: String(fd.get("category") || "Kurti"),
            title: String(fd.get("title") || "").trim(), price: Number(fd.get("price")) || 0, mrp: Number(fd.get("mrp")) || 0,
            sizes: sizes.length ? sizes : [...ALL_SIZES], fabric: String(fd.get("fabric") || "").trim(),
            image: formatImageUrl(String(fd.get("image") || "").trim()) || "./assets/product-kurti.jpg",
            videoUrl: String(fd.get("videoUrl") || "").trim(), description: String(fd.get("description") || "").trim(),
            inStock: Boolean(form.querySelector('[name="inStock"]').checked)
          };
          if (isEdit) { const idx = state.products.findIndex((x) => x.id === p.id); if (idx >= 0) state.products[idx] = updated; }
          else state.products.unshift(updated);
          saveProducts(); if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("products", updated.id, updated);
          closeTopModal(); renderAdmin(); showToast(`${updated.code} saved!`);
        });
      }
    });
  }

  function renderAdminSettings(container) {
    const s = state.settings;
    const primary = (s.banners && s.banners[0]) || DEFAULT_SETTINGS.banners[0];
    let activeWaSlot = Number(s.waActiveSlot) || 1;

    container.innerHTML = `
      <form id="adminSettingsForm" class="admin-item-card">
        <h3 style="margin:0 0 12px;font-size:15px;font-weight:800;color:var(--maroon);">Dynamic Logo &amp; Branding</h3>
        <div class="logo-preview-box">
          <img id="settingsLogoPreview" src="${escapeHtml(formatImageUrl(s.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="Logo" class="logo-preview-img" onerror="this.onerror=null;this.src='./assets/rr-nova-logo.svg';" />
          <div style="flex:1;min-width:0;">
            <div style="font-size:13px;font-weight:800;">Live Logo Preview</div>
            <div style="font-size:11px;color:var(--ink-muted);margin:2px 0 8px;">Updates Splash, Header, Login &amp; Footer.</div>
            <label class="btn-outline btn-sm" style="cursor:pointer;"><input type="file" id="logoFileInput" accept="image/png,image/jpeg,image/svg+xml" style="display:none;" />Upload PNG / JPG / SVG</label>
          </div>
        </div>
        <div class="form-group"><label class="form-label">Logo URL (Google Drive links auto-convert!)</label><input class="form-input" name="logoUrl" id="logoUrlInput" value="${escapeHtml(s.logoUrl)}" /></div>
        <div class="form-row">
          <div class="form-group"><label class="form-label">App Name</label><input class="form-input" name="appName" required value="${escapeHtml(s.appName)}" /></div>
          <div class="form-group"><label class="form-label">Tagline</label><input class="form-input" name="tagline" value="${escapeHtml(s.tagline)}" /></div>
        </div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">Mode A &bull; Direct UPI Settings</h3>
        <div class="form-group"><label class="form-label">Admin UPI ID</label><input class="form-input" name="upiId" value="${escapeHtml(s.upiId)}" required /></div>
        <div class="form-group"><label class="form-label">QR Code URL (GDrive auto-convert!)</label><input class="form-input" name="qrUrl" id="qrUrlInput" value="${escapeHtml(s.qrUrl)}" /></div>
        <div class="form-group"><label class="form-label">Designated Admin Email</label><input class="form-input" name="adminEmail" type="email" value="${escapeHtml(s.adminEmail)}" /></div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">Mode B &bull; Optional WhatsApp &amp; 3-Number Rotation</h3>
        <div class="switch-row">
          <div><div class="switch-label">Enable WhatsApp Button</div><div class="switch-sub">Shows screenshot/help button on Receipt &amp; Orders</div></div>
          <label class="toggle"><input type="checkbox" name="whatsappEnabled" ${s.whatsappEnabled ? "checked" : ""} /><span class="toggle-slider"></span></label>
        </div>
        <div class="form-group"><label class="form-label">Number 1 (Primary)</label><input class="form-input" name="waNum1" type="tel" value="${escapeHtml(s.waNum1 || "")}" placeholder="e.g. 919876543210" /></div>
        <div class="form-row">
          <div class="form-group"><label class="form-label">Number 2 (Backup)</label><input class="form-input" name="waNum2" type="tel" value="${escapeHtml(s.waNum2 || "")}" placeholder="Backup 2" /></div>
          <div class="form-group"><label class="form-label">Number 3 (Backup)</label><input class="form-input" name="waNum3" type="tel" value="${escapeHtml(s.waNum3 || "")}" placeholder="Backup 3" /></div>
        </div>
        <div class="form-group">
          <label class="form-label">Active WhatsApp Slot (1-click rotation)</label>
          <div class="wa-radio-row" id="waSlotRow">
            ${[1, 2, 3].map((slot) => `<button type="button" class="wa-radio-btn ${activeWaSlot === slot ? "active" : ""}" data-wa-slot="${slot}">Use #${slot}</button>`).join("")}
          </div>
        </div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">Mode C &bull; Razorpay Gateway (Future-Ready)</h3>
        <div class="switch-row">
          <div><div class="switch-label">Enable Online Gateway</div><div class="switch-sub">Shows Razorpay checkout button alongside UPI</div></div>
          <label class="toggle"><input type="checkbox" name="razorpayEnabled" ${s.razorpayEnabled ? "checked" : ""} /><span class="toggle-slider"></span></label>
        </div>
        <div class="form-group"><label class="form-label">Razorpay Key ID</label><input class="form-input" name="razorpayKeyId" value="${escapeHtml(s.razorpayKeyId || "")}" placeholder="rzp_live_xxxxxxxxxxxx" /></div>

        <h3 style="margin:16px 0 10px;font-size:15px;font-weight:800;color:var(--maroon);">Primary Home Banner</h3>
        <div class="form-group"><label class="form-label">Badge</label><input class="form-input" name="bKicker" value="${escapeHtml(primary.kicker)}" /></div>
        <div class="form-group"><label class="form-label">Title</label><input class="form-input" name="bTitle" value="${escapeHtml(primary.title)}" /></div>
        <div class="form-group"><label class="form-label">Subtitle</label><input class="form-input" name="bSubtitle" value="${escapeHtml(primary.subtitle)}" /></div>
        <div class="form-group"><label class="form-label">Banner Image URL (GDrive auto-convert!)</label><input class="form-input" name="bImage" value="${escapeHtml(primary.image)}" /></div>

        <button type="submit" class="btn-primary">Save All Settings</button>
      </form>
    `;

    const logoPreview = container.querySelector("#settingsLogoPreview");
    const logoUrlInput = container.querySelector("#logoUrlInput");
    container.querySelector("#logoFileInput").addEventListener("change", async (e) => {
      const f = e.target.files && e.target.files[0]; if (!f) return;
      try {
        const d = await readLogoOrImageFile(f, 360, 0.9);
        logoUrlInput.value = d; logoPreview.src = d; showToast("Logo loaded — tap Save!");
      } catch (err) { showToast(err.message); }
    });
    logoUrlInput.addEventListener("input", () => { const v = formatImageUrl(logoUrlInput.value); if (v) logoPreview.src = v; });

    container.querySelectorAll("[data-wa-slot]").forEach((btn) => {
      btn.addEventListener("click", () => {
        activeWaSlot = Number(btn.dataset.waSlot) || 1;
        container.querySelectorAll("[data-wa-slot]").forEach((b) => b.classList.toggle("active", Number(b.dataset.waSlot) === activeWaSlot));
      });
    });

    container.querySelector("#adminSettingsForm").addEventListener("submit", (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      state.settings = {
        ...state.settings,
        appName: String(fd.get("appName") || "").trim() || "RR Nova",
        tagline: String(fd.get("tagline") || "").trim(),
        logoUrl: formatImageUrl(String(fd.get("logoUrl") || "").trim()) || "./assets/rr-nova-logo.svg",
        upiId: String(fd.get("upiId") || "").trim(),
        qrUrl: formatImageUrl(String(fd.get("qrUrl") || "").trim()) || "./assets/upi-qr.svg",
        adminEmail: String(fd.get("adminEmail") || "").trim(),
        whatsappEnabled: Boolean(e.target.querySelector('[name="whatsappEnabled"]').checked),
        waNum1: String(fd.get("waNum1") || "").trim(),
        waNum2: String(fd.get("waNum2") || "").trim(),
        waNum3: String(fd.get("waNum3") || "").trim(),
        waActiveSlot: activeWaSlot,
        razorpayEnabled: Boolean(e.target.querySelector('[name="razorpayEnabled"]').checked),
        razorpayKeyId: String(fd.get("razorpayKeyId") || "").trim(),
        banners: [
          {
            ...primary,
            kicker: String(fd.get("bKicker") || "").trim(),
            title: String(fd.get("bTitle") || "").trim(),
            subtitle: String(fd.get("bSubtitle") || "").trim(),
            image: formatImageUrl(String(fd.get("bImage") || "").trim()) || "./assets/hero-festive.jpg"
          },
          ...(state.settings.banners.slice(1) || [])
        ]
      };
      saveSettings(); applyDynamicBranding(); syncAdminVisibility();
      if (window.RRNovaCloud) window.RRNovaCloud.syncSaveDoc("settings", "store", state.settings);
      renderAdmin(); showToast("All settings saved!");
    });
  }

  // ---------- Account Modal ----------
  function openAccountModal() {
    const cloudMode = (window.RRNovaCloud && window.RRNovaCloud.mode) || "local";
    const u = state.userProfile || {};
    const savedCfg = window.RRNovaCloud ? window.RRNovaCloud.getSavedFirebaseConfig() : null;

    openModal({
      title: "Account & Settings",
      bodyHtml: `
        <div style="text-align:center;margin-bottom:14px;">
          <img src="${escapeHtml(formatImageUrl(state.settings.logoUrl) || "./assets/rr-nova-logo.svg")}" alt="${escapeHtml(state.settings.appName)}" class="login-hero-logo" onerror="this.onerror=null;this.src='./assets/rr-nova-logo.svg';" />
          <div style="font-size:18px;font-weight:800;color:var(--maroon);letter-spacing:0.12em;">${escapeHtml(state.settings.appName)}</div>
          <div style="font-size:11px;color:var(--gold-deep);font-weight:700;letter-spacing:0.12em;text-transform:uppercase;">${escapeHtml(state.settings.tagline)}</div>
        </div>
        <form id="userProfileForm" class="admin-item-card">
          <div style="font-size:13.5px;font-weight:800;color:var(--maroon);margin-bottom:10px;">${u.fullName ? "Update Profile & Address" : "Create Account / Save Profile"}</div>
          <div class="form-group"><label class="form-label">Real Full Name *</label><input class="form-input" name="fullName" required value="${escapeHtml(u.fullName || "")}" /></div>
          <div class="form-row">
            <div class="form-group"><label class="form-label">Mobile *</label><input class="form-input" name="mobile" type="tel" maxlength="10" required value="${escapeHtml(u.mobile || "")}" /></div>
            <div class="form-group"><label class="form-label">Email</label><input class="form-input" name="email" type="email" value="${escapeHtml(u.email || "")}" /></div>
          </div>
          <div class="form-group"><label class="form-label">Full Delivery Address *</label><textarea class="form-textarea" name="address" required>${escapeHtml(u.address || "")}</textarea></div>
          <button type="submit" class="btn-primary">Save Account Profile</button>
        </form>
        <div class="switch-row">
          <div><div class="switch-label">Demo Admin Mode</div><div class="switch-sub">Unlocks hidden Admin dashboard (auto-enabled for ${escapeHtml(state.settings.adminEmail)})</div></div>
          <label class="toggle"><input type="checkbox" id="toggleDemoAdmin" ${state.demoAdmin ? "checked" : ""} /><span class="toggle-slider"></span></label>
        </div>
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
          if (fullName.length < 2 || mobile.length !== 10 || address.length < 8) return showToast("Enter valid Name, 10-digit Mobile & Address.");
          state.userProfile = { ...(state.userProfile || {}), fullName, mobile, email, address, role: (state.userProfile && state.userProfile.role) || "customer" };
          saveUserProfile(); syncAdminVisibility(); if (state.activeTab === "orders") renderOrders(); closeTopModal(); showToast("Profile saved!");
        });
        backdrop.querySelector("#toggleDemoAdmin").addEventListener("change", (e) => {
          state.demoAdmin = Boolean(e.target.checked); writeStorage(STORAGE_KEYS.demoAdmin, state.demoAdmin); syncAdminVisibility(); showToast(state.demoAdmin ? "Admin dashboard unlocked!" : "Admin tab hidden.");
        });
        backdrop.querySelector("#btnSaveFbConfig").addEventListener("click", async () => {
          try {
            const parsed = JSON.parse(backdrop.querySelector("#fbConfigInput").value.trim());
            writeStorage("rrnova_firebase_config_v1", parsed);
            const res = await window.RRNovaCloud.init(onCloudAuthChanged);
            showToast(res.mode === "firebase" ? "Firebase connected!" : "Using localStorage."); closeTopModal();
          } catch (err) { showToast("Invalid JSON: " + err.message); }
        });
        backdrop.querySelector("#btnClearFbConfig").addEventListener("click", () => { localStorage.removeItem("rrnova_firebase_config_v1"); if (window.RRNovaCloud) window.RRNovaCloud.mode = "local"; closeTopModal(); showToast("Local mode active."); });
        backdrop.querySelector("#btnResetDemoData").addEventListener("click", () => {
          if (!window.confirm("Reset catalog & branding to defaults?")) return;
          state.products = [...DEFAULT_PRODUCTS]; state.categories = [...DEFAULT_CATEGORIES]; state.settings = JSON.parse(JSON.stringify(DEFAULT_SETTINGS));
          saveProducts(); saveCategories(); saveSettings(); applyDynamicBranding(); renderHome(); closeTopModal(); showToast("Default catalog restored.");
        });
      }
    });
  }

  async function onCloudAuthChanged(profile) {
    if (profile) { state.userProfile = { ...(state.userProfile || {}), ...profile }; saveUserProfile(); }
    syncAdminVisibility();
  }

  function bindEvents() {
    document.querySelectorAll("[data-nav]").forEach((btn) => btn.addEventListener("click", () => switchTab(btn.dataset.nav)));
    document.getElementById("btnBrandHome").addEventListener("click", () => switchTab("home"));
    document.getElementById("btnOpenWishlist").addEventListener("click", openWishlistModal);
    document.getElementById("btnOpenCart").addEventListener("click", openCartModal);
    document.getElementById("btnOpenSizeChartHeader").addEventListener("click", () => openSizeChartModal("M"));
    document.getElementById("btnOpenAccount").addEventListener("click", openAccountModal);
    document.getElementById("btnBulkShortcut").addEventListener("click", () => { state.selectedCategory = "Wholesale"; switchTab("categories"); });

    const sIn = document.getElementById("homeSearchInput");
    const sClr = document.getElementById("homeSearchClear");
    sIn.addEventListener("input", () => { state.searchQuery = sIn.value; renderHome(); });
    sClr.addEventListener("click", () => { state.searchQuery = ""; sIn.value = ""; renderHome(); sIn.focus(); });

    const installBtn = document.getElementById("btnInstallPwa");
    window.addEventListener("beforeinstallprompt", (e) => { e.preventDefault(); state.deferredInstallPrompt = e; if (installBtn) installBtn.hidden = false; });
    if (installBtn) installBtn.addEventListener("click", async () => { if (!state.deferredInstallPrompt) return; state.deferredInstallPrompt.prompt(); await state.deferredInstallPrompt.userChoice; state.deferredInstallPrompt = null; installBtn.hidden = true; });
    document.addEventListener("keydown", (e) => { if (e.key === "Escape" && state.modalStack.length > 0) closeTopModal(); });
  }

  function hideSplashSmoothly() {
    const splash = document.getElementById("splashScreen");
    if (!splash) return;
    setTimeout(() => {
      splash.classList.add("fade-out");
      setTimeout(() => { if (splash.parentNode) splash.parentNode.removeChild(splash); }, 500);
    }, 1200);
  }

  async function init() {
    bindEvents();
    applyDynamicBranding();
    syncAdminVisibility();
    syncHeaderBadges();
    renderHome();
    hideSplashSmoothly();
    if ("serviceWorker" in navigator && (window.location.protocol === "https:" || window.location.hostname === "localhost")) {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    }
    if (window.RRNovaCloud) await window.RRNovaCloud.init(onCloudAuthChanged);
  }

  if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init);
  else init();
})();
