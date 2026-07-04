package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ProductCatalog
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Shree Collection", appName)
  }

  @Test
  fun `verify product catalog size`() {
    val catalogSize = ProductCatalog.items.size
    assertEquals(8, catalogSize)
  }

  @Test
  fun `verify categories are present`() {
    val categories = ProductCatalog.items.map { it.category }.distinct()
    assertEquals(2, categories.size)
    assert(categories.contains("Kurtis"))
    assert(categories.contains("Sarees"))
  }
}
