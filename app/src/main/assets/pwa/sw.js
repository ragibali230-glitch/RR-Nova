const CACHE_NAME = "rrnova-pwa-v4";
const PRECACHE_ASSETS = [
  "./",
  "./index.html",
  "./styles.css",
  "./firebase-config.js",
  "./app.js",
  "./manifest.json",
  "./assets/rr-nova-logo.svg",
  "./assets/product-placeholder.svg",
  "./assets/icon-192.png",
  "./assets/icon-512.png",
  "./assets/hero-festive.jpg",
  "./assets/product-kurti.jpg",
  "./assets/product-kurti-detail.jpg",
  "./assets/product-plazo.jpg",
  "./assets/product-suit.jpg",
  "./assets/product-dupatta.jpg",
  "./assets/product-nighty.jpg",
  "./assets/product-festive-set.jpg",
  "./assets/product-tshirt-oversized.jpg",
  "./assets/product-tshirt-maroon.jpg",
  "./assets/product-trousers-pleated.jpg",
  "./assets/product-trousers-cargo.jpg",
  "./assets/product-wholesale-rack.jpg",
  "./assets/upi-qr.svg"
];

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(PRECACHE_ASSETS)).catch(() => {})
  );
  self.skipWaiting();
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((key) => key !== CACHE_NAME).map((key) => caches.delete(key)))
    )
  );
  self.clients.claim();
});

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  event.respondWith(
    caches.match(req).then((cached) => {
      if (cached) return cached;
      return fetch(req)
        .then((res) => {
          if (res && res.status === 200 && res.type === "basic") {
            const clone = res.clone();
            caches.open(CACHE_NAME).then((cache) => cache.put(req, clone)).catch(() => {});
          }
          return res;
        })
        .catch(() => caches.match("./index.html"));
    })
  );
});
