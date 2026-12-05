package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.FashionData
import com.example.data.model.Product
import com.example.ui.FashionViewModel
import com.example.ui.components.SizeGuideDialog
import com.example.ui.components.formatRupiah
import com.example.ui.components.openWhatsAppOrder
import com.example.ui.theme.CoralRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.GoldAccent

@Composable
fun ProductDetailScreen(
  product: Product,
  viewModel: FashionViewModel,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  val selectedColor by viewModel.selectedColor.collectAsState()
  val selectedSize by viewModel.selectedSize.collectAsState()
  val showSizeGuide by viewModel.showSizeGuideDialog.collectAsState()

  val activeColorName = selectedColor?.name ?: product.colors.firstOrNull()?.name ?: "Sesuai Foto"
  val activeSize = selectedSize.ifBlank { product.sizes.firstOrNull() ?: "All Size" }

  Scaffold(
    bottomBar = {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars),
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.surface
      ) {
        Button(
          onClick = {
            openWhatsAppOrder(
              context = context,
              product = product,
              selectedColor = activeColorName,
              selectedSize = activeSize
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(52.dp)
            .testTag("detail_order_whatsapp_button"),
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldGreen,
            contentColor = Color.White
          )
        ) {
          Icon(
            imageVector = Icons.Filled.Chat,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Pesan Sekarang via WhatsApp",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
          )
        }
      }
    }
  ) { innerPadding ->
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
    ) {
      // 1. Image Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(380.dp)
          .background(MaterialTheme.colorScheme.surfaceVariant)
      ) {
        AsyncImage(
          model = product.imageUrl,
          contentDescription = product.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(
              Brush.verticalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent)
              )
            )
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.Start,
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(
            onClick = onBack,
            modifier = Modifier
              .size(48.dp)
              .background(Color.White.copy(alpha = 0.85f), CircleShape)
              .testTag("detail_back_button")
          ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.Black)
          }
        }

        if (product.tags.isNotEmpty()) {
          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            product.tags.forEach { tag ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.65f)
              ) {
                Text(
                  text = tag,
                  style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }

      // 2. Product Information
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp)
      ) {
        Text(
          text = product.brand,
          style = MaterialTheme.typography.titleMedium.copy(
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          )
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = product.name,
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold
          )
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = formatRupiah(product.price),
            style = MaterialTheme.typography.displayMedium.copy(
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold
            )
          )
          if (product.originalPrice > product.price) {
            Text(
              text = formatRupiah(product.originalPrice),
              style = MaterialTheme.typography.titleMedium.copy(
                textDecoration = TextDecoration.LineThrough,
                color = Color.Gray
              )
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CoralRed.copy(alpha = 0.15f)
            ) {
              Text(
                text = "Hemat ${product.discountPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(
                  color = CoralRed,
                  fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "${product.rating}",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
          Text(
            text = " • Kategori: ${product.category}",
            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
          )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

        if (product.colors.isNotEmpty()) {
          Text(
            text = "Pilihan Warna: $activeColorName",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            product.colors.forEach { colorOpt ->
              val isColorSelected = activeColorName == colorOpt.name
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                  .clickable { viewModel.setColor(colorOpt) }
                  .testTag("color_option_${colorOpt.name}")
              ) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color(colorOpt.hexCode))
                    .border(
                      width = if (isColorSelected) 3.dp else 1.dp,
                      color = if (isColorSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                      shape = CircleShape
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  if (isColorSelected) {
                    Icon(
                      Icons.Default.Check,
                      contentDescription = null,
                      tint = if (colorOpt.hexCode > 0xFF888888L) Color.Black else Color.White,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = colorOpt.name,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (isColorSelected) FontWeight.Bold else FontWeight.Normal
                  )
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
        }

        if (product.sizes.isNotEmpty()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Pilih Ukuran (Size)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            TextButton(
              onClick = { viewModel.toggleSizeGuide(true) },
              contentPadding = PaddingValues(0.dp),
              modifier = Modifier.testTag("open_size_guide_link")
            ) {
              Icon(Icons.Outlined.Straighten, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Panduan Ukuran (cm)",
                style = MaterialTheme.typography.bodySmall.copy(
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            product.sizes.forEach { size ->
              val isSizeSelected = activeSize == size
              FilterChip(
                selected = isSizeSelected,
                onClick = { viewModel.setSize(size) },
                label = {
                  Text(
                    text = size,
                    fontWeight = if (isSizeSelected) FontWeight.Bold else FontWeight.Normal
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("size_chip_$size")
              )
            }
          }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        Text(
          text = "Deskripsi & Detail Bahan",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = product.description,
          style = MaterialTheme.typography.bodyMedium.copy(
            lineHeight = 22.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row {
              Text("• Bahan: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
              Text(product.material.ifBlank { "-" }, style = MaterialTheme.typography.bodySmall)
            }
            if (product.fitGuide.isNotBlank()) {
              Row {
                Text("• Potongan: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text(product.fitGuide, style = MaterialTheme.typography.bodySmall)
              }
            }
            if (product.careGuide.isNotBlank()) {
              Row {
                Text("• Perawatan: ", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text(product.careGuide, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = "Ulasan Pelanggan (${FashionData.sampleReviews.size})",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(10.dp))

        FashionData.sampleReviews.forEach { review ->
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = review.reviewerName.take(1),
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                      style = MaterialTheme.typography.labelSmall
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Column {
                    Text(review.reviewerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    Text("Varian: ${review.color}, Size ${review.size}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                  }
                }
                Text(review.date, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
              }
              Spacer(modifier = Modifier.height(6.dp))
              Row {
                repeat(review.rating) {
                  Icon(Icons.Filled.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(review.comment, style = MaterialTheme.typography.bodySmall)
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  if (showSizeGuide) {
    SizeGuideDialog(onDismiss = { viewModel.toggleSizeGuide(false) })
  }
}
