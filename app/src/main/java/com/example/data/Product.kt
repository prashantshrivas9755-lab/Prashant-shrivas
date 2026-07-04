package com.example.data

data class Product(
    val id: String,
    val name: String,
    val category: String, // "Kurtis" or "Sarees"
    val price: Double,
    val description: String,
    val fabric: String,
    val craftsmanship: String,
    val care: String,
    val sizes: List<String> = listOf("S", "M", "L", "XL"),
    val accentColor: Long // Forest Green, terracotta, charcoal, etc.
) {
    val displayPrice: String
        get() = "₹%,.0f".format(price)
}

object ProductCatalog {
    val items = listOf(
        Product(
            id = "saree_banarasi_1",
            name = "Banarasi Gold Zari Saree",
            category = "Sarees",
            price = 24500.0,
            description = "A magnificent heritage Banarasi saree handwoven in pure mulberry silk. Features classic floral vine creepers (Jaal work) in genuine gold-plated zari across the body, with a dense, regal pallu detailing timeless Indian craftsmanship.",
            fabric = "100% Pure Mulberry Silk",
            craftsmanship = "Handloom Banarasi Weave",
            care = "Dry Clean Only",
            sizes = listOf("Free Size"),
            accentColor = 0xFFD4AF37 // Gold
        ),
        Product(
            id = "saree_kanchipuram_1",
            name = "Kanchipuram Temple Border Saree",
            category = "Sarees",
            price = 28900.0,
            description = "Woven by master weavers in Kanchipuram, this pure silk saree features striking contrast borders with traditional 'Korvai' temple motifs. The deep crimson body is paired with an emerald green border enriched with gold thread embroidery.",
            fabric = "Pure Handloom Silk",
            craftsmanship = "Korvai Temple Weaving",
            care = "Dry Clean Only",
            sizes = listOf("Free Size"),
            accentColor = 0xFF1F3D2B // Deep Forest Green
        ),
        Product(
            id = "saree_chanderi_1",
            name = "Chanderi Tissue Gold Saree",
            category = "Sarees",
            price = 18200.0,
            description = "Sheer elegance from the town of Chanderi. This light, gossamer silk-cotton tissue saree carries a golden sheen, decorated with hand-embroidered buttis and a minimal, sophisticated gold selvedge. Drapes gracefully with a subtle, expensive glow.",
            fabric = "Silk-Cotton Tissue",
            craftsmanship = "Handspun Chanderi Weave",
            care = "Dry Clean Only, Handle with Care",
            sizes = listOf("Free Size"),
            accentColor = 0xFFE5D5B8 // Soft Champagne Gold
        ),
        Product(
            id = "saree_linen_1",
            name = "Sage Green Linen Saree",
            category = "Sarees",
            price = 12800.0,
            description = "A testament to quiet, organic luxury. Handspun from pure French linen, this light sage green saree is styled with a thin gold-thread border (Zari selvedge) and subtle vertical stripes in the pallu. Designed for comfortable, modern drapes.",
            fabric = "100% Organic Handspun Linen",
            craftsmanship = "Handloom Weave with Zari Selvedge",
            care = "Dry Clean Recommended",
            sizes = listOf("Free Size"),
            accentColor = 0xFF8FBC8F // Sage Green
        ),
        Product(
            id = "kurti_sage_1",
            name = "Sage Hand-Embroidered Kurta",
            category = "Kurtis",
            price = 7500.0,
            description = "An understated, elegant kurta styled in premium handspun linen. Featuring delicate tonal floral hand embroidery around the refined split V-neckline, side pockets, and clean three-quarter sleeves. Perfect for serene daywear.",
            fabric = "100% Premium Organic Linen",
            craftsmanship = "Hand Embroidery",
            care = "Gentle Hand Wash or Dry Clean",
            sizes = listOf("S", "M", "L", "XL"),
            accentColor = 0xFF556B2F // Olive Sage
        ),
        Product(
            id = "kurti_terracotta_1",
            name = "Terracotta Wooden Block Print Kurti",
            category = "Kurtis",
            price = 6200.0,
            description = "A warm, earthy straight-cut kurti crafted from premium organic cotton. Decorated with traditional floral block print motifs using eco-friendly natural terracotta dyes. Sourced directly from master artisans in Rajasthan.",
            fabric = "100% Fine Organic Cotton",
            craftsmanship = "Hand Wooden Block Printing",
            care = "Wash Separately in Cold Water",
            sizes = listOf("S", "M", "L", "XL"),
            accentColor = 0xFFC2614E // Terracotta
        ),
        Product(
            id = "kurti_indigo_1",
            name = "Indigo Shibori Organic Kurta",
            category = "Kurtis",
            price = 5800.0,
            description = "Featuring organic Shibori tie-dye patterns in authentic natural indigo dyes. This relaxed-fit A-line kurta is tailored with deep side slits, premium wooden buttons, and structured roll-up cuff sleeves.",
            fabric = "100% Organic Indigo Cotton",
            craftsmanship = "Natural Dyeing & Shibori Art",
            care = "Dry Clean First, Then Cold Wash Separately",
            sizes = listOf("S", "M", "L", "XL"),
            accentColor = 0xFF2A52BE // Indigo Blue
        ),
        Product(
            id = "kurti_ivory_1",
            name = "Ivory Raw Tussar Silk Kurta",
            category = "Kurtis",
            price = 9500.0,
            description = "Crafted in rich, textured Tussar wild silk, this straight-cut kurta features elegant, minimalist vertical kantha stitches in charcoal and gold thread. An expensive, tactile experience suited for boutique wardrobes.",
            fabric = "100% Raw Tussar Silk",
            craftsmanship = "Hand Kantha Threadwork",
            care = "Dry Clean Only",
            sizes = listOf("S", "M", "L", "XL"),
            accentColor = 0xFFECE0D1 // Ivory Raw Silk
        )
    )

    fun getProductById(id: String): Product? {
        return items.find { it.id == id }
    }
}
