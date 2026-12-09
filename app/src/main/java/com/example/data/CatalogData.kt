package com.example.data

import androidx.compose.ui.graphics.Color

const val SHOP_SMS_NUMBER = "9422104419"
const val SHOP_UPI_ID = "goalgondia@upi"
const val SHOP_FULL_ADDRESS = "At. Mehatakheda, Post. Kadikasa, Ta. Deori, Dist. Gondia, Maharashtra - 441901"

enum class ProductArtType {
    AGNI, RED_LABEL, EVEREST_RED, EVEREST_HALDI, EVEREST_GARAM,
    PARLE_G, SHAMPOO, OIL_FORTUNE, OIL_SAFFOLA,
    SOAP_LUX, SOAP_LIFEBUOY, SOAP_DETTOL, SOAP_SANTOOR, SOAP_RIN,
    COLGATE, MAGGI, ATTA, DAL, SALT, SUGAR
}

data class KiranaCategory(
    val id: String,
    val chipLabel: String,
    val title: String,
    val bannerBadge: String,
    val bannerHeadline: String,
    val bannerSub: String,
    val startColor: Color,
    val endColor: Color
)

data class KiranaProduct(
    val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val mrp: Int,
    val price: Int,
    val rating: String,
    val darjanQty: Int? = null,
    val darjanPrice: Double? = null,
    val cashback: Int = 0,
    val couponTag: String = "",
    val art: ProductArtType,
    val highlights: List<String>
) {
    fun unitRateFor(qty: Int): Double =
        if (darjanQty != null && darjanPrice != null && qty >= darjanQty) darjanPrice else price.toDouble()

    fun isDarjanActive(qty: Int): Boolean =
        darjanQty != null && darjanPrice != null && qty >= darjanQty
}

data class PromoCoupon(
    val code: String,
    val bonus: Int,
    val minOrder: Int,
    val label: String
)

data class CscService(
    val id: String,
    val title: String,
    val fee: String,
    val eta: String,
    val docs: String
)

data class PromoBanner(
    val badge: String,
    val headline: String,
    val subtitle: String,
    val startColor: Color,
    val endColor: Color
)

object CatalogData {
    val orderFiveSteps = listOf(
        "Order Placed (Online / SMS)",
        "Shop Confirmed & Packing",
        "Out for Delivery",
        "Delivered",
        "Coupon Cashback Credited"
    )

    val topBanners = listOf(
        PromoBanner(
            badge = "₹5 se ₹200 Sabhi Saman",
            headline = "Tata Agni Tea & Everest Masala Store!",
            subtitle = "₹5-₹10 chhoti jarurat se lekar ₹200 tak sabhi asli saman.",
            startColor = Color(0xFFDC2626),
            endColor = Color(0xFFF59E0B)
        ),
        PromoBanner(
            badge = "Online + Offline SMS Order",
            headline = "Net Band Ho Tab Bhi SMS Se Order Karein!",
            subtitle = "Cloud sync + Offline SMS dono system ek hi app me.",
            startColor = Color(0xFF2874F0),
            endColor = Color(0xFF6D28D9)
        ),
        PromoBanner(
            badge = "Gemini AI Sahayak + Parchi Scan",
            headline = "Parchi Photo Khinchein — AI List Bana Dega!",
            subtitle = "Handwritten Kirana list ko 1 tap me cart me jodein.",
            startColor = Color(0xFF059669),
            endColor = Color(0xFF0E7490)
        ),
        PromoBanner(
            badge = "Wholesale Darjan Deal",
            headline = "1 Darjan (12 Sabun) Par Wholesale Rate!",
            subtitle = "Lux, Lifebuoy, Dettol, Santoor, Rin 12 pcs par bachat.",
            startColor = Color(0xFFD97706),
            endColor = Color(0xFFEA580C)
        ),
        PromoBanner(
            badge = "GPay • PhonePe • QR + CSC",
            headline = "UPI QR Payment & In-App CSC Digital Seva!",
            subtitle = "7/12 Utara, Utpanna, Jati, PAN Card aur instant token.",
            startColor = Color(0xFF0F172A),
            endColor = Color(0xFF1E40AF)
        )
    )

    val midBanners = listOf(
        PromoBanner(
            badge = "Coupon: GONDIA10 / AGNI5",
            headline = "Cart Me Coupon Lagayein & Extra Cashback Payein!",
            subtitle = "₹5 se ₹200 tak har saman par rate ke hisab se cashback.",
            startColor = Color(0xFFD97706),
            endColor = Color(0xFFEAB308)
        ),
        PromoBanner(
            badge = "No-GPay Cashback Redeem",
            headline = "Wallet ₹10 Hone Par Dukan Se Hand Cash Lein",
            subtitle = "Shop Voucher Code banayein ya WhatsApp par share karein.",
            startColor = Color(0xFF047857),
            endColor = Color(0xFF0D9488)
        ),
        PromoBanner(
            badge = "Hybrid Online + SMS",
            headline = "Internet Ho Ya Na Ho — Order Hamesha Chalega!",
            subtitle = "Cloud Firestore sync + Direct Offline SMS order ready.",
            startColor = Color(0xFF1E40AF),
            endColor = Color(0xFF0284C7)
        )
    )

    val categories = listOf(
        KiranaCategory(
            id = "mini",
            chipLabel = "₹5-₹20 Mini",
            title = "₹5 se ₹20 Chhoti Jarurat (Daily Mini Packs)",
            bannerBadge = "CHHOTI JARURAT • ₹5 - ₹20",
            bannerHeadline = "₹5 Parle-G, ₹5 Everest Masala, ₹10 Tata Agni & Sabun!",
            bannerSub = "Rozmarra ki chhoti zarurat ka har pack ab ghar baithe mangwayein.",
            startColor = Color(0xFFF59E0B),
            endColor = Color(0xFFEF4444)
        ),
        KiranaCategory(
            id = "tea",
            chipLabel = "Tata Agni Chai",
            title = "Chai Patti Special (Tata Tea Agni & Red Label)",
            bannerBadge = "KADAK CHAI • COUPON CASHBACK",
            bannerHeadline = "Tata Tea Agni ₹10 se ₹130 Tak — Har Pack Par Cashback!",
            bannerSub = "Joshila swad aur taza patti seedha Mehatakheda dukan se.",
            startColor = Color(0xFFB91C1C),
            endColor = Color(0xFFD97706)
        ),
        KiranaCategory(
            id = "masala",
            chipLabel = "Everest Masala",
            title = "Everest Masala Store (₹5 Pouch se 200g Pack)",
            bannerBadge = "TASTE ME BEST • EVEREST",
            bannerHeadline = "Everest Tikhalal, Haldi & Garam Masala — ₹5 se ₹92 Tak!",
            bannerSub = "Shudh masale aur coupon cashback rate ke saath.",
            startColor = Color(0xFFEA580C),
            endColor = Color(0xFFBE123C)
        ),
        KiranaCategory(
            id = "soap",
            chipLabel = "Darjan Sabun",
            title = "Darjan Sabun & Safai (12 Pcs Wholesale Rate)",
            bannerBadge = "DARJAN WHOLESALE DEAL",
            bannerHeadline = "1 Darjan (12 Sabun) Lene Par Seedha Wholesale Rate!",
            bannerSub = "Lux, Lifebuoy, Dettol, Santoor aur Rin Bar 12 pcs par bachat.",
            startColor = Color(0xFF2874F0),
            endColor = Color(0xFF3730A3)
        ),
        KiranaCategory(
            id = "oil",
            chipLabel = "Refined Oil",
            title = "Refined Cooking Oil (Coupon Cashback Pack)",
            bannerBadge = "OIL COUPON CASHBACK",
            bannerHeadline = "Fortune & Saffola Oil Par ₹3 se ₹7 Coupon Cashback!",
            bannerSub = "500ml chhota pouch (₹72) aur 1L pouch (₹136–₹164) dono available.",
            startColor = Color(0xFF047857),
            endColor = Color(0xFF0D9488)
        ),
        KiranaCategory(
            id = "ration",
            chipLabel = "Atta & Ration",
            title = "Atta, Dal, Chawal & Daily Ration (Under ₹200)",
            bannerBadge = "GHAR KA SHUDH RATION",
            bannerHeadline = "Chakki Atta, Toor Dal, Shakkar & Tata Salt — Sahi Wazan!",
            bannerSub = "Sabhi zaroori ration ₹28 se ₹152 tak best gaon rate par.",
            startColor = Color(0xFFA16207),
            endColor = Color(0xFFC2410C)
        )
    )

    val promoCoupons = listOf(
        PromoCoupon("AGNI5", 5, 80, "₹80+ Order Par +₹5 Extra Cashback"),
        PromoCoupon("OIL5PLUS", 5, 100, "₹100+ Order Par +₹5 Bonus Cashback"),
        PromoCoupon("GONDIA10", 10, 200, "₹200+ Order Par +₹10 Extra Cashback")
    )

    val products = listOf(
        // MINI ₹5-₹20
        KiranaProduct(
            id = "mini_parleg_5",
            name = "Parle-G Original Gluco Biscuit (₹5 Pack)",
            category = "mini", unit = "1 Pack (₹5)", mrp = 5, price = 5, rating = "4.9",
            art = ProductArtType.PARLE_G,
            highlights = listOf("Chhoti jarurat ₹5 wala asli Parle-G pack", "Chai ke saath sabka pasandida", "Fresh crunchy stock")
        ),
        KiranaProduct(
            id = "mini_everest_garam_5",
            name = "Everest Garam Masala Pouch (₹5 Pack)",
            category = "mini", unit = "1 Pouch (₹5)", mrp = 5, price = 5, rating = "4.8",
            art = ProductArtType.EVEREST_GARAM,
            highlights = listOf("Ek time ki sabzi ke liye ₹5 Everest Garam Masala", "Taaza khushbu aur swad", "Har ghar ki chhoti jarurat")
        ),
        KiranaProduct(
            id = "mini_shampoo_5",
            name = "Clinic Plus Shampoo (5 Sachet Strip)",
            category = "mini", unit = "5 Pouches (₹5)", mrp = 5, price = 5, rating = "4.7",
            art = ProductArtType.SHAMPOO,
            highlights = listOf("₹1 wale 5 shampoo pouch sirf ₹5 me", "Daily hair wash chhoti jarurat", "Original HUL pack")
        ),
        KiranaProduct(
            id = "mini_agni_10",
            name = "Tata Tea Agni Chhota Pack (₹10)",
            category = "mini", unit = "1 Pouch (₹10)", mrp = 10, price = 10, rating = "4.9",
            cashback = 1, couponTag = "COUPON ₹1", art = ProductArtType.AGNI,
            highlights = listOf("₹10 wala asli Tata Tea Agni pouch", "Har pouch par ₹1 wallet cashback", "Kadak joshili chai")
        ),
        KiranaProduct(
            id = "mini_everest_haldi_10",
            name = "Everest Haldi Powder Pouch (₹10)",
            category = "mini", unit = "1 Pouch (₹10)", mrp = 10, price = 10, rating = "4.8",
            cashback = 1, couponTag = "COUPON ₹1", art = ProductArtType.EVEREST_HALDI,
            highlights = listOf("₹10 wala Everest Haldi powder pouch", "Har pouch par ₹1 cashback", "Shudh rang aur swad")
        ),
        KiranaProduct(
            id = "mini_everest_mirchi_10",
            name = "Everest Tikhalal Chilli Pouch (₹10)",
            category = "mini", unit = "1 Pouch (₹10)", mrp = 10, price = 10, rating = "4.8",
            cashback = 1, couponTag = "COUPON ₹1", art = ProductArtType.EVEREST_RED,
            highlights = listOf("₹10 wala Everest Tikhalal mirchi pouch", "Har pouch par ₹1 cashback", "Teekha aur laal rang")
        ),
        KiranaProduct(
            id = "mini_lifebuoy_10",
            name = "Lifebuoy Care Chhota Soap (₹10)",
            category = "mini", unit = "1 Bar (₹10)", mrp = 10, price = 10, rating = "4.8",
            darjanQty = 12, darjanPrice = 9.0, art = ProductArtType.SOAP_LIFEBUOY,
            highlights = listOf("₹10 wala chhota Lifebuoy sabun", "12 pcs (1 Darjan) lene par ₹9/pc (₹108 me 12)", "Daily handwash & bath")
        ),
        KiranaProduct(
            id = "mini_rin_10",
            name = "Rin Detergent Bar Chhota (₹10)",
            category = "mini", unit = "1 Bar (₹10)", mrp = 10, price = 10, rating = "4.7",
            darjanQty = 12, darjanPrice = 8.75, art = ProductArtType.SOAP_RIN,
            highlights = listOf("₹10 wala Rin kapde dhone ka sabun", "12 pcs (1 Darjan) ₹105 me wholesale rate", "Chamakdar safai")
        ),
        KiranaProduct(
            id = "mini_colgate_10",
            name = "Colgate Strong Teeth Mini (₹10)",
            category = "mini", unit = "1 Tube (₹10)", mrp = 10, price = 10, rating = "4.8",
            art = ProductArtType.COLGATE,
            highlights = listOf("₹10 wala chhota Colgate toothpaste", "Safar aur rozana ke liye best", "100% original pack")
        ),
        KiranaProduct(
            id = "mini_maggi_14",
            name = "Maggi 2-Minute Masala Noodles (₹14)",
            category = "mini", unit = "70g Pack", mrp = 14, price = 14, rating = "4.9",
            art = ProductArtType.MAGGI,
            highlights = listOf("Bachhon ki pasandida ₹14 wali Maggi", "2 minute me taiyar", "Fresh stock")
        ),

        // TEA
        KiranaProduct(
            id = "tea_agni_100g",
            name = "Tata Tea Agni Strong Leaf (100g)",
            category = "tea", unit = "100g Pack", mrp = 32, price = 30, rating = "4.8",
            cashback = 2, couponTag = "COUPON ₹2", art = ProductArtType.AGNI,
            highlights = listOf("Tata Tea Agni 100g pack par ₹2 coupon cashback", "Joshila swad aur kadak rang", "Mehatakheda store fresh stock")
        ),
        KiranaProduct(
            id = "tea_agni_250g",
            name = "Tata Tea Agni Kadak Chai (250g)",
            category = "tea", unit = "250g Pack", mrp = 75, price = 68, rating = "4.9",
            cashback = 4, couponTag = "COUPON ₹4", art = ProductArtType.AGNI,
            highlights = listOf("Tata Tea Agni 250g par ₹4 coupon cashback", "Gaon ki sabse pasandida kadak chai", "MRP ₹75 se seedhi chhoot")
        ),
        KiranaProduct(
            id = "tea_agni_500g",
            name = "Tata Tea Agni Family Pack (500g)",
            category = "tea", unit = "500g Pack", mrp = 145, price = 130, rating = "4.9",
            cashback = 6, couponTag = "COUPON ₹6", art = ProductArtType.AGNI,
            highlights = listOf("Tata Tea Agni 500g pack par ₹6 coupon cashback", "Poore mahine ki bachat", "Sealed fresh aroma pack")
        ),
        KiranaProduct(
            id = "tea_redlabel_250g",
            name = "Brooke Bond Red Label Tea (250g)",
            category = "tea", unit = "250g Pack", mrp = 145, price = 135, rating = "4.8",
            cashback = 5, couponTag = "COUPON ₹5", art = ProductArtType.RED_LABEL,
            highlights = listOf("Red Label 250g par ₹5 coupon cashback", "Swad aur sehat ka bharosa", "Fresh stock")
        ),

        // MASALA
        KiranaProduct(
            id = "mas_everest_mirchi_100g",
            name = "Everest Tikhalal Chilli (100g)",
            category = "masala", unit = "100g Box", mrp = 52, price = 48, rating = "4.9",
            cashback = 2, couponTag = "COUPON ₹2", art = ProductArtType.EVEREST_RED,
            highlights = listOf("Everest Tikhalal 100g par ₹2 coupon cashback", "Shudh lal mirch powder", "Taste me best")
        ),
        KiranaProduct(
            id = "mas_everest_mirchi_200g",
            name = "Everest Tikhalal Chilli (200g)",
            category = "masala", unit = "200g Pack", mrp = 102, price = 92, rating = "4.9",
            cashback = 4, couponTag = "COUPON ₹4", art = ProductArtType.EVEREST_RED,
            highlights = listOf("Everest Tikhalal 200g par ₹4 coupon cashback", "Bada family bachat pack", "100% pure Everest quality")
        ),
        KiranaProduct(
            id = "mas_everest_haldi_100g",
            name = "Everest Haldi / Turmeric (100g)",
            category = "masala", unit = "100g Box", mrp = 40, price = 36, rating = "4.8",
            cashback = 2, couponTag = "COUPON ₹2", art = ProductArtType.EVEREST_HALDI,
            highlights = listOf("Everest Haldi 100g par ₹2 coupon cashback", "Natural golden colour & aroma", "Fresh stock")
        ),
        KiranaProduct(
            id = "mas_everest_garam_50g",
            name = "Everest Garam Masala Box (50g)",
            category = "masala", unit = "50g Box", mrp = 50, price = 46, rating = "4.9",
            cashback = 2, couponTag = "COUPON ₹2", art = ProductArtType.EVEREST_GARAM,
            highlights = listOf("Everest Garam Masala 50g par ₹2 coupon cashback", "Har sabzi aur dal me lajawab swad", "Sealed box")
        ),

        // DARJAN SOAP
        KiranaProduct(
            id = "soap_santoor",
            name = "Santoor Sandal & Turmeric (100g)",
            category = "soap", unit = "100g Bar", mrp = 38, price = 35, rating = "4.8",
            darjanQty = 12, darjanPrice = 30.0, art = ProductArtType.SOAP_SANTOOR,
            highlights = listOf("1-11 pcs: ₹35/pc retail rate", "1 Darjan (12 pcs) ₹30/pc wholesale (₹60 bachat!)", "Chandan aur Haldi")
        ),
        KiranaProduct(
            id = "soap_lifebuoy",
            name = "Lifebuoy Total 10 Soap (125g)",
            category = "soap", unit = "125g Bar", mrp = 38, price = 36, rating = "4.8",
            darjanQty = 12, darjanPrice = 31.0, art = ProductArtType.SOAP_LIFEBUOY,
            highlights = listOf("1-11 pcs: ₹36/pc retail rate", "1 Darjan (12 pcs) ₹31/pc wholesale (₹60 bachat!)", "99.9% germ protection")
        ),
        KiranaProduct(
            id = "soap_lux",
            name = "Lux Creamy Bathing Soap (100g)",
            category = "soap", unit = "100g Bar", mrp = 40, price = 38, rating = "4.7",
            darjanQty = 12, darjanPrice = 32.0, art = ProductArtType.SOAP_LUX,
            highlights = listOf("1-11 pcs: ₹38/pc retail rate", "1 Darjan (12 pcs) ₹32/pc wholesale (₹72 bachat!)", "Soft glowing skin")
        ),
        KiranaProduct(
            id = "soap_dettol",
            name = "Dettol Original Soap (125g)",
            category = "soap", unit = "125g Bar", mrp = 48, price = 45, rating = "4.9",
            darjanQty = 12, darjanPrice = 39.0, art = ProductArtType.SOAP_DETTOL,
            highlights = listOf("1-11 pcs: ₹45/pc retail rate", "1 Darjan (12 pcs) ₹39/pc wholesale (₹72 bachat!)", "Family hygiene")
        ),

        // REFINED OIL
        KiranaProduct(
            id = "oil_fortune_500ml",
            name = "Fortune Sunlite Oil (500ml)",
            category = "oil", unit = "500 ml Pouch", mrp = 80, price = 72, rating = "4.8",
            cashback = 3, couponTag = "COUPON ₹3", art = ProductArtType.OIL_FORTUNE,
            highlights = listOf("500ml chhota pouch par ₹3 coupon cashback", "Budget friendly pack", "Fresh stock")
        ),
        KiranaProduct(
            id = "oil_fortune_1l",
            name = "Fortune Sunlite Refined Oil (1L)",
            category = "oil", unit = "1 Litre Pouch", mrp = 155, price = 136, rating = "4.9",
            cashback = 5, couponTag = "COUPON ₹5", art = ProductArtType.OIL_FORTUNE,
            highlights = listOf("Har 1L pouch par ₹5 coupon cashback rate", "Light & healthy cooking oil", "Original sealed pouch")
        ),
        KiranaProduct(
            id = "oil_saffola_1l",
            name = "Saffola Gold Healthy Oil (1L)",
            category = "oil", unit = "1 Litre Pouch", mrp = 185, price = 164, rating = "4.9",
            cashback = 7, couponTag = "COUPON ₹7", art = ProductArtType.OIL_SAFFOLA,
            highlights = listOf("Har 1L pouch par ₹7 coupon cashback rate", "Heart healthy dual seed oil", "Under ₹200 best deal")
        ),

        // RATION
        KiranaProduct(
            id = "rat_salt_1kg",
            name = "Tata Salt Iodized Namak (1kg)",
            category = "ration", unit = "1 kg Pack", mrp = 30, price = 28, rating = "4.9",
            cashback = 1, couponTag = "COUPON ₹1", art = ProductArtType.SALT,
            highlights = listOf("Desh ka namak Tata Salt 1kg", "₹1 coupon cashback", "Sahi wazan")
        ),
        KiranaProduct(
            id = "rat_sugar_1kg",
            name = "Refined White Crystal Sugar (1kg)",
            category = "ration", unit = "1 kg Pack", mrp = 48, price = 43, rating = "4.7",
            art = ProductArtType.SUGAR,
            highlights = listOf("Saaf aur chamakdar dane", "Chai aur mithai ke liye best", "Sahi wazan ki guarantee")
        ),
        KiranaProduct(
            id = "rat_atta_2kg",
            name = "Aashirvaad Chakki Atta (2kg)",
            category = "ration", unit = "2 kg Pack", mrp = 118, price = 105, rating = "4.8",
            cashback = 3, couponTag = "COUPON ₹3", art = ProductArtType.ATTA,
            highlights = listOf("2kg pack par ₹3 coupon cashback", "100% MP Sharbati gehu", "Naram rotion ke liye")
        ),
        KiranaProduct(
            id = "rat_toor_dal_1kg",
            name = "Premium Unpolished Toor Dal (1kg)",
            category = "ration", unit = "1 kg Pack", mrp = 175, price = 152, rating = "4.8",
            cashback = 4, couponTag = "COUPON ₹4", art = ProductArtType.DAL,
            highlights = listOf("1kg Toor Dal par ₹4 coupon cashback", "Bina polish ki shudh dal", "Jaldi galne wali swadisht dal")
        )
    )

    val cscServices = listOf(
        CscService("csc_income", "Income Certificate (Utpanna Dakhla)", "₹50", "3-5 Din", "Aadhaar Card, Ration Card, Talathi Ahwal"),
        CscService("csc_caste", "Caste Certificate (Jati Dakhla)", "₹70", "5-7 Din", "Aadhaar, School TC, Father/Relative Caste Proof"),
        CscService("csc_domicile", "Domicile / Nationality Certificate", "₹60", "4-6 Din", "Aadhaar Card, Ration Card, Residence Proof"),
        CscService("csc_712", "Digital 7/12 Utara & 8A Satbara", "₹20", "Same Day", "Gat Number / Survey Number & Mauza Name"),
        CscService("csc_pan", "New / Correction PAN Card", "₹120", "7-10 Din", "Aadhaar Card, 2 Photo, Signature"),
        CscService("csc_ayushman", "Ayushman Bharat Golden Card (5 Lakh)", "₹30", "Same Day", "Aadhaar Card & Ration Card Number"),
        CscService("csc_pmkisan", "PM Kisan e-KYC & Land Seeding", "₹30", "Instant", "Aadhaar Linked Mobile & PM Kisan Reg No."),
        CscService("csc_bijli", "Mahavitaran Bijli Bill Payment", "Zero Extra", "Instant Receipt", "12-Digit Consumer Number")
    )

    val villageOptions = listOf(
        "Mehatakheda (441901)",
        "Kadikasa (441901)",
        "Deori Taluka (441901)",
        "Other Village (Dist. Gondia)"
    )

    fun findProduct(id: String): KiranaProduct? = products.firstOrNull { it.id == id }
}
