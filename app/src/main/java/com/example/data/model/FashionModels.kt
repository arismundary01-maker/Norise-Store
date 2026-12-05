package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ColorOption(
  val name: String = "",
  val hexCode: Long = 0xFF9E3A59L
)

data class SizeGuideItem(
  val size: String = "",
  val bust: String = "",
  val waist: String = "",
  val hip: String = "",
  val length: String = ""
)

data class ReviewItem(
  val reviewerName: String = "",
  val rating: Int = 5,
  val date: String = "",
  val size: String = "",
  val color: String = "",
  val comment: String = "",
  val verified: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class Product(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val brand: String = "Elegan Women by NORANISA",
  val category: String = "Dress & Gaun",
  val price: Long = 0L,
  val originalPrice: Long = 0L,
  val discountPercent: Int = 0,
  val rating: Double = 5.0,
  val reviewCount: Int = 0,
  val soldCount: Int = 0,
  val description: String = "",
  val material: String = "",
  val careGuide: String = "",
  val fitGuide: String = "",
  val imageUrl: String = "",
  val colors: List<ColorOption> = emptyList(),
  val sizes: List<String> = emptyList(),
  val tags: List<String> = emptyList(),
  val bestSeller: Boolean = false,
  val newArrival: Boolean = false,
  val uploadedByAdmin: Boolean = true,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val uid: String = "",
  val displayName: String = "",
  val email: String = "",
  val role: String = "admin",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CategorySummary(
  val name: String,
  val description: String,
  val itemCount: Int
)

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>
  data class Success<T>(val data: T) : UiState<T>
  data class Error(val message: String) : UiState<Nothing>
}
