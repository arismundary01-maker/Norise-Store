package com.example

import com.example.data.FashionData
import com.example.data.FashionRepository
import com.example.data.model.Product
import com.example.ui.FashionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FashionRepositoryTest {

  private val testDispatcher = StandardTestDispatcher()
  private lateinit var repository: FashionRepository

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    repository = FashionRepository(db = null, authProvider = { null })
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun testInitialDataIsCleanPerUserRequest() = runTest {
    val products = repository.observeProducts().first()
    assertTrue(products.isEmpty())
    assertTrue(FashionData.sampleProducts.isEmpty())
  }

  @Test
  fun testAdminPinVerificationStrict() {
    assertTrue(repository.verifyAdminPin("adfasamdy2026"))
    assertFalse(repository.verifyAdminPin("norise2026"))
    assertFalse(repository.verifyAdminPin("admin"))
    assertFalse(repository.verifyAdminPin("admin123"))
    assertFalse(repository.verifyAdminPin(""))
  }

  @Test
  fun testWhatsAppAdminNumberIsConfigured() {
    assertEquals("085754976014", FashionData.WHATSAPP_DISPLAY)
    assertEquals("6285754976014", FashionData.WHATSAPP_NUMBER_WA)
  }

  @Test
  fun testAdminUploadDeleteAndCategoryCounts() = runTest {
    val viewModel = FashionViewModel(repository)

    val dress = Product(
      id = "test_dress_01",
      name = "Gaun Pesta Silk NORANISA",
      brand = "Elegan Women by NORANISA",
      category = "Dress & Gaun",
      material = "Sutera Silk Satin",
      price = 450000L,
      originalPrice = 450000L,
      uploadedByAdmin = true
    )
    val blouse = Product(
      id = "test_blouse_01",
      name = "Blus Organza NORANISA",
      brand = "Elegan Women by NORANISA",
      category = "Blus & Kemeja",
      material = "Organza Silk",
      price = 250000L,
      originalPrice = 250000L,
      uploadedByAdmin = true
    )

    val uploadResult1 = repository.uploadProduct(dress)
    val uploadResult2 = repository.uploadProduct(blouse)
    assertTrue(uploadResult1.isSuccess)
    assertTrue(uploadResult2.isSuccess)

    val currentProducts = repository.observeProducts().first()
    assertEquals(2, currentProducts.size)
    assertTrue(currentProducts.all { it.uploadedByAdmin })

    advanceUntilIdle()
    val dressCount = currentProducts.count { it.category == "Dress & Gaun" }
    val blouseCount = currentProducts.count { it.category == "Blus & Kemeja" }
    assertEquals(1, dressCount)
    assertEquals(1, blouseCount)

    val deleteResult = repository.deleteProduct("test_dress_01")
    assertTrue(deleteResult.isSuccess)
    val afterDelete = repository.observeProducts().first()
    assertEquals(1, afterDelete.size)
    assertEquals("test_blouse_01", afterDelete[0].id)
    assertFalse(viewModel.isAdminPinVerified.value)
  }
}
