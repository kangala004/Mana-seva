package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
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
    assertEquals("Mana Seva", appName)
  }

  @Test
  fun `verify WhatsApp alert formatting for all 3 categories`() {
    val driverBooking = com.example.data.Booking(
      id = "drv123456",
      category = com.example.data.ServiceCategory.DRIVERS.code,
      subService = "Car Driver",
      area = "Kothagudem",
      providerName = "Ramesh Goud",
      providerPhone = "919848011223",
      fromPlace = "Kothagudem Bus Stand",
      toPlace = "Bhadrachalam Temple",
      bookingDate = "05 Dec 2026",
      days = 2,
      peopleCount = 1,
      unitPrice = 800,
      totalPrice = 1600,
      customerName = "Srinivas"
    )
    val driverMsg = com.example.util.WhatsAppHelper.buildAlertMessage(driverBooking)
    org.junit.Assert.assertTrue(driverMsg.contains("Kothagudem Bus Stand"))
    org.junit.Assert.assertTrue(driverMsg.contains("Bhadrachalam Temple"))

    val labourBooking = com.example.data.Booking(
      id = "lab123456",
      category = com.example.data.ServiceCategory.LABOURERS.code,
      subService = "Construction Labour",
      area = "Paloncha",
      providerName = "Sri Sai Civil Mestri Team",
      providerPhone = "919848022331",
      bookingDate = "06 Dec 2026",
      days = 3,
      peopleCount = 5,
      unitPrice = 650,
      totalPrice = 9750,
      customerName = "Srinivas"
    )
    val labourMsg = com.example.util.WhatsAppHelper.buildAlertMessage(labourBooking)
    org.junit.Assert.assertTrue(labourMsg.contains("5 Person(s)"))
    org.junit.Assert.assertTrue(labourMsg.contains("3 Day(s)"))
    org.junit.Assert.assertTrue(labourMsg.contains("9,750"))

    val ayyagaruBooking = com.example.data.Booking(
      id = "ayy123456",
      category = com.example.data.ServiceCategory.AYYAGARU.code,
      subService = "Gruha Pravesam",
      area = "Bhadrachalam",
      providerName = "Sri Venkateswara Sharma",
      providerPhone = "919848033441",
      bookingDate = "09 Dec 2026",
      days = 1,
      peopleCount = 1,
      unitPrice = 3500,
      totalPrice = 3500,
      customerName = "Srinivas"
    )
    val ayyagaruMsg = com.example.util.WhatsAppHelper.buildAlertMessage(ayyagaruBooking)
    org.junit.Assert.assertTrue(ayyagaruMsg.contains("Gruha Pravesam"))
    org.junit.Assert.assertTrue(ayyagaruMsg.contains("Bhadrachalam"))
  }
}
