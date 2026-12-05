package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FashionData
import com.example.data.model.Product
import com.example.ui.Screen
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Long): String {
  val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
  return "Rp " + formatter.format(amount)
}

fun openWhatsAppOrder(
  context: Context,
  product: Product,
  selectedColor: String? = null,
  selectedSize: String? = null
) {
  val detailsBuilder = StringBuilder().apply {
    append("Halo Admin ${FashionData.STORE_NAME}, saya ingin memesan busana berikut:\n\n")
    append("• Nama Produk: ${product.name}\n")
    append("• Brand: ${product.brand}\n")
    append("• Kategori: ${product.category}\n")
    if (product.material.isNotBlank()) {
      append("• Bahan: ${product.material}\n")
    }
    if (!selectedColor.isNullOrBlank()) {
      append("• Warna Pilihan: $selectedColor\n")
    }
    if (!selectedSize.isNullOrBlank()) {
      append("• Ukuran: $selectedSize\n")
    }
    append("• Harga: ${formatRupiah(product.price)}\n\n")
    append("Mohon informasi ketersediaan stok dan proses transaksi selanjutnya. Terima kasih!")
  }

  val encodedText = Uri.encode(detailsBuilder.toString())
  val waUrl = "https://wa.me/${FashionData.WHATSAPP_NUMBER_WA}?text=$encodedText"
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)).apply {
    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }

  try {
    context.startActivity(intent)
  } catch (_: Exception) {
    Toast.makeText(
      context,
      "Silakan hubungi WhatsApp Admin di ${FashionData.WHATSAPP_DISPLAY}",
      Toast.LENGTH_LONG
    ).show()
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BoutiqueTopBar(
  title: String = FashionData.STORE_NAME,
  subtitle: String? = FashionData.STORE_TAGLINE,
  showSearchAction: Boolean = true,
  onSearchClick: () -> Unit,
  onAdminTrigger: () -> Unit,
  canNavigateBack: Boolean = false,
  onBackClick: () -> Unit = {}
) {
  TopAppBar(
    title = {
      // Discreet long-press on store title opens the private admin login portal
      Column(
        modifier = Modifier
          .combinedClickable(
            onClick = {},
            onLongClick = onAdminTrigger
          )
          .testTag("topbar_brand_title")
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineLarge.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          )
        )
        if (subtitle != null) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          )
        }
      }
    },
    navigationIcon = {
      if (canNavigateBack) {
        IconButton(
          onClick = onBackClick,
          modifier = Modifier.testTag("back_button")
        ) {
          Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Kembali",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    },
    actions = {
      if (showSearchAction) {
        IconButton(
          onClick = onSearchClick,
          modifier = Modifier.testTag("topbar_search_button")
        ) {
          Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "Cari Baju di Katalog",
            tint = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    },
    colors = TopAppBarDefaults.topAppBarColors(
      containerColor = MaterialTheme.colorScheme.surface
    )
  )
}

@Composable
fun BoutiqueBottomNavigation(
  currentScreen: Screen,
  onNavigate: (Screen) -> Unit,
  modifier: Modifier = Modifier
) {
  NavigationBar(
    modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 8.dp
  ) {
    NavigationBarItem(
      selected = currentScreen is Screen.Home,
      onClick = { onNavigate(Screen.Home) },
      icon = {
        Icon(
          imageVector = if (currentScreen is Screen.Home) Icons.Filled.Home else Icons.Outlined.Home,
          contentDescription = "Beranda"
        )
      },
      label = { Text("Beranda") },
      modifier = Modifier.testTag("nav_home")
    )
    NavigationBarItem(
      selected = currentScreen is Screen.Catalog,
      onClick = { onNavigate(Screen.Catalog) },
      icon = {
        Icon(
          imageVector = if (currentScreen is Screen.Catalog) Icons.Filled.GridView else Icons.Outlined.GridView,
          contentDescription = "Katalog"
        )
      },
      label = { Text("Katalog") },
      modifier = Modifier.testTag("nav_catalog")
    )
  }
}

@Composable
fun SizeGuideDialog(
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    confirmButton = {
      Button(
        onClick = onDismiss,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        modifier = Modifier.testTag("close_size_guide_button")
      ) {
        Text("Mengerti")
      }
    },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Straighten,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Panduan Ukuran Busana Wanita",
          style = MaterialTheme.typography.titleLarge
        )
      }
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "Standar ukuran tubuh wanita Indonesia dalam sentimeter (cm):",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Size", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
          Text("LD (Dada)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.5f))
          Text("LP (Pinggang)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.5f))
          Text("Pinggul", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.5f))
        }

        Spacer(modifier = Modifier.height(6.dp))

        FashionData.sizeGuideList.forEachIndexed { index, item ->
          val bg = if (index % 2 == 0) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(bg, RoundedCornerShape(4.dp))
              .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(item.size, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(item.bust, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
            Text(item.waist, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
            Text(item.hip, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.5f))
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Card(
          shape = RoundedCornerShape(8.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
          Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Tips: Bila ukuran dada Anda berada di antara 2 ukuran, pilihlah ukuran yang lebih besar untuk kenyamanan pergerakan.",
              style = MaterialTheme.typography.bodySmall,
              fontSize = 11.sp
            )
          }
        }
      }
    }
  )
}
