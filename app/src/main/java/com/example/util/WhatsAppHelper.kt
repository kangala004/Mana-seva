package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.Booking
import com.example.data.ServiceCategory
import java.text.NumberFormat
import java.util.Locale

object WhatsAppHelper {

    fun formatInr(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
        return "₹${formatter.format(amount)}"
    }

    fun buildAlertMessage(booking: Booking): String {
        val category = booking.categoryEnum()
        return when (category) {
            ServiceCategory.DRIVERS -> buildString {
                appendLine("🙏 *Namaskaram ${booking.providerName} garu!*")
                appendLine("*Mana Seva Driver Booking Alert*")
                appendLine("━━━━━━━━━━━━━━━")
                appendLine("🚗 Service: *${booking.subService}*")
                appendLine("📍 Area: *${booking.area}*")
                appendLine("🛫 From: ${booking.fromPlace}")
                appendLine("🛬 To: ${booking.toPlace}")
                appendLine("📅 Date: *${booking.bookingDate}*")
                appendLine("⏱️ Days: *${booking.days} Day(s)*")
                appendLine("💵 Daily Price: ${formatInr(booking.unitPrice)}/day")
                appendLine("💰 Total Amount: *${formatInr(booking.totalPrice)}*")
                appendLine("👤 Customer: ${booking.customerName}")
                if (booking.notes.isNotBlank()) {
                    appendLine("📝 Note: ${booking.notes}")
                }
                if (booking.id.isNotBlank()) {
                    appendLine("🆔 Booking ID: #${booking.id.takeLast(6).uppercase()}")
                }
                append("Please confirm availability. Thank you!")
            }

            ServiceCategory.LABOURERS -> buildString {
                appendLine("🙏 *Namaskaram ${booking.providerName}!*")
                appendLine("*Mana Seva Labour Team Booking Alert*")
                appendLine("━━━━━━━━━━━━━━━")
                appendLine("🛠️ Work Type: *${booking.subService}*")
                appendLine("📍 Area: *${booking.area}*")
                appendLine("👷 Entha Mandi: *${booking.peopleCount} Person(s)*")
                appendLine("📅 Enni Rojulu: *${booking.days} Day(s)*")
                appendLine("🗓️ Start Date: *${booking.bookingDate}*")
                appendLine("💵 Rate: ${formatInr(booking.unitPrice)} / person / day")
                appendLine("💰 Total Estimate: *${formatInr(booking.totalPrice)}*")
                appendLine("👤 Customer: ${booking.customerName}")
                if (booking.notes.isNotBlank()) {
                    appendLine("📌 Location/Note: ${booking.notes}")
                }
                if (booking.id.isNotBlank()) {
                    appendLine("🆔 Booking ID: #${booking.id.takeLast(6).uppercase()}")
                }
                append("Please confirm team reporting time. Thank you!")
            }

            ServiceCategory.AYYAGARU -> buildString {
                appendLine("🙏 *Namaskaram ${booking.providerName} garu!*")
                appendLine("*Mana Seva Ayyagaru / Purohit Booking Alert*")
                appendLine("━━━━━━━━━━━━━━━")
                appendLine("🪔 Pooja / Ritual: *${booking.subService}*")
                appendLine("📅 Date: *${booking.bookingDate}*")
                appendLine("📍 Area: *${booking.area}*")
                appendLine("💰 Dakshina / Fee: *${formatInr(booking.totalPrice)}*")
                appendLine("👤 Devotee: ${booking.customerName}")
                if (booking.notes.isNotBlank()) {
                    appendLine("🏠 Venue / Notes: ${booking.notes}")
                }
                if (booking.id.isNotBlank()) {
                    appendLine("🆔 Booking ID: #${booking.id.takeLast(6).uppercase()}")
                }
                append("Subhamastu! Please confirm Muhurtam availability.")
            }

            ServiceCategory.ELECTRICIANS -> buildString {
                appendLine("🙏 *Namaskaram ${booking.providerName} garu!*")
                appendLine("*Mana Seva Electrician Service Alert*")
                appendLine("━━━━━━━━━━━━━━━")
                appendLine("⚡ Service: *${booking.subService}*")
                appendLine("📍 Area: *${booking.area}*")
                appendLine("📅 Date: *${booking.bookingDate}*")
                appendLine("💰 Visit Charge: *${formatInr(booking.totalPrice)}*")
                appendLine("👤 Customer: ${booking.customerName}")
                if (booking.notes.isNotBlank()) {
                    appendLine("📝 Issue Note: ${booking.notes}")
                }
                if (booking.id.isNotBlank()) {
                    appendLine("🆔 Booking ID: #${booking.id.takeLast(6).uppercase()}")
                }
                append("Please confirm inspection time. Thank you!")
            }

            ServiceCategory.CONSTRUCTION -> buildString {
                appendLine("🙏 *Namaskaram ${booking.providerName} garu!*")
                appendLine("*Mana Seva Construction & Labour Booking Alert*")
                appendLine("━━━━━━━━━━━━━━━")
                appendLine("🏗️ Service: *${booking.subService}*")
                appendLine("📍 Area: *${booking.area}*")
                appendLine("📅 Start Date: *${booking.bookingDate}*")
                appendLine("💰 Total Estimate: *${formatInr(booking.totalPrice)}*")
                appendLine("👤 Customer: ${booking.customerName}")
                if (booking.notes.isNotBlank()) {
                    appendLine("📝 Site Note: ${booking.notes}")
                }
                if (booking.id.isNotBlank()) {
                    appendLine("🆔 Booking ID: #${booking.id.takeLast(6).uppercase()}")
                }
                append("Please confirm site reporting. Thank you!")
            }
        }
    }

    fun launchWhatsApp(context: Context, phone: String, message: String): Boolean {
        val cleanDigits = phone.filter { it.isDigit() }
        val url = "https://wa.me/$cleanDigits?text=${Uri.encode(message)}"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun copyToClipboard(context: Context, message: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Mana Seva WhatsApp Alert", message))
    }
}
