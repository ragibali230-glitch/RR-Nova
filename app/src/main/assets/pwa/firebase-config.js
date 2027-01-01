/**
 * RR Nova — Firebase Auth & Firestore Ready Bridge
 * -------------------------------------------------
 * Works out-of-the-box with localStorage fallback on GitHub Pages.
 * Admin access checks:
 *   1. Firestore `users/{uid}.role === "admin"`
 *   2. OR designated admin email match (`DESIGNATED_ADMIN_EMAIL`)
 * Collections: `users`, `products`, `categories`, `orders`, `settings`, `enquiries`.
 */

window.RRNOVA_CONFIG = {
  DESIGNATED_ADMIN_EMAIL: "ragibali230@gmail.com",
  DEFAULT_FIREBASE_CONFIG: null
  // Paste your Firebase Web App config here or inside Account & Settings -> Cloud Sync:
  // DEFAULT_FIREBASE_CONFIG: {
  //   apiKey: "YOUR_API_KEY",
  //   authDomain: "your-project.firebaseapp.com",
  //   projectId: "your-project-id",
  //   storageBucket: "your-project.appspot.com",
  //   messagingSenderId: "000000000000",
  //   appId: "1:000000000000:web:xxxxxxxxxxxx"
  // }
};

class RRNovaCloudBridge {
  constructor() {
    this.mode = "local"; // "local" | "firebase"
    this.app = null;
    this.db = null;
    this.auth = null;
    this.currentUser = null;
  }

  getSavedFirebaseConfig() {
    try {
      const raw = localStorage.getItem("rrnova_firebase_config_v1");
      if (raw) return JSON.parse(raw);
    } catch (_) {}
    return window.RRNOVA_CONFIG.DEFAULT_FIREBASE_CONFIG || null;
  }

  async init(onAuthChanged) {
    const cfg = this.getSavedFirebaseConfig();
    if (!cfg || !cfg.apiKey || !cfg.projectId) {
      this.mode = "local";
      return { mode: "local" };
    }
    try {
      await this.loadScript("https://www.gstatic.com/firebasejs/10.14.1/firebase-app-compat.js");
      await this.loadScript("https://www.gstatic.com/firebasejs/10.14.1/firebase-auth-compat.js");
      await this.loadScript("https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore-compat.js");

      if (!window.firebase.apps.length) {
        this.app = window.firebase.initializeApp(cfg);
      } else {
        this.app = window.firebase.app();
      }
      this.auth = window.firebase.auth();
      this.db = window.firebase.firestore();
      this.mode = "firebase";

      this.auth.onAuthStateChanged(async (user) => {
        if (!user) {
          this.currentUser = null;
          if (typeof onAuthChanged === "function") onAuthChanged(null);
          return;
        }
        let profile = {
          uid: user.uid,
          email: user.email || "",
          fullName: user.displayName || "",
          mobile: "",
          address: "",
          role: "customer"
        };
        try {
          const doc = await this.db.collection("users").doc(user.uid).get();
          if (doc.exists) {
            profile = { ...profile, ...doc.data() };
          }
        } catch (_) {}
        this.currentUser = profile;
        if (typeof onAuthChanged === "function") onAuthChanged(profile);
      });

      return { mode: "firebase" };
    } catch (err) {
      console.warn("Firebase unavailable, using localStorage fallback:", err);
      this.mode = "local";
      return { mode: "local", error: String(err) };
    }
  }

  loadScript(src) {
    return new Promise((resolve, reject) => {
      if (document.querySelector(`script[src="${src}"]`)) return resolve();
      const s = document.createElement("script");
      s.src = src;
      s.async = true;
      s.onload = () => resolve();
      s.onerror = () => reject(new Error("Failed to load " + src));
      document.head.appendChild(s);
    });
  }

  async signInWithGoogle() {
    if (this.mode !== "firebase" || !this.auth) {
      throw new Error("Connect Firebase config in Settings first to use Google Sign-In.");
    }
    const provider = new window.firebase.auth.GoogleAuthProvider();
    const res = await this.auth.signInWithPopup(provider);
    return res.user;
  }

  async signInWithEmail(email, password) {
    if (this.mode !== "firebase" || !this.auth) {
      throw new Error("Connect Firebase config in Settings first.");
    }
    const res = await this.auth.signInWithEmailAndPassword(email, password);
    return res.user;
  }

  async createAccountWithEmail(email, password, profile) {
    if (this.mode !== "firebase" || !this.auth) {
      throw new Error("Connect Firebase config in Settings first.");
    }
    const res = await this.auth.createUserWithEmailAndPassword(email, password);
    const data = {
      uid: res.user.uid,
      email: email.trim(),
      fullName: profile.fullName || "",
      mobile: profile.mobile || "",
      address: profile.address || "",
      role: "customer",
      createdAt: new Date().toISOString()
    };
    await this.syncSaveDoc("users", res.user.uid, data);
    return data;
  }

  async signOut() {
    if (this.mode === "firebase" && this.auth) {
      await this.auth.signOut();
    }
    this.currentUser = null;
  }

  async syncSaveDoc(collectionName, docId, payload) {
    if (this.mode !== "firebase" || !this.db) return false;
    try {
      await this.db.collection(collectionName).doc(String(docId)).set(payload, { merge: true });
      return true;
    } catch (err) {
      console.warn(`Firestore write failed (${collectionName}/${docId}):`, err);
      return false;
    }
  }

  async syncDeleteDoc(collectionName, docId) {
    if (this.mode !== "firebase" || !this.db) return false;
    try {
      await this.db.collection(collectionName).doc(String(docId)).delete();
      return true;
    } catch (err) {
      console.warn(`Firestore delete failed (${collectionName}/${docId}):`, err);
      return false;
    }
  }

  async pullCollection(collectionName) {
    if (this.mode !== "firebase" || !this.db) return null;
    try {
      const snap = await this.db.collection(collectionName).get();
      return snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    } catch (err) {
      console.warn(`Firestore read failed (${collectionName}):`, err);
      return null;
    }
  }
}

window.RRNovaCloud = new RRNovaCloudBridge();
