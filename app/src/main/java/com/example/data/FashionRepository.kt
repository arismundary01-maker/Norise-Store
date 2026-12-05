package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.Product
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FashionRepository(
  private val db: FirebaseFirestore?,
  private val authProvider: () -> FirebaseAuth? = { Firebase.auth }
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private companion object {
    const val ADMIN_PIN = "adfasamdy2026"
    const val PRODUCTS_COLLECTION = "products"
    const val USERS_COLLECTION = "users"
  }

  // Used strictly when db == null (local JVM unit tests without Firestore runtime)
  private val inMemoryProducts = MutableStateFlow<List<Product>>(emptyList())

  private fun requireUserId(): String {
    return authProvider()?.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("Admin harus masuk dengan Google sebelum menulis ke Firestore.")
  }

  fun verifyAdminPin(pin: String): Boolean {
    return pin.trim() == ADMIN_PIN
  }

  fun observeProducts(): Flow<List<Product>> {
    val firestore = db ?: return inMemoryProducts.map { list -> list.filter { it.uploadedByAdmin } }
    return firestore.collection(PRODUCTS_COLLECTION)
      .snapshots()
      .map { snapshot ->
        snapshot.toObjects(
          Product::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        ).filter { it.uploadedByAdmin }
      }
      .catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
          .filterIsInstance<FirebaseFirestoreException>()
          .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null) {
          handleFirestoreError(exceptionToLog, OperationType.LIST, PRODUCTS_COLLECTION)
        }
        throw error
      }
  }

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    val firestore = db
    if (firestore == null || userId.isBlank()) {
      emit(null)
      return@flow
    }
    val docPath = "$USERS_COLLECTION/$userId"
    emitAll(
      firestore.collection(USERS_COLLECTION).document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else null
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && authProvider()?.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, docPath)
          }
          throw error
        }
    )
  }

  suspend fun saveUserProfile(
    displayName: String,
    email: String,
    role: String = "admin"
  ): Result<Unit> {
    val firestore = db ?: return Result.success(Unit)
    var docPath = USERS_COLLECTION
    return try {
      val uid = requireUserId()
      docPath = "$USERS_COLLECTION/$uid"
      val docRef = firestore.collection(USERS_COLLECTION).document(uid)
      val existing = docRef.get().await()
      val safeName = displayName.trim().ifBlank { "Admin Norise" }.take(80)
      val safeEmail = email.trim().take(120)
      val safeRole = if (role == "admin" || role == "customer") role else "admin"

      if (existing.exists()) {
        docRef.update(
          mapOf(
            "displayName" to safeName,
            "email" to safeEmail,
            "role" to safeRole,
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "uid" to uid,
            "displayName" to safeName,
            "email" to safeEmail,
            "role" to safeRole,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun uploadProduct(product: Product): Result<String> {
    val rawId = if (product.id.isNotBlank() && !product.id.startsWith("preset_")) {
      product.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    } else {
      "prod_${System.currentTimeMillis()}"
    }
    val productId = rawId.take(64).ifBlank { "prod_${System.currentTimeMillis()}" }

    val firestore = db
    if (firestore == null) {
      val cleanProduct = product.copy(id = productId, uploadedByAdmin = true)
      inMemoryProducts.value = listOf(cleanProduct) + inMemoryProducts.value.filter { it.id != productId }
      return Result.success(productId)
    }

    var docPath = "$PRODUCTS_COLLECTION/$productId"
    return try {
      val uid = requireUserId()
      val safeName = product.name.trim().take(120)
      val safeBrand = product.brand.trim().ifBlank { FashionData.STORE_TAGLINE }.take(80)
      val safeCategory = product.category.trim().ifBlank { "Dress & Gaun" }.take(50)
      val safePrice = product.price
      val safeOriginalPrice = maxOf(product.originalPrice, safePrice)
      val safeDiscount = product.discountPercent.coerceIn(0, 99)
      val safeMaterial = product.material.trim().take(200)
      val safeDescription = product.description.trim().take(1000)
      val safeImageUrl = product.imageUrl.trim().take(500)

      require(safeName.length >= 2) { "Nama busana minimal 2 karakter" }
      require(safeBrand.length >= 2) { "Nama brand minimal 2 karakter" }
      require(safeCategory.length >= 2) { "Kategori minimal 2 karakter" }
      require(safePrice > 0L) { "Harga busana harus lebih dari 0" }

      val docRef = firestore.collection(PRODUCTS_COLLECTION).document(productId)
      docPath = docRef.path

      // Note: Do NOT include "id" in payload because Product uses @DocumentId
      val payload = mapOf(
        "userId" to uid,
        "name" to safeName,
        "brand" to safeBrand,
        "category" to safeCategory,
        "price" to safePrice,
        "originalPrice" to safeOriginalPrice,
        "discountPercent" to safeDiscount,
        "material" to safeMaterial,
        "description" to safeDescription,
        "imageUrl" to safeImageUrl,
        "careGuide" to product.careGuide.trim().take(500),
        "fitGuide" to product.fitGuide.trim().take(500),
        "sizes" to product.sizes.take(10),
        "tags" to product.tags.take(10),
        "colors" to product.colors.take(10).map { mapOf("name" to it.name, "hexCode" to it.hexCode) },
        "bestSeller" to product.bestSeller,
        "newArrival" to product.newArrival,
        "rating" to product.rating,
        "reviewCount" to product.reviewCount,
        "soldCount" to product.soldCount,
        "uploadedByAdmin" to true,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
      )

      docRef.set(payload).await()
      Result.success(productId)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteProduct(productId: String): Result<Unit> {
    val firestore = db
    if (firestore == null) {
      inMemoryProducts.value = inMemoryProducts.value.filter { it.id != productId }
      return Result.success(Unit)
    }

    var docPath = "$PRODUCTS_COLLECTION/$productId"
    return try {
      requireUserId()
      require(productId.isNotBlank()) { "ID produk tidak valid" }
      val docRef = firestore.collection(PRODUCTS_COLLECTION).document(productId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
