package com.example.data

import com.example.data.model.ColorOption
import com.example.data.model.Product
import com.example.data.model.ReviewItem
import com.example.data.model.SizeGuideItem

object FashionData {

  const val STORE_NAME = "Norise Store"
  const val STORE_TAGLINE = "Elegan Women by NORANISA"
  const val WHATSAPP_DISPLAY = "085754976014"
  const val WHATSAPP_NUMBER_WA = "6285754976014"

  val categories = listOf(
    "Semua",
    "Dress & Gaun",
    "Blus & Kemeja",
    "Tunik & Gamis",
    "Outer & Blazer",
    "Rok & Bawahan",
    "Setelan & Formal"
  )

  val productCategories: List<String> = categories.filter { it != "Semua" }

  val categoryDescriptions: Map<String, String> = mapOf(
    "Dress & Gaun" to "Gaun pesta, maxi dress, dan koleksi siluet feminin eksklusif",
    "Blus & Kemeja" to "Atasan organza, silky crepe, dan blus elegan harian maupun kantor",
    "Tunik & Gamis" to "Busana modest flowly berbordir lembut dengan detail premium",
    "Outer & Blazer" to "Cardigan rajut mutiara dan blazer tweed berpotongan Parisian chic",
    "Rok & Bawahan" to "Rok plisket satin, mermaid skirt, dan bawahan high-waist menawan",
    "Setelan & Formal" to "Two-piece linen set dan busana formal modern siap pakai"
  )

  val sizeGuideList = listOf(
    SizeGuideItem("XS", "78-82 cm", "60-64 cm", "86-90 cm", "110-125 cm"),
    SizeGuideItem("S", "83-87 cm", "65-69 cm", "91-95 cm", "112-127 cm"),
    SizeGuideItem("M", "88-92 cm", "70-74 cm", "96-100 cm", "114-129 cm"),
    SizeGuideItem("L", "93-98 cm", "75-80 cm", "101-106 cm", "116-131 cm"),
    SizeGuideItem("XL", "99-105 cm", "81-87 cm", "107-113 cm", "118-133 cm"),
    SizeGuideItem("XXL", "106-112 cm", "88-94 cm", "114-120 cm", "120-135 cm")
  )

  val sampleReviews = listOf(
    ReviewItem(
      reviewerName = "Clara Shinta",
      rating = 5,
      date = "2 hari lalu",
      size = "M",
      color = "Rose Blush",
      comment = "Bahan super adem dan jatuh banget saat dipakai! Jahitan butik sangat rapi, tidak menerawang sama sekali."
    ),
    ReviewItem(
      reviewerName = "Dewi Anggraini",
      rating = 5,
      date = "5 hari lalu",
      size = "S",
      color = "Broken White",
      comment = "Cuttingnya bikin terlihat langsing dan anggun. Dipakai untuk acara wisuda dan pesta sangat pas."
    ),
    ReviewItem(
      reviewerName = "Nadya Putri",
      rating = 4,
      date = "1 minggu lalu",
      size = "L",
      color = "Sage Green",
      comment = "Warnanya elegan soft pastel persis seperti foto. Detail kancing dan kerahnya mewah. Pelayanan admin WhatsApp juga sangat ramah."
    )
  )

  // Clean catalog at initial launch: only admin-uploaded items appear
  val sampleProducts = emptyList<Product>()

  // Admin quick-upload presets (only uploaded when admin explicitly triggers upload)
  val adminPresetProducts = listOf(
    Product(
      id = "preset_01",
      name = "Aurelia Silk Pleated Maxi Dress",
      brand = "Elegan Women by NORANISA",
      category = "Dress & Gaun",
      price = 389000L,
      originalPrice = 520000L,
      discountPercent = 25,
      rating = 4.9,
      reviewCount = 142,
      soldCount = 428,
      description = "Gaun maxi berpotongan A-line dengan aksen lipit plisket halus dan pita serut pinggang yang menonjolkan siluet tubuh feminin nan elegan.",
      material = "Sutera Silk Satin & Pleated Rayon Premium",
      careGuide = "Cuci dengan air dingin, hindari pemutih, setrika suhu sedang dengan alas kain.",
      fitGuide = "Model memakai ukuran S (Tinggi 172cm, LD 84cm). Regular elegant fit.",
      imageUrl = "https://images.unsplash.com/photo-1595777457583-95e059d581b8?w=800&q=80",
      colors = listOf(
        ColorOption("Rose Blush", 0xFFE8B4B8L),
        ColorOption("Emerald Olive", 0xFF4A6B5BL),
        ColorOption("Champagne Gold", 0xFFD8C7A5L),
        ColorOption("Midnight Black", 0xFF1C1B1FL)
      ),
      sizes = listOf("XS", "S", "M", "L", "XL"),
      tags = listOf("Best Seller", "New Season", "Pesta & Kasual"),
      bestSeller = true,
      newArrival = true
    ),
    Product(
      id = "preset_02",
      name = "Seraphina French Tweed Blazer Outer",
      brand = "Elegan Women by NORANISA",
      category = "Outer & Blazer",
      price = 459000L,
      originalPrice = 650000L,
      discountPercent = 29,
      rating = 4.9,
      reviewCount = 98,
      soldCount = 310,
      description = "Outer blazer gaya Parisian chic dengan tekstur rajut tweed Prancis berpadu kancing mutiara vintage.",
      material = "French Wool Tweed Texture dengan Lining Katun Satin Dingin",
      careGuide = "Dry clean disarankan, simpan dengan gantungan busa agar bentuk bahu tetap tegap.",
      fitGuide = "Struktur bahu semi-padded yang mempertegas postur tubuh tetap ramping.",
      imageUrl = "https://images.unsplash.com/photo-1548624149-f9b1859aa7d0?w=800&q=80",
      colors = listOf(
        ColorOption("Vanilla Cream", 0xFFF3ECE0L),
        ColorOption("Dusty Mauve", 0xFFAB8793L),
        ColorOption("Classic Noir", 0xFF232227L)
      ),
      sizes = listOf("S", "M", "L", "XL"),
      tags = listOf("Best Seller", "Office & Party", "Chic"),
      bestSeller = true
    ),
    Product(
      id = "preset_03",
      name = "Zahara Embroidery Chiffon Tunik Gamis",
      brand = "Elegan Women by NORANISA",
      category = "Tunik & Gamis",
      price = 329000L,
      originalPrice = 420000L,
      discountPercent = 21,
      rating = 4.8,
      reviewCount = 215,
      soldCount = 680,
      description = "Tunik gamis modern dengan sulaman bordir floral benang emas di dada dan ujung lengan lonceng. Wudhu-friendly dan busui-friendly.",
      material = "Ceruty Babydoll Premium Full Furing Katun Rayon",
      careGuide = "Cuci tangan lembut, keringkan di tempat teduh.",
      fitGuide = "Cutting loose flowy ramah berbagai ukuran tubuh, panjang menutup sempurna.",
      imageUrl = "https://images.unsplash.com/photo-1585487000160-6ebcfceb0d03?w=800&q=80",
      colors = listOf(
        ColorOption("Sage Green", 0xFF9CAF88L),
        ColorOption("Terracotta Rose", 0xFFC97A63L),
        ColorOption("Dusty Lilac", 0xFFB39EB5L),
        ColorOption("Pure Pearl", 0xFFFAF9F6L)
      ),
      sizes = listOf("S", "M", "L", "XL", "XXL"),
      tags = listOf("Modest Wear", "Busui Friendly", "Best Seller"),
      bestSeller = true
    ),
    Product(
      id = "preset_04",
      name = "Eleanor Organza Puffy Sleeve Blouse",
      brand = "Elegan Women by NORANISA",
      category = "Blus & Kemeja",
      price = 249000L,
      originalPrice = 330000L,
      discountPercent = 24,
      rating = 4.7,
      reviewCount = 84,
      soldCount = 265,
      description = "Blus wanita kontemporer berkerut di leher dengan lengan puff organza transparan berlapis lembut.",
      material = "Silky Crepe dipadukan Lengan Organza Halus",
      careGuide = "Setrika suhu rendah bagian organza, jangan peras terlalu kencang.",
      fitGuide = "Pas di badan bagian torso dengan aksen bervolume manis di lengan.",
      imageUrl = "https://images.unsplash.com/photo-1564257631407-4deb1f99d992?w=800&q=80",
      colors = listOf(
        ColorOption("Soft Peach", 0xFFFFDAB9L),
        ColorOption("Sky Blue", 0xFFB0C4DEL),
        ColorOption("Broken White", 0xFFFDFBF7L)
      ),
      sizes = listOf("XS", "S", "M", "L"),
      tags = listOf("New Season", "Trending"),
      newArrival = true
    ),
    Product(
      id = "preset_05",
      name = "Camille Pleated Satin Mermaid Skirt",
      brand = "Elegan Women by NORANISA",
      category = "Rok & Bawahan",
      price = 225000L,
      originalPrice = 299000L,
      discountPercent = 25,
      rating = 4.8,
      reviewCount = 112,
      soldCount = 390,
      description = "Rok panjang model duyung (mermaid) dengan detail plisket satin bergelombang indah saat melangkah.",
      material = "Heavyweight Satin Silk Anti-Kusut",
      careGuide = "Gantung langsung setelah dicuci tanpa perlu disetrika agar plisket awet.",
      fitGuide = "High-waist fit yang memberi ilusi kaki lebih jenjang.",
      imageUrl = "https://images.unsplash.com/photo-1583496661160-fb5886a0aaaa?w=800&q=80",
      colors = listOf(
        ColorOption("Champagne", 0xFFF7E7CEL),
        ColorOption("Rosewood", 0xFF9E4760L),
        ColorOption("Olive Glaze", 0xFF556B2FL),
        ColorOption("Jet Black", 0xFF1A1A1AL)
      ),
      sizes = listOf("S", "M", "L", "XL"),
      tags = listOf("Diskon 25%", "High Waist")
    ),
    Product(
      id = "preset_06",
      name = "Valencia Korean Linen Co-Ord Set",
      brand = "Elegan Women by NORANISA",
      category = "Setelan & Formal",
      price = 399000L,
      originalPrice = 520000L,
      discountPercent = 23,
      rating = 4.9,
      reviewCount = 176,
      soldCount = 512,
      description = "Setelan two-piece wanita ala Korea terdiri dari cropped vest berkancing tortoise dan celana kulot wide-leg.",
      material = "100% French Washed Linen Premium",
      careGuide = "Cuci dengan deterjen lembut, jemur di tempat berangin.",
      fitGuide = "Relaxed tailored fit yang tetap memberi lekuk tubuh proporsional.",
      imageUrl = "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=800&q=80",
      colors = listOf(
        ColorOption("Matcha Green", 0xFF8F9779L),
        ColorOption("Buttercream", 0xFFFFF1C5L),
        ColorOption("Oatmeal Beige", 0xFFD8CCB5L)
      ),
      sizes = listOf("S", "M", "L", "XL"),
      tags = listOf("Best Seller", "Korean Look", "Two-Piece Set"),
      bestSeller = true,
      newArrival = true
    )
  )
}
