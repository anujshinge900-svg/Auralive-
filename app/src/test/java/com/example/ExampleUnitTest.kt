package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testAudienceEnginePersonasNotEmpty() {
    val persona = com.example.data.ai.AiAudienceEngine.getRandomPersona()
    assertNotNull(persona.username)
    assertNotNull(persona.displayName)
  }

  @Test
  fun testGiftsAvailable() {
    val gifts = com.example.data.model.GiftItem.ALL
    assertEquals(5, gifts.size)
  }

  @Test
  fun testPaymentUpiConfigured() {
    assertEquals("9137427970@fam", com.example.data.repository.AuraLiveRepository.PAYMENT_UPI_ID)
  }
}
