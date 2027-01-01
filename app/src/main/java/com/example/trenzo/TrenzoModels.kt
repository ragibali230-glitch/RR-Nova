package com.example.trenzo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream

data class UserProfile(
  val fullName: String = "",
  val mobile: String = "",
  val email: String = "",
  val address: String = "",
  val role: String = "customer"
)

data class TrenzoProduct(
  val id: String,
  val code: String,
  val title: String,
  val category: String,
  val price: Int,
  val mrp: Int,
  val sizes: List<String>,
  val inStock: Boolean,
  val fabric: String,
  val description: String,
  val image: String,
  val videoUrl: String = ""
)

data class HeroBanner(
  val id: String,
  val kicker: String,
  val title: String,
  val subtitle: String,
  val cta: String,
  val targetCategory: String,
  val image: String
)

data class StoreSettings(
  val storeName: String = "RR Nova",
  val tagline: String = "by Ragib Rehan",
  val logoUrl: String = "",
  val logoBase64: String = "",
  val upiId: String = "rrnova.ragib@upi",
  val qrUrl: String = "./assets/upi-qr.svg",
  val qrBase64: String = "",
  val adminEmail: String = "ragibali230@gmail.com",
  val whatsappEnabled: Boolean = false,
  val waNum1: String = "",
  val waNum2: String = "",
  val waNum3: String = "",
  val waActiveSlot: Int = 1,
  val razorpayEnabled: Boolean = false,
  val razorpayKeyId: String = "",
  val banners: List<HeroBanner> = TrenzoDefaults.banners
) {
  fun activeWhatsappNumber(): String {
    val raw = when (waActiveSlot) {
      2 -> waNum2.ifBlank { waNum1.ifBlank { waNum3 } }
      3 -> waNum3.ifBlank { waNum1.ifBlank { waNum2 } }
      else -> waNum1.ifBlank { waNum2.ifBlank { waNum3 } }
    }
    return raw.filter(Char::isDigit)
  }
}

data class TrenzoOrder(
  val orderId: String,
  val productId: String,
  val productCode: String,
  val productTitle: String,
  val productImage: String,
  val size: String,
  val price: Int,
  val customerName: String,
  val mobile: String,
  val address: String,
  val payerBank: String = "",
  val paymentMode: String = "UPI Intent",
  val utr: String = "",
  val screenshotBase64: String = "",
  val status: String = "Awaiting Bank Match",
  val courier: String = "",
  val trackingId: String = "",
  val trackingUrl: String = "",
  val rejectionNote: String = "",
  val createdAtMillis: Long = System.currentTimeMillis()
)

data class BulkEnquiry(
  val id: String,
  val name: String,
  val phone: String,
  val qty: Int,
  val category: String,
  val notes: String,
  val createdAtMillis: Long = System.currentTimeMillis()
)

data class CartItem(
  val productId: String,
  val size: String,
  val qty: Int = 1
)

data class SizeChartRow(
  val size: String,
  val chest: String,
  val waist: String,
  val kurtiLen: String,
  val bottomLen: String
)

object TrenzoDefaults {
  val DEFAULT_CATEGORIES = listOf(
    "Kurti",
    "Plazo Set",
    "Suit",
    "Dupatta",
    "T-Shirt",
    "Pant / Trousers",
    "Nighty"
  )
  val ALL_SIZES = listOf("S", "M", "L", "XL", "XXL", "Free Size")
  val ORDER_FLOW = listOf("Awaiting Bank Match", "Confirmed", "Packed", "Dispatched", "Delivered")
  val ALL_STATUSES = listOf("Awaiting Bank Match", "Confirmed", "Packed", "Dispatched", "Delivered", "Rejected")
  val COURIERS = listOf("Local Delivery", "Shiprocket", "Delhivery", "India Post", "BlueDart", "DTDC", "XpressBees")

  const val POLICY_TEXT =
    "I have checked the Size Chart. I agree to No Return / No Refund / No Cancellation once confirmed. Size exchange is only eligible with an Unboxing Video (customer bears return/exchange shipping fees for size issues)."

  val SIZE_CHART = listOf(
    SizeChartRow("S", "36 in", "32 in", "42 in", "37 in"),
    SizeChartRow("M", "38 in", "34 in", "44 in", "38 in"),
    SizeChartRow("L", "40 in", "36 in", "44 in", "38 in"),
    SizeChartRow("XL", "42 in", "38 in", "45 in", "39 in"),
    SizeChartRow("XXL", "44 in", "40 in", "45 in", "39 in"),
    SizeChartRow("Free Size", "36-46 in", "30-42 in", "Flex", "Flex")
  )

  val banners = listOf(
    HeroBanner(
      id = "bnr-1",
      kicker = "RR Nova Festive Edit",
      title = "Maroon & Gold Luxe Styles",
      subtitle = "Handpicked Kurtis, Suits, T-Shirts & Trousers delivered pan-India.",
      cta = "Shop Now",
      targetCategory = "All",
      image = "./assets/hero-festive.jpg"
    ),
    HeroBanner(
      id = "bnr-2",
      kicker = "New Arrivals",
      title = "Everyday Tees & Pleated Trousers",
      subtitle = "Direct boutique pricing with instant UPI intent & calm order receipts.",
      cta = "Explore T-Shirts",
      targetCategory = "T-Shirt",
      image = "./assets/product-plazo.jpg"
    )
  )

  val products = listOf(
    TrenzoProduct(
      id = "p-101",
      code = "RRN-101",
      title = "Royal Maroon Zari Straight Kurti",
      category = "Kurti",
      price = 799,
      mrp = 1499,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Cotton-Silk Blend",
      description = "Tailored deep maroon straight kurti featuring refined antique gold neckline embroidery and soft breathable lining.",
      image = "./assets/product-kurti.jpg"
    ),
    TrenzoProduct(
      id = "p-102",
      code = "RRN-102",
      title = "Classic Maroon Yoke Daily Kurti",
      category = "Kurti",
      price = 699,
      mrp = 1299,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Rayon Slub",
      description = "Refined everyday maroon kurti with crisp buttoned placket and minimal antique gold trim for office & casual wear.",
      image = "./assets/product-kurti-detail.jpg"
    ),
    TrenzoProduct(
      id = "p-103",
      code = "RRN-103",
      title = "Ivory Gold Block-Print Plazo Set",
      category = "Plazo Set",
      price = 1299,
      mrp = 2299,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Pure Mul Cotton",
      description = "2-piece ivory cream kurta paired with airy wide-leg palazzo trousers and delicate gold paisley block print.",
      image = "./assets/product-plazo.jpg"
    ),
    TrenzoProduct(
      id = "p-104",
      code = "RRN-104",
      title = "Festive Cream Zari Plazo Co-Ord",
      category = "Plazo Set",
      price = 1499,
      mrp = 2599,
      sizes = listOf("M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Cotton-Chanderi Blend",
      description = "Embroidered maroon kurta set paired with wide palazzo bottoms and shimmering cream-gold sheer dupatta.",
      image = "./assets/product-festive-set.jpg"
    ),
    TrenzoProduct(
      id = "p-105",
      code = "RRN-105",
      title = "Burgundy Festive Embroidered Suit",
      category = "Suit",
      price = 1899,
      mrp = 3299,
      sizes = listOf("M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Silk Blend + Organza Dupatta",
      description = "3-piece festive salwar suit with intricate gold yoke embroidery and a sheer scalloped organza dupatta.",
      image = "./assets/product-suit.jpg"
    ),
    TrenzoProduct(
      id = "p-106",
      code = "RRN-106",
      title = "Heritage Zari Silk Festive Suit",
      category = "Suit",
      price = 2199,
      mrp = 3799,
      sizes = listOf("M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Chanderi Silk Blend",
      description = "Statement festive maroon kurta suit with woven border detail and champagne gold sheer organza dupatta.",
      image = "./assets/product-festive-set.jpg"
    ),
    TrenzoProduct(
      id = "p-107",
      code = "RRN-107",
      title = "Sheer Organza Gold Buti Dupatta",
      category = "Dupatta",
      price = 549,
      mrp = 999,
      sizes = listOf("Free Size"),
      inStock = true,
      fabric = "Soft Organza (2.25m)",
      description = "Lightweight wine-rose organza dupatta finished with antique gold embroidered border and woven buti accents.",
      image = "./assets/product-dupatta.jpg"
    ),
    TrenzoProduct(
      id = "p-108",
      code = "RRN-108",
      title = "Wine Zari Border Festive Dupatta",
      category = "Dupatta",
      price = 649,
      mrp = 1199,
      sizes = listOf("Free Size"),
      inStock = true,
      fabric = "Tissue Organza (2.5m)",
      description = "Gracefully draped deep burgundy festive dupatta edged with fine zari scallop trim for bridal & festive suits.",
      image = "./assets/product-suit.jpg"
    ),
    TrenzoProduct(
      id = "p-109",
      code = "RRN-109",
      title = "Nova Ivory Oversized Cotton T-Shirt",
      category = "T-Shirt",
      price = 499,
      mrp = 999,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "220 GSM Combed Cotton",
      description = "Crisp heavyweight ivory oversized streetwear tee crafted for structured drop-shoulder fit and breathable comfort.",
      image = "./assets/product-tshirt-oversized.jpg"
    ),
    TrenzoProduct(
      id = "p-110",
      code = "RRN-110",
      title = "Classic Maroon Drop-Shoulder T-Shirt",
      category = "T-Shirt",
      price = 599,
      mrp = 1099,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "240 GSM French Terry Cotton",
      description = "Rich deep maroon relaxed crewneck T-shirt with durable ribbed collar and effortless modern everyday drape.",
      image = "./assets/product-tshirt-maroon.jpg"
    ),
    TrenzoProduct(
      id = "p-111",
      code = "RRN-111",
      title = "Tailored Beige Wide-Leg Pleated Trousers",
      category = "Pant / Trousers",
      price = 899,
      mrp = 1599,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Breathable Cotton Twill",
      description = "High-waisted beige pleated wide-leg trousers with tailored front creases, side pockets, and crisp drape.",
      image = "./assets/product-trousers-pleated.jpg"
    ),
    TrenzoProduct(
      id = "p-112",
      code = "RRN-112",
      title = "Charcoal Tapered Utility Cargo Pants",
      category = "Pant / Trousers",
      price = 949,
      mrp = 1699,
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      inStock = true,
      fabric = "Stretch Cotton Ripstop",
      description = "Modern charcoal black tapered cargo trousers featuring dual flap utility pockets and comfortable mid-high rise.",
      image = "./assets/product-trousers-cargo.jpg"
    ),
    TrenzoProduct(
      id = "p-113",
      code = "RRN-113",
      title = "Soft Ivory Paisley Cotton Nighty",
      category = "Nighty",
      price = 649,
      mrp = 1099,
      sizes = listOf("M", "L", "XL", "XXL", "Free Size"),
      inStock = true,
      fabric = "100% Combed Cotton",
      description = "Relaxed-fit breathable gold paisley printed cotton nighty designed for effortless comfort across warm Indian nights.",
      image = "./assets/product-nighty.jpg"
    ),
    TrenzoProduct(
      id = "p-114",
      code = "RRN-114",
      title = "Airy Block-Print Lounge Nighty Set",
      category = "Nighty",
      price = 749,
      mrp = 1299,
      sizes = listOf("M", "L", "XL", "XXL", "Free Size"),
      inStock = false,
      fabric = "Pure Mulmul Cotton",
      description = "Feather-light breathable ivory loungewear set with relaxed straight silhouette. Restocking soon.",
      image = "./assets/product-plazo.jpg"
    )
  )

  fun categoryThumb(category: String): String = when (category) {
    "Kurti" -> "./assets/product-kurti.jpg"
    "Plazo Set" -> "./assets/product-plazo.jpg"
    "Suit" -> "./assets/product-suit.jpg"
    "Dupatta" -> "./assets/product-dupatta.jpg"
    "T-Shirt" -> "./assets/product-tshirt-oversized.jpg"
    "Pant / Trousers" -> "./assets/product-trousers-pleated.jpg"
    "Nighty" -> "./assets/product-nighty.jpg"
    "Wholesale", "Wholesale / Bulk" -> "./assets/product-wholesale-rack.jpg"
    else -> ""
  }

  fun discountPercent(price: Int, mrp: Int): Int {
    if (mrp <= price || mrp <= 0) return 0
    return (((mrp - price).toFloat() / mrp.toFloat()) * 100f).toInt()
  }

  fun formatInr(amount: Int): String = "₹" + String.format(java.util.Locale.forLanguageTag("en-IN"), "%,d", amount)
}

private val GDRIVE_FILE_REGEX = Regex("""drive\.google\.com/file/d/([a-zA-Z0-9_-]+)""", RegexOption.IGNORE_CASE)
private val GDRIVE_ID_REGEX = Regex("""drive\.google\.com/(?:open|uc)\?(?:[^#]*&)?id=([a-zA-Z0-9_-]+)""", RegexOption.IGNORE_CASE)

/** Auto-converts Google Drive share links into direct lh3 image URLs. */
fun formatImageUrl(rawUrl: String): String {
  val url = rawUrl.trim()
  if (url.isEmpty()) return ""
  if (url.startsWith("./") || url.startsWith("data:image/")) return url
  GDRIVE_FILE_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { id ->
    return "https://lh3.googleusercontent.com/d/$id"
  }
  GDRIVE_ID_REGEX.find(url)?.groupValues?.getOrNull(1)?.let { id ->
    return "https://lh3.googleusercontent.com/d/$id"
  }
  return if (url.startsWith("https://") || url.startsWith("http://")) url else ""
}

fun encodeUriToBase64Jpeg(context: Context, uri: Uri, maxSide: Int = 720): String? {
  return runCatching {
    val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream)
    } ?: return null
    val scale = minOf(1f, maxSide.toFloat() / maxOf(raw.width, raw.height).coerceAtLeast(1).toFloat())
    val resized = if (scale < 1f) {
      Bitmap.createScaledBitmap(
        raw,
        (raw.width * scale).toInt().coerceAtLeast(1),
        (raw.height * scale).toInt().coerceAtLeast(1),
        true
      )
    } else raw
    val out = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 78, out)
    if (resized !== raw) resized.recycle()
    raw.recycle()
    Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
  }.getOrNull()
}

fun decodeBase64Bitmap(base64: String): Bitmap? {
  if (base64.isBlank()) return null
  return runCatching {
    val clean = base64.substringAfter("base64,", base64)
    val bytes = Base64.decode(clean, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
  }.getOrNull()
}

fun TrenzoProduct.toJson(): JSONObject = JSONObject().apply {
  put("id", id); put("code", code); put("title", title); put("category", category)
  put("price", price); put("mrp", mrp); put("sizes", JSONArray(sizes))
  put("inStock", inStock); put("fabric", fabric); put("description", description)
  put("image", image); put("videoUrl", videoUrl)
}

fun JSONObject.toTrenzoProduct(): TrenzoProduct {
  val sizesArr = optJSONArray("sizes")
  val sizes = if (sizesArr != null && sizesArr.length() > 0) {
    List(sizesArr.length()) { sizesArr.getString(it) }
  } else TrenzoDefaults.ALL_SIZES
  return TrenzoProduct(
    id = optString("id"), code = optString("code"), title = optString("title"),
    category = optString("category", "Kurti"), price = optInt("price", 0), mrp = optInt("mrp", 0),
    sizes = sizes, inStock = optBoolean("inStock", true), fabric = optString("fabric"),
    description = optString("description"), image = optString("image", "./assets/product-kurti.jpg"),
    videoUrl = optString("videoUrl")
  )
}

fun HeroBanner.toJson(): JSONObject = JSONObject().apply {
  put("id", id); put("kicker", kicker); put("title", title); put("subtitle", subtitle)
  put("cta", cta); put("targetCategory", targetCategory); put("image", image)
}

fun JSONObject.toHeroBanner(): HeroBanner = HeroBanner(
  id = optString("id", "bnr-1"), kicker = optString("kicker", "RR Nova"), title = optString("title"),
  subtitle = optString("subtitle"), cta = optString("cta", "Shop Now"),
  targetCategory = optString("targetCategory", "All"), image = optString("image", "./assets/hero-festive.jpg")
)

fun TrenzoOrder.toJson(): JSONObject = JSONObject().apply {
  put("orderId", orderId); put("productId", productId); put("productCode", productCode)
  put("productTitle", productTitle); put("productImage", productImage); put("size", size)
  put("price", price); put("customerName", customerName); put("mobile", mobile)
  put("address", address); put("payerBank", payerBank); put("paymentMode", paymentMode)
  put("utr", utr); put("screenshotBase64", screenshotBase64)
  put("status", status); put("courier", courier); put("trackingId", trackingId)
  put("trackingUrl", trackingUrl); put("rejectionNote", rejectionNote)
  put("createdAtMillis", createdAtMillis)
}

fun JSONObject.toTrenzoOrder(): TrenzoOrder = TrenzoOrder(
  orderId = optString("orderId"), productId = optString("productId"), productCode = optString("productCode"),
  productTitle = optString("productTitle"), productImage = optString("productImage", "./assets/product-kurti.jpg"),
  size = optString("size", "M"), price = optInt("price", 0), customerName = optString("customerName"),
  mobile = optString("mobile"), address = optString("address"),
  payerBank = optString("payerBank"), paymentMode = optString("paymentMode", "UPI Intent"),
  utr = optString("utr"), screenshotBase64 = optString("screenshotBase64"),
  status = optString("status", "Awaiting Bank Match"),
  courier = optString("courier"), trackingId = optString("trackingId"), trackingUrl = optString("trackingUrl"),
  rejectionNote = optString("rejectionNote"), createdAtMillis = optLong("createdAtMillis", System.currentTimeMillis())
)

fun BulkEnquiry.toJson(): JSONObject = JSONObject().apply {
  put("id", id); put("name", name); put("phone", phone); put("qty", qty)
  put("category", category); put("notes", notes); put("createdAtMillis", createdAtMillis)
}

fun JSONObject.toBulkEnquiry(): BulkEnquiry = BulkEnquiry(
  id = optString("id"), name = optString("name"), phone = optString("phone"),
  qty = optInt("qty", 10), category = optString("category", "Mixed Catalog"),
  notes = optString("notes"), createdAtMillis = optLong("createdAtMillis", System.currentTimeMillis())
)

fun CartItem.toJson(): JSONObject = JSONObject().apply {
  put("productId", productId)
  put("size", size)
  put("qty", qty.coerceAtLeast(1))
}

fun JSONObject.toCartItem(): CartItem = CartItem(
  productId = optString("productId"),
  size = optString("size", "M"),
  qty = optInt("qty", 1).coerceAtLeast(1)
)
