package com.mediroute.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.max
import kotlin.math.roundToInt

// ============================================================================
// 1. DATA MODELS & DOMAIN ENTITIES
// ============================================================================

data class Market(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Pharmacy(
    val id: String = UUID.randomUUID().toString(),
    val marketId: String,
    val name: String,
    val ownerName: String = "", // Optional: omitted cleanly if blank
    val mobileNumber: String = "", // Blank -> Pending; Non-blank -> Number Collected
    val createdAt: Long = System.currentTimeMillis()
) {
    val isNumberCollected: Boolean
        get() = mobileNumber.trim().isNotEmpty()
}

/**
 * Unified Daily Work Entry:
 * Combines Worked Day Salary + Same-Day Travel Expense in a single entry.
 * Prevents duplicate dates and keeps Salary & Travel Allowance financially separate.
 */
data class DailyWorkEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String, // Format: YYYY-MM-DD (Unique key per working day)
    val salaryEarned: Double,
    val travelExpense: Double,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val combinedTotal: Double
        get() = salaryEarned + travelExpense
}

enum class PaymentCategory {
    SALARY,
    TRAVEL_ALLOWANCE
}

data class PaymentRecord(
    val id: String = UUID.randomUUID().toString(),
    val category: PaymentCategory,
    val date: String, // YYYY-MM-DD
    val amount: Double,
    val note: String = "",
    val isFullSettlement: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class AppSettings(
    val dailySalaryRate: Double = 500.0,
    val language: String = "EN", // "EN" or "BN"
    val isDarkMode: Boolean = true,
    val appLockEnabled: Boolean = false,
    val appLockPin: String = ""
)

data class MediRouteDatabase(
    val markets: List<Market> = emptyList(),
    val pharmacies: List<Pharmacy> = emptyList(),
    val workEntries: List<DailyWorkEntry> = emptyList(),
    val payments: List<PaymentRecord> = emptyList(),
    val settings: AppSettings = AppSettings()
)

// ============================================================================
// 2. COMPLETE BILINGUAL LOCALIZATION ENGINE (BANGLA & ENGLISH)
// ============================================================================

object Strings {
    fun get(lang: String, key: String): String {
        val isBn = lang == "BN"
        return when (key) {
            "app_name" -> if (isBn) "মেডিরুট" else "MediRoute"
            "app_tagline" -> if (isBn) "মেডিকেল রিপ্রেজেন্টেটিভ স্মার্ট ম্যানেজার" else "Smart MR Field & Finance Suite"
            // Navigation
            "nav_dashboard" -> if (isBn) "ড্যাশবোর্ড" else "Dashboard"
            "nav_markets" -> if (isBn) "মার্কেট" else "Markets"
            "nav_pharmacies" -> if (isBn) "ফার্মেসি" else "Pharmacies"
            "nav_salary" -> if (isBn) "বেতন ও ভ্রমণ" else "Salary & TA"
            "nav_settings" -> if (isBn) "সেটিংস" else "Settings"
            // Dashboard Stats
            "total_markets" -> if (isBn) "মোট মার্কেট" else "Total Markets"
            "total_pharmacies" -> if (isBn) "মোট ফার্মেসি" else "Total Pharmacies"
            "numbers_taken" -> if (isBn) "নম্বর সংগৃহীত" else "Numbers Taken"
            "pending_numbers" -> if (isBn) "বাকি নম্বর" else "Pending Numbers"
            "collection_progress" -> if (isBn) "নম্বর সংগ্রহের অগ্রগতি" else "Number Collection Progress"
            "market_progress" -> if (isBn) "মার্কেট ভিত্তিক অগ্রগতি" else "Market-wise Progress"
            "salary_due" -> if (isBn) "বকেয়া বেতন" else "Salary Due"
            "ta_due" -> if (isBn) "বকেয়া যাতায়াত ভাতা" else "Travel Allowance Due"
            "total_outstanding" -> if (isBn) "মোট পাওনা (বকেয়া)" else "Total Outstanding"
            "this_month_received" -> if (isBn) "চলতি মাসে প্রাপ্ত" else "This Month Received"
            "financial_overview" -> if (isBn) "আর্থিক সারসংক্ষেপ" else "Financial Overview"
            "recent_activity" -> if (isBn) "সাম্প্রতিক কার্যক্রম" else "Recent Activity"
            "recent_payments" -> if (isBn) "সাম্প্রতিক পেমেন্ট" else "Recent Payments"
            "monthly_summary" -> if (isBn) "মাসিক আর্থিক রিপোর্ট" else "Monthly Financial Summary"
            "empty_dashboard" -> if (isBn) "এখনও কোনো তথ্য যোগ করা হয়নি। মার্কেট বা কাজের হিসাব যোগ করে শুরু করুন!" else "No records yet. Add a market or log a worked day to see live analytics!"
            // Markets
            "add_market" -> if (isBn) "নতুন মার্কেট" else "Add Market"
            "edit_market" -> if (isBn) "মার্কেট সম্পাদনা" else "Edit Market"
            "market_name" -> if (isBn) "মার্কেটের নাম *" else "Market Name *"
            "market_desc" -> if (isBn) "বিবরণ (ঐচ্ছিক)" else "Description (Optional)"
            "search_markets" -> if (isBn) "মার্কেট খুঁজুন..." else "Search markets..."
            "duplicate_market_err" -> if (isBn) "এই নামের মার্কেট ইতিমধ্যে আছে!" else "A market with this name already exists!"
            "empty_market_name_err" -> if (isBn) "মার্কেটের নাম লিখুন" else "Please enter market name"
            "delete_market_confirm" -> if (isBn) "আপনি কি নিশ্চিত যে এই মার্কেটটি মুছে ফেলতে চান?" else "Delete this market and unlink its pharmacies?"
            "no_markets" -> if (isBn) "কোনো মার্কেট পাওয়া যায়নি" else "No markets added yet"
            // Pharmacies
            "add_pharmacy" -> if (isBn) "ফার্মেসি যোগ করুন" else "Add Pharmacy"
            "edit_pharmacy" -> if (isBn) "ফার্মেসি সম্পাদনা" else "Edit Pharmacy"
            "pharmacy_name" -> if (isBn) "ফার্মেসির নাম *" else "Pharmacy Name *"
            "owner_name" -> if (isBn) "মালিকের নাম (ঐচ্ছিক)" else "Owner Name (Optional)"
            "owner_label" -> if (isBn) "মালিক" else "Owner"
            "mobile_number" -> if (isBn) "মোবাইল নম্বর" else "Mobile Number"
            "select_market" -> if (isBn) "মার্কেট নির্বাচন করুন *" else "Select Market *"
            "status_collected" -> if (isBn) "নম্বর সংগৃহীত" else "Number Collected"
            "status_pending" -> if (isBn) "বাকি আছে" else "Pending"
            "quick_add_number" -> if (isBn) "দ্রুত নম্বর যোগ" else "Quick Add Number"
            "call_now" -> if (isBn) "কল করুন" else "Call"
            "filter_all" -> if (isBn) "সবগুলো" else "All"
            "search_pharmacies" -> if (isBn) "ফার্মেসি বা নম্বর খুঁজুন..." else "Search pharmacy, owner, phone..."
            "no_pharmacies" -> if (isBn) "কোনো ফার্মেসি পাওয়া যায়নি" else "No pharmacies found"
            "select_market_first" -> if (isBn) "প্রথমে একটি মার্কেট তৈরি করুন" else "Create a market first before adding pharmacies"
            // Salary & Daily Travel Expense
            "daily_work_entry" -> if (isBn) "দৈনিক কাজ ও যাতায়াত হিসাব" else "Daily Work & Travel Log"
            "select_date" -> if (isBn) "তারিখ নির্বাচন করুন" else "Select Date"
            "mark_worked" -> if (isBn) "কাজের দিন হিসেবে চিহ্নিত (Worked)" else "Marked as Worked Day"
            "daily_salary_card" -> if (isBn) "দৈনিক বেতন (Daily Salary)" else "Daily Salary"
            "daily_salary_rate" -> if (isBn) "দৈনিক বেতনের হার" else "Daily Salary Rate"
            "salary_earned_day" -> if (isBn) "আজকের অর্জিত বেতন" else "Salary Earned Today"
            "today_travel_card" -> if (isBn) "আজকের যাতায়াত খরচ" else "Today's Travel Expense"
            "travel_amount_input" -> if (isBn) "মোট যাতায়াত খরচ (৳)" else "Total Travel Expense (৳)"
            "combined_daily_summary" -> if (isBn) "দৈনিক সর্বমোট সারসংক্ষেপ (বেতন + যাতায়াত)" else "Combined Daily Summary (Salary + TA)"
            "combined_note" -> if (isBn) "* বেতন এবং যাতায়াত ভাতা আলাদা খাত হিসেবে সংরক্ষিত থাকে" else "* Summary only — Salary & Travel Allowance stay separate ledgers"
            "save_work_entry" -> if (isBn) "কাজের হিসাব সংরক্ষণ করুন" else "Save Daily Work Entry"
            "update_work_entry" -> if (isBn) "হিসাব আপডেট করুন" else "Update Work Entry"
            "duplicate_date_warning" -> if (isBn) "এই তারিখের হিসাব ইতিমধ্যে সংরক্ষিত আছে — নিচে সম্পাদনা করুন" else "Entry exists for this date — editing existing record"
            "worked_days_count" -> if (isBn) "মোট কাজের দিন" else "Total Worked Days"
            "weekly_summary" -> if (isBn) "সাপ্তাহিক রিপোর্ট (৭ দিন)" else "Weekly Summary (7 Days)"
            "monthly_report" -> if (isBn) "মাসিক রিপোর্ট" else "Monthly Summary"
            "previous_entries" -> if (isBn) "পূর্ববর্তী কাজের তালিকা" else "Previous Work Entries"
            // Payments
            "record_salary_payment" -> if (isBn) "বেতন গ্রহণ যোগ করুন" else "Record Salary Payment"
            "record_ta_payment" -> if (isBn) "যাতায়াত ভাতা গ্রহণ যোগ করুন" else "Record TA Reimbursement"
            "salary_payments_tab" -> if (isBn) "বেতন পেমেন্ট" else "Salary Payments"
            "ta_payments_tab" -> if (isBn) "যাতায়াত ভাতা ফেরত" else "TA Reimbursements"
            "payment_amount" -> if (isBn) "প্রাপ্ত টাকার পরিমাণ (৳) *" else "Amount Received (৳) *"
            "payment_note" -> if (isBn) "নোট / মন্তব্য (ঐচ্ছিক)" else "Note (Optional)"
            "full_payment" -> if (isBn) "সম্পূর্ণ পরিশোধ (Full)" else "Full Settlement"
            "partial_payment" -> if (isBn) "আংশিক পরিশোধ (Partial)" else "Partial Payment"
            "total_salary_earned" -> if (isBn) "মোট অর্জিত বেতন" else "Total Salary Earned"
            "total_ta_expense" -> if (isBn) "মোট যাতায়াত খরচ" else "Total Travel Expenses"
            "total_salary_received" -> if (isBn) "মোট প্রাপ্ত বেতন" else "Total Salary Received"
            "total_ta_received" -> if (isBn) "মোট প্রাপ্ত যাতায়াত ভাতা" else "Total TA Received"
            // Backup & Settings
            "copy_all_data" -> if (isBn) "সব তথ্য কপি করুন (ফরম্যাটেড)" else "Copy All Data (Formatted)"
            "share_backup" -> if (isBn) "ব্যাকআপ শেয়ার করুন" else "Share Backup"
            "restore_backup" -> if (isBn) "ব্যাকআপ থেকে পুনরুদ্ধার (Restore)" else "Restore from Backup"
            "paste_backup_hint" -> if (isBn) "এখানে ব্যাকআপ JSON কোড পেস্ট করুন..." else "Paste MediRoute JSON backup payload here..."
            "restore_confirm" -> if (isBn) "সতর্কতা: বর্তমান সব তথ্য মুছে ব্যাকআপের তথ্য প্রতিস্থাপন করা হবে। নিশ্চিত?" else "Warning: This will replace all current records with backup data. Continue?"
            "copied_toast" -> if (isBn) "ক্লিপবোর্ডে কপি করা হয়েছে!" else "Copied to clipboard!"
            "restore_success" -> if (isBn) "সফলভাবে ব্যাকআপ পুনরুদ্ধার হয়েছে!" else "Backup restored successfully!"
            "restore_invalid" -> if (isBn) "অকার্যকর ব্যাকআপ ফরম্যাট!" else "Invalid backup data format!"
            "app_lock" -> if (isBn) "অ্যাপ লক (PIN নিরাপত্তা)" else "App Lock (PIN Security)"
            "enable_app_lock" -> if (isBn) "অ্যাপ লক চালু করুন" else "Enable App Lock"
            "set_pin" -> if (isBn) "৪-৬ সংখ্যার PIN সেট করুন" else "Set 4-6 Digit PIN"
            "confirm_pin" -> if (isBn) "PIN নিশ্চিত করুন" else "Confirm PIN"
            "change_pin" -> if (isBn) "PIN পরিবর্তন করুন" else "Change PIN"
            "enter_pin_unlock" -> if (isBn) "মেডিরুট আনলক করতে PIN দিন" else "Enter PIN to Unlock MediRoute"
            "wrong_pin" -> if (isBn) "ভুল PIN! আবার চেষ্টা করুন" else "Incorrect PIN! Try again"
            "language" -> if (isBn) "ভাষা (Language)" else "Language"
            "theme_mode" -> if (isBn) "ডার্ক মোড (Dark Theme)" else "Dark Mode"
            "save" -> if (isBn) "সংরক্ষণ করুন" else "Save"
            "cancel" -> if (isBn) "বাতিল" else "Cancel"
            "delete" -> if (isBn) "মুছে ফেলুন" else "Delete"
            "edit" -> if (isBn) "সম্পাদনা" else "Edit"
            "confirm" -> if (isBn) "নিশ্চিত করুন" else "Confirm"
            else -> key
        }
    }
}

// ============================================================================
// 3. LOCAL STORAGE & BACKUP SERIALIZATION ENGINE (OFFLINE-FIRST)
// ============================================================================

class MediRouteRepository(context: Context) {
    private val prefs = context.getSharedPreferences("mediroute_local_db_v1", Context.MODE_PRIVATE)
    private val dbKey = "mediroute_master_json"

    fun loadDatabase(): MediRouteDatabase {
        return try {
            val raw = prefs.getString(dbKey, null) ?: return MediRouteDatabase()
            parseJsonToDatabase(raw)
        } catch (e: Exception) {
            e.printStackTrace()
            MediRouteDatabase()
        }
    }

    fun saveDatabase(db: MediRouteDatabase): Boolean {
        return try {
            val json = serializeDatabaseToJson(db)
            prefs.edit().putString(dbKey, json).commit()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun serializeDatabaseToJson(db: MediRouteDatabase): String {
        val root = JSONObject()
        root.put("app", "MediRoute")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        // Settings
        val settingsObj = JSONObject().apply {
            put("dailySalaryRate", db.settings.dailySalaryRate)
            put("language", db.settings.language)
            put("isDarkMode", db.settings.isDarkMode)
            put("appLockEnabled", db.settings.appLockEnabled)
            put("appLockPin", db.settings.appLockPin)
        }
        root.put("settings", settingsObj)

        // Markets
        val marketsArr = JSONArray()
        db.markets.forEach { m ->
            marketsArr.put(JSONObject().apply {
                put("id", m.id)
                put("name", m.name)
                put("description", m.description)
                put("createdAt", m.createdAt)
            })
        }
        root.put("markets", marketsArr)

        // Pharmacies
        val pharmaciesArr = JSONArray()
        db.pharmacies.forEach { p ->
            pharmaciesArr.put(JSONObject().apply {
                put("id", p.id)
                put("marketId", p.marketId)
                put("name", p.name)
                put("ownerName", p.ownerName)
                put("mobileNumber", p.mobileNumber)
                put("createdAt", p.createdAt)
            })
        }
        root.put("pharmacies", pharmaciesArr)

        // Daily Work Entries (Salary + Travel Expense)
        val workArr = JSONArray()
        db.workEntries.forEach { w ->
            workArr.put(JSONObject().apply {
                put("id", w.id)
                put("date", w.date)
                put("salaryEarned", w.salaryEarned)
                put("travelExpense", w.travelExpense)
                put("note", w.note)
                put("updatedAt", w.updatedAt)
            })
        }
        root.put("workEntries", workArr)

        // Payments (Salary & TA)
        val paymentsArr = JSONArray()
        db.payments.forEach { pay ->
            paymentsArr.put(JSONObject().apply {
                put("id", pay.id)
                put("category", pay.category.name)
                put("date", pay.date)
                put("amount", pay.amount)
                put("note", pay.note)
                put("isFullSettlement", pay.isFullSettlement)
                put("createdAt", pay.createdAt)
            })
        }
        root.put("payments", paymentsArr)

        return root.toString(2)
    }

    fun parseJsonToDatabase(rawJson: String): MediRouteDatabase {
        val root = JSONObject(rawJson)
        if (root.optString("app") != "MediRoute") {
            throw IllegalArgumentException("Invalid MediRoute Backup Signature")
        }

        val sObj = root.optJSONObject("settings")
        val settings = if (sObj != null) {
            AppSettings(
                dailySalaryRate = sObj.optDouble("dailySalaryRate", 500.0),
                language = sObj.optString("language", "EN"),
                isDarkMode = sObj.optBoolean("isDarkMode", true),
                appLockEnabled = sObj.optBoolean("appLockEnabled", false),
                appLockPin = sObj.optString("appLockPin", "")
            )
        } else AppSettings()

        val markets = mutableListOf<Market>()
        val mArr = root.optJSONArray("markets") ?: JSONArray()
        for (i in 0 until mArr.length()) {
            val o = mArr.getJSONObject(i)
            markets.add(
                Market(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    description = o.optString("description", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val pharmacies = mutableListOf<Pharmacy>()
        val pArr = root.optJSONArray("pharmacies") ?: JSONArray()
        for (i in 0 until pArr.length()) {
            val o = pArr.getJSONObject(i)
            pharmacies.add(
                Pharmacy(
                    id = o.getString("id"),
                    marketId = o.getString("marketId"),
                    name = o.getString("name"),
                    ownerName = o.optString("ownerName", ""),
                    mobileNumber = o.optString("mobileNumber", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val workEntries = mutableListOf<DailyWorkEntry>()
        val wArr = root.optJSONArray("workEntries") ?: JSONArray()
        for (i in 0 until wArr.length()) {
            val o = wArr.getJSONObject(i)
            workEntries.add(
                DailyWorkEntry(
                    id = o.getString("id"),
                    date = o.getString("date"),
                    salaryEarned = o.getDouble("salaryEarned"),
                    travelExpense = o.getDouble("travelExpense"),
                    note = o.optString("note", ""),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            )
        }

        val payments = mutableListOf<PaymentRecord>()
        val payArr = root.optJSONArray("payments") ?: JSONArray()
        for (i in 0 until payArr.length()) {
            val o = payArr.getJSONObject(i)
            payments.add(
                PaymentRecord(
                    id = o.getString("id"),
                    category = PaymentCategory.valueOf(o.getString("category")),
                    date = o.getString("date"),
                    amount = o.getDouble("amount"),
                    note = o.optString("note", ""),
                    isFullSettlement = o.optBoolean("isFullSettlement", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        return MediRouteDatabase(
            markets = markets,
            pharmacies = pharmacies,
            workEntries = workEntries,
            payments = payments,
            settings = settings
        )
    }

    /**
     * Generates the exact required human-readable market-grouped directory text
     * plus complete financial ledger summary for Copy All Data.
     */
    fun generateFormattedCopyText(db: MediRouteDatabase): String {
        val sb = StringBuilder()
        sb.append("========================================\n")
        sb.append("MEDIROUTE — COMPLETE FIELD & FINANCE DATA\n")
        sb.append("========================================\n\n")

        if (db.markets.isEmpty()) {
            sb.append("No markets recorded.\n\n")
        } else {
            db.markets.forEach { market ->
                sb.append("MARKET: ${market.name}\n")
                if (market.description.isNotBlank()) {
                    sb.append("(${market.description})\n")
                }
                sb.append("\nফার্মেসি\n\n")
                val marketPharmacies = db.pharmacies.filter { it.marketId == market.id }
                if (marketPharmacies.isEmpty()) {
                    sb.append("   (কোনো ফার্মেসি নেই)\n\n")
                } else {
                    marketPharmacies.forEachIndexed { index, ph ->
                        sb.append("${index + 1}. ${ph.name}\n")
                        if (ph.ownerName.trim().isNotEmpty()) {
                            sb.append("   মালিক: ${ph.ownerName.trim()}\n")
                        }
                        val phoneText = if (ph.mobileNumber.trim().isNotEmpty()) ph.mobileNumber.trim() else "Pending"
                        sb.append("   মোবাইল: $phoneText\n\n")
                    }
                }
                sb.append("----------------------------------------\n\n")
            }
        }

        // Financial & Daily Work Summary
        val totalSalaryEarned = db.workEntries.sumOf { it.salaryEarned }
        val totalTravelExpense = db.workEntries.sumOf { it.travelExpense }
        val totalSalaryPaid = db.payments.filter { it.category == PaymentCategory.SALARY }.sumOf { it.amount }
        val totalTaPaid = db.payments.filter { it.category == PaymentCategory.TRAVEL_ALLOWANCE }.sumOf { it.amount }
        val salaryDue = max(0.0, totalSalaryEarned - totalSalaryPaid)
        val taDue = max(0.0, totalTravelExpense - totalTaPaid)

        sb.append("FINANCIAL LEDGER SUMMARY (BDT ৳)\n")
        sb.append("----------------------------------------\n")
        sb.append("Worked Days: ${db.workEntries.size}\n")
        sb.append("Total Salary Earned: ৳${formatMoney(totalSalaryEarned)}\n")
        sb.append("Total Salary Received: ৳${formatMoney(totalSalaryPaid)}\n")
        sb.append("Salary Due: ৳${formatMoney(salaryDue)}\n\n")
        sb.append("Total Travel Expenses: ৳${formatMoney(totalTravelExpense)}\n")
        sb.append("Total TA Received: ৳${formatMoney(totalTaPaid)}\n")
        sb.append("Travel Allowance Due: ৳${formatMoney(taDue)}\n\n")
        sb.append("TOTAL OUTSTANDING: ৳${formatMoney(salaryDue + taDue)}\n")
        sb.append("========================================\n\n")

        if (db.workEntries.isNotEmpty()) {
            sb.append("DAILY WORK & TRAVEL ENTRIES\n")
            db.workEntries.sortedByDescending { it.date }.forEach { w ->
                sb.append("• ${w.date} | Salary: ৳${formatMoney(w.salaryEarned)} | TA: ৳${formatMoney(w.travelExpense)} | Total: ৳${formatMoney(w.combinedTotal)}\n")
            }
            sb.append("\n")
        }

        if (db.payments.isNotEmpty()) {
            sb.append("PAYMENT & REIMBURSEMENT HISTORY\n")
            db.payments.sortedByDescending { it.date }.forEach { p ->
                val tag = if (p.category == PaymentCategory.SALARY) "SALARY" else "TRAVEL ALLOWANCE"
                val noteStr = if (p.note.isNotBlank()) " (${p.note})" else ""
                sb.append("• ${p.date} [$tag]: ৳${formatMoney(p.amount)}$noteStr\n")
            }
        }

        return sb.toString().trim()
    }
}

// ============================================================================
// 4. DESIGN SYSTEM: NEO-EMERALD, CYBER VIOLET & SUNSET CORAL PALETTE
// ============================================================================

val EmeraldPrimary = Color(0xFF00D084)
val EmeraldDeep = Color(0xFF00A368)
val CyberViolet = Color(0xFF7C4DFF)
val SunsetCoral = Color(0xFFFF5E7E)
val SolarAmber = Color(0xFFFFB020)
val ElectricCyan = Color(0xFF00B8D9)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFF002112),
    primaryContainer = Color(0xFF005232),
    onPrimaryContainer = Color(0xFF8FFFD0),
    secondary = CyberViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2B1C5C),
    onSecondaryContainer = Color(0xFFE3D7FF),
    tertiary = SunsetCoral,
    onTertiary = Color.White,
    background = Color(0xFF0B0F17),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF131A26),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1D2636),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF009E64),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6FFF0),
    onPrimaryContainer = Color(0xFF002918),
    secondary = Color(0xFF6534FF),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE7FF),
    onSecondaryContainer = Color(0xFF21005D),
    tertiary = Color(0xFFE6395E),
    onTertiary = Color.White,
    background = Color(0xFFF3F7F6),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE6EFEA),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun MediRouteTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colors,
        typography = Typography(
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            titleMedium = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
        ),
        content = content
    )
}

// ============================================================================
// 5. FORMATTING & DATE HELPERS
// ============================================================================

fun formatMoney(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        String.format(Locale.US, "%,.0f", amount)
    } else {
        String.format(Locale.US, "%,.2f", amount)
    }
}

fun todayDateString(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(Date())
}

fun currentMonthPrefix(): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
    return sdf.format(Date())
}

fun isWithinLast7Days(dateStr: String): Boolean {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateStr) ?: return false
        val diff = System.currentTimeMillis() - date.time
        diff in 0..(7L * 24 * 60 * 60 * 1000)
    } catch (e: Exception) {
        false
    }
}

fun getLast7Dates(): List<String> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    val list = mutableListOf<String>()
    for (i in 0 until 7) {
        list.add(sdf.format(cal.time))
        cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return list
}

fun formatPrettyDate(dateStr: String): String {
    return try {
        val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val outFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.US)
        val d = inFmt.parse(dateStr)
        if (d != null) outFmt.format(d) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

// ============================================================================
// 6. MAIN ACTIVITY & ROOT STATE CONTROLLER
// ============================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = MediRouteRepository(this)
        setContent {
            var db by remember { mutableStateOf(repository.loadDatabase()) }
            var isUnlocked by remember { mutableStateOf(!db.settings.appLockEnabled) }
            val snackbarHostState = remember { SnackbarHostState() }

            fun commitDatabase(updated: MediRouteDatabase) {
                db = updated
                repository.saveDatabase(updated)
            }

            MediRouteTheme(darkTheme = db.settings.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (db.settings.appLockEnabled && !isUnlocked && db.settings.appLockPin.length in 4..6) {
                        AppLockScreen(
                            expectedPin = db.settings.appLockPin,
                            lang = db.settings.language,
                            onUnlocked = { isUnlocked = true }
                        )
                    } else {
                        MediRouteMainScaffold(
                            db = db,
                            repository = repository,
                            snackbarHostState = snackbarHostState,
                            onUpdateDb = { commitDatabase(it) }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 7. APP LOCK SECURITY SCREEN (4-6 DIGIT PIN)
// ============================================================================

@Composable
fun AppLockScreen(
    expectedPin: String,
    lang: String,
    onUnlocked: () -> Unit
) {
    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    fun handleDigit(digit: String) {
        if (enteredPin.length < 6) {
            isError = false
            enteredPin += digit
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (enteredPin == expectedPin) {
                onUnlocked()
            } else if (enteredPin.length == expectedPin.length) {
                isError = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                enteredPin = ""
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF090D16), Color(0xFF131D2E), Color(0xFF090D16))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(listOf(EmeraldPrimary, CyberViolet))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = Strings.get(lang, "app_name"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isError) Strings.get(lang, "wrong_pin") else Strings.get(lang, "enter_pin_unlock"),
                    color = if (isError) SunsetCoral else Color(0xFF94A3B8),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // PIN Dots Indicator
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(expectedPin.length) { index ->
                    val filled = index < enteredPin.length
                    val dotScale by animateFloatAsState(if (filled) 1.25f else 1f, label = "dot")
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .scale(dotScale)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isError -> SunsetCoral
                                    filled -> EmeraldPrimary
                                    else -> Color(0xFF334155)
                                }
                            )
                    )
                }
            }

            // Custom Gen-Z Numeric Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "⌫")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                keys.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { key ->
                            Surface(
                                onClick = {
                                    when (key) {
                                        "C" -> {
                                            enteredPin = ""
                                            isError = false
                                        }
                                        "⌫" -> {
                                            if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1)
                                        }
                                        else -> handleDigit(key)
                                    }
                                },
                                shape = CircleShape,
                                color = Color(0xFF1A2333),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = key,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (key == "C") SunsetCoral else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 8. MAIN NAVIGATION SCAFFOLD (5 CORE SECTIONS)
// ============================================================================

enum class MainTab(val iconFilled: ImageVector, val iconOutlined: ImageVector, val key: String) {
    DASHBOARD(Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    MARKETS(Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_markets"),
    PHARMACIES(Icons.Rounded.LocalPharmacy, Icons.Outlined.LocalPharmacy, "nav_pharmacies"),
    SALARY(Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_salary"),
    SETTINGS(Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun MediRouteMainScaffold(
    db: MediRouteDatabase,
    repository: MediRouteRepository,
    snackbarHostState: SnackbarHostState,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    var selectedTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var selectedMarketFilterForPharmacies by remember { mutableStateOf<String?>(null) }
    val lang = db.settings.language

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 12.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (tab != MainTab.PHARMACIES) {
                                selectedMarketFilterForPharmacies = null
                            }
                            selectedTab = tab
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.iconFilled else tab.iconOutlined,
                                contentDescription = Strings.get(lang, tab.key),
                                modifier = Modifier.size(if (isSelected) 26.dp else 23.dp)
                            )
                        },
                        label = {
                            Text(
                                text = Strings.get(lang, tab.key),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "tab_transition"
            ) { currentTab ->
                when (currentTab) {
                    MainTab.DASHBOARD -> DashboardScreen(
                        db = db,
                        onNavigateToTab = { selectedTab = it },
                        onOpenMarketPharmacies = { marketId ->
                            selectedMarketFilterForPharmacies = marketId
                            selectedTab = MainTab.PHARMACIES
                        }
                    )
                    MainTab.MARKETS -> MarketsScreen(
                        db = db,
                        onUpdateDb = onUpdateDb,
                        onViewMarketPharmacies = { marketId ->
                            selectedMarketFilterForPharmacies = marketId
                            selectedTab = MainTab.PHARMACIES
                        }
                    )
                    MainTab.PHARMACIES -> PharmaciesScreen(
                        db = db,
                        initialMarketFilterId = selectedMarketFilterForPharmacies,
                        onUpdateDb = onUpdateDb
                    )
                    MainTab.SALARY -> SalaryAndTravelScreen(
                        db = db,
                        onUpdateDb = onUpdateDb
                    )
                    MainTab.SETTINGS -> SettingsAndBackupScreen(
                        db = db,
                        repository = repository,
                        snackbarHostState = snackbarHostState,
                        onUpdateDb = onUpdateDb
                    )
                }
            }
        }
    }
}

// ============================================================================
// 9. DASHBOARD SCREEN (LIVE ANALYTICS, CHARTS, PROGRESS & LEDGERS)
// ============================================================================

@Composable
fun DashboardScreen(
    db: MediRouteDatabase,
    onNavigateToTab: (MainTab) -> Unit,
    onOpenMarketPharmacies: (String) -> Unit
) {
    val lang = db.settings.language
    val monthPrefix = currentMonthPrefix()

    // Live Derived Financial & Field Metrics
    val totalMarkets = db.markets.size
    val totalPharmacies = db.pharmacies.size
    val numbersTaken = db.pharmacies.count { it.isNumberCollected }
    val pendingNumbers = totalPharmacies - numbersTaken
    val collectionProgress = if (totalPharmacies > 0) numbersTaken.toFloat() / totalPharmacies.toFloat() else 0f

    val totalSalaryEarned = db.workEntries.sumOf { it.salaryEarned }
    val totalTravelExpenses = db.workEntries.sumOf { it.travelExpense }
    val totalSalaryReceived = db.payments.filter { it.category == PaymentCategory.SALARY }.sumOf { it.amount }
    val totalTaReceived = db.payments.filter { it.category == PaymentCategory.TRAVEL_ALLOWANCE }.sumOf { it.amount }

    val salaryDue = max(0.0, totalSalaryEarned - totalSalaryReceived)
    val taDue = max(0.0, totalTravelExpenses - totalTaReceived)
    val totalOutstanding = salaryDue + taDue
    val thisMonthReceived = db.payments.filter { it.date.startsWith(monthPrefix) }.sumOf { it.amount }

    val monthlySalaryEarned = db.workEntries.filter { it.date.startsWith(monthPrefix) }.sumOf { it.salaryEarned }
    val monthlyTravelExpense = db.workEntries.filter { it.date.startsWith(monthPrefix) }.sumOf { it.travelExpense }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(EmeraldPrimary, CyberViolet))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Route, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = Strings.get(lang, "app_name"),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = Strings.get(lang, "app_tagline"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { onNavigateToTab(MainTab.SALARY) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Rounded.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (lang == "BN") "কাজ লগ" else "Log Day", fontSize = 12.sp)
                }
            }
        }

        // Hero Outstanding Gradient Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00B874), Color(0xFF5E35B1), Color(0xFFE91E63)),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 600f)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = Strings.get(lang, "total_outstanding"),
                                color = Color.White.copy(alpha = 0.88f),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "৳${formatMoney(totalOutstanding)}",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = Strings.get(lang, "this_month_received"),
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "৳${formatMoney(thisMonthReceived)}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HeroSubPill(
                            modifier = Modifier.weight(1f),
                            title = Strings.get(lang, "salary_due"),
                            amount = "৳${formatMoney(salaryDue)}",
                            icon = Icons.Rounded.Payments
                        )
                        HeroSubPill(
                            modifier = Modifier.weight(1f),
                            title = Strings.get(lang, "ta_due"),
                            amount = "৳${formatMoney(taDue)}",
                            icon = Icons.Rounded.DirectionsBike
                        )
                    }
                }
            }
        }

        // Empty State Prompt when completely fresh
        if (totalMarkets == 0 && totalPharmacies == 0 && db.workEntries.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.RocketLaunch,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = Strings.get(lang, "empty_dashboard"),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onNavigateToTab(MainTab.MARKETS) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(Strings.get(lang, "add_market"))
                            }
                            OutlinedButton(
                                onClick = { onNavigateToTab(MainTab.SALARY) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(Strings.get(lang, "nav_salary"))
                            }
                        }
                    }
                }
            }
        }

        // 2x2 Field Statistics Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBentoCard(
                        modifier = Modifier.weight(1f),
                        title = Strings.get(lang, "total_markets"),
                        value = totalMarkets.toString(),
                        accent = CyberViolet,
                        icon = Icons.Rounded.Storefront,
                        onClick = { onNavigateToTab(MainTab.MARKETS) }
                    )
                    StatBentoCard(
                        modifier = Modifier.weight(1f),
                        title = Strings.get(lang, "total_pharmacies"),
                        value = totalPharmacies.toString(),
                        accent = ElectricCyan,
                        icon = Icons.Rounded.LocalPharmacy,
                        onClick = { onNavigateToTab(MainTab.PHARMACIES) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatBentoCard(
                        modifier = Modifier.weight(1f),
                        title = Strings.get(lang, "numbers_taken"),
                        value = numbersTaken.toString(),
                        accent = EmeraldPrimary,
                        icon = Icons.Rounded.CheckCircle,
                        onClick = { onNavigateToTab(MainTab.PHARMACIES) }
                    )
                    StatBentoCard(
                        modifier = Modifier.weight(1f),
                        title = Strings.get(lang, "pending_numbers"),
                        value = pendingNumbers.toString(),
                        accent = SunsetCoral,
                        icon = Icons.Rounded.PendingActions,
                        onClick = { onNavigateToTab(MainTab.PHARMACIES) }
                    )
                }
            }
        }

        // Animated Number Collection Progress Card
        item {
            val animatedProgress by animateFloatAsState(
                targetValue = collectionProgress,
                animationSpec = tween(800, easing = FastOutSlowInEasing),
                label = "progress"
            )
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get(lang, "collection_progress"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${(animatedProgress * 100).roundToInt()}% ($numbersTaken/$totalPharmacies)",
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape),
                        color = EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }
        }

        // Financial Overview & Visual Bar Chart
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get(lang, "financial_overview"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = EmeraldPrimary)
                    }

                    FinancialComparisonChart(
                        salaryEarned = totalSalaryEarned,
                        salaryReceived = totalSalaryReceived,
                        taExpense = totalTravelExpenses,
                        taReceived = totalTaReceived,
                        lang = lang
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(Strings.get(lang, "total_salary_earned"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("৳${formatMoney(totalSalaryEarned)}", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Strings.get(lang, "total_ta_expense"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("৳${formatMoney(totalTravelExpenses)}", fontWeight = FontWeight.Bold, color = SolarAmber)
                        }
                    }

                    // Monthly Financial Summary Banner
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${Strings.get(lang, "monthly_summary")} ($monthPrefix)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${if (lang == "BN") "বেতন:" else "Salary:"} ৳${formatMoney(monthlySalaryEarned)}",
                                    fontSize = 12.sp,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = "${if (lang == "BN") "যাতায়াত:" else "TA:"} ৳${formatMoney(monthlyTravelExpense)}",
                                    fontSize = 12.sp,
                                    color = SolarAmber
                                )
                                Text(
                                    text = "${if (lang == "BN") "প্রাপ্ত:" else "Paid:"} ৳${formatMoney(thisMonthReceived)}",
                                    fontSize = 12.sp,
                                    color = CyberViolet
                                )
                            }
                        }
                    }
                }
            }
        }

        // Market-wise Progress Section
        if (db.markets.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = Strings.get(lang, "market_progress"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        db.markets.forEach { market ->
                            val mPharmacies = db.pharmacies.filter { it.marketId == market.id }
                            val mCollected = mPharmacies.count { it.isNumberCollected }
                            val mTotal = mPharmacies.size
                            val ratio = if (mTotal > 0) mCollected.toFloat() / mTotal else 0f

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenMarketPharmacies(market.id) }
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(market.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(
                                        "$mCollected / $mTotal",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (mTotal > 0 && mCollected == mTotal) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(CircleShape),
                                    color = CyberViolet,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Activity & Recent Payments
        if (db.workEntries.isNotEmpty() || db.payments.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (db.workEntries.isNotEmpty()) {
                            Text(Strings.get(lang, "recent_activity"), style = MaterialTheme.typography.titleMedium)
                            db.workEntries.sortedByDescending { it.date }.take(3).forEach { w ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(formatPrettyDate(w.date), fontSize = 13.sp)
                                    }
                                    Text(
                                        "৳${formatMoney(w.salaryEarned)} + ৳${formatMoney(w.travelExpense)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (db.payments.isNotEmpty()) {
                            if (db.workEntries.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            }
                            Text(Strings.get(lang, "recent_payments"), style = MaterialTheme.typography.titleMedium)
                            db.payments.sortedByDescending { it.date }.take(3).forEach { p ->
                                val isSalary = p.category == PaymentCategory.SALARY
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            if (isSalary) Icons.Rounded.Payments else Icons.Rounded.DirectionsBike,
                                            contentDescription = null,
                                            tint = if (isSalary) EmeraldPrimary else SolarAmber,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            "${p.date} • ${if (isSalary) "Salary" else "TA"}",
                                            fontSize = 13.sp
                                        )
                                    }
                                    Text(
                                        "+৳${formatMoney(p.amount)}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSalary) EmeraldPrimary else SolarAmber
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSubPill(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    icon: ImageVector
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.Black.copy(alpha = 0.22f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            Column {
                Text(title, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(amount, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
private fun StatBentoCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    accent: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FinancialComparisonChart(
    salaryEarned: Double,
    salaryReceived: Double,
    taExpense: Double,
    taReceived: Double,
    lang: String
) {
    val maxVal = max(1.0, listOf(salaryEarned, salaryReceived, taExpense, taReceived).max())
    val bars = listOf(
        Triple(if (lang == "BN") "অর্জিত বেতন" else "Sal. Earned", salaryEarned, EmeraldPrimary),
        Triple(if (lang == "BN") "প্রাপ্ত বেতন" else "Sal. Paid", salaryReceived, CyberViolet),
        Triple(if (lang == "BN") "যাতায়াত খরচ" else "TA Spent", taExpense, SolarAmber),
        Triple(if (lang == "BN") "প্রাপ্ত ভাতা" else "TA Paid", taReceived, ElectricCyan)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { (label, amount, color) ->
            val fraction = (amount / maxVal).toFloat().coerceIn(0.06f, 1f)
            val animHeight by animateFloatAsState(targetValue = fraction, animationSpec = tween(700), label = label)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "৳${formatMoney(amount)}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .height((85 * animHeight).dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(
                            Brush.verticalGradient(listOf(color, color.copy(alpha = 0.55f)))
                        )
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = label,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ============================================================================
// 10. MARKET MANAGEMENT SCREEN (CRUD, SEARCH, DUPLICATE GUARD, STATS)
// ============================================================================

@Composable
fun MarketsScreen(
    db: MediRouteDatabase,
    onUpdateDb: (MediRouteDatabase) -> Unit,
    onViewMarketPharmacies: (String) -> Unit
) {
    val lang = db.settings.language
    var searchQuery by remember { mutableStateOf("") }
    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingMarket by remember { mutableStateOf<Market?>(null) }
    var marketToDelete by remember { mutableStateOf<Market?>(null) }

    val filteredMarkets = remember(db.markets, searchQuery) {
        if (searchQuery.isBlank()) db.markets
        else db.markets.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingMarket = null
                    showAddEditDialog = true
                },
                containerColor = EmeraldPrimary,
                contentColor = Color(0xFF002112),
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.AddBusiness, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(Strings.get(lang, "add_market"), fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = Strings.get(lang, "nav_markets"),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(Strings.get(lang, "search_markets")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(14.dp))

            if (filteredMarkets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(Strings.get(lang, "no_markets"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredMarkets, key = { it.id }) { market ->
                        val mPharmacies = db.pharmacies.filter { it.marketId == market.id }
                        val collected = mPharmacies.count { it.isNumberCollected }
                        val pending = mPharmacies.size - collected

                        Card(
                            onClick = { onViewMarketPharmacies(market.id) },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(CyberViolet.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = CyberViolet)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(market.name, style = MaterialTheme.typography.titleMedium)
                                            if (market.description.isNotBlank()) {
                                                Text(
                                                    market.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row {
                                        IconButton(onClick = {
                                            editingMarket = market
                                            showAddEditDialog = true
                                        }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = Strings.get(lang, "edit"), tint = ElectricCyan)
                                        }
                                        IconButton(onClick = { marketToDelete = market }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = Strings.get(lang, "delete"), tint = SunsetCoral)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MiniBadge(
                                        text = "${Strings.get(lang, "total_pharmacies")}: ${mPharmacies.size}",
                                        color = ElectricCyan
                                    )
                                    MiniBadge(
                                        text = "${Strings.get(lang, "numbers_taken")}: $collected",
                                        color = EmeraldPrimary
                                    )
                                    MiniBadge(
                                        text = "${Strings.get(lang, "pending_numbers")}: $pending",
                                        color = SunsetCoral
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        MarketFormDialog(
            existingMarket = editingMarket,
            allMarkets = db.markets,
            lang = lang,
            onDismiss = { showAddEditDialog = false },
            onSave = { name, desc ->
                val updatedMarkets = if (editingMarket == null) {
                    db.markets + Market(name = name.trim(), description = desc.trim())
                } else {
                    db.markets.map {
                        if (it.id == editingMarket!!.id) it.copy(name = name.trim(), description = desc.trim()) else it
                    }
                }
                onUpdateDb(db.copy(markets = updatedMarkets))
                showAddEditDialog = false
            }
        )
    }

    if (marketToDelete != null) {
        AlertDialog(
            onDismissRequest = { marketToDelete = null },
            title = { Text(marketToDelete!!.name) },
            text = { Text(Strings.get(lang, "delete_market_confirm")) },
            confirmButton = {
                TextButton(onClick = {
                    val targetId = marketToDelete!!.id
                    onUpdateDb(
                        db.copy(
                            markets = db.markets.filterNot { it.id == targetId },
                            pharmacies = db.pharmacies.filterNot { it.marketId == targetId }
                        )
                    )
                    marketToDelete = null
                }) {
                    Text(Strings.get(lang, "delete"), color = SunsetCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { marketToDelete = null }) {
                    Text(Strings.get(lang, "cancel"))
                }
            }
        )
    }
}

@Composable
private fun MiniBadge(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
fun MarketFormDialog(
    existingMarket: Market?,
    allMarkets: List<Market>,
    lang: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(existingMarket?.name ?: "") }
    var description by remember { mutableStateOf(existingMarket?.description ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(Strings.get(lang, if (existingMarket == null) "add_market" else "edit_market"))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMsg = null
                    },
                    label = { Text(Strings.get(lang, "market_name")) },
                    singleLine = true,
                    isError = errorMsg != null,
                    shape = RoundedCornerShape(14.dp)
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, color = SunsetCoral, fontSize = 12.sp)
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(Strings.get(lang, "market_desc")) },
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val trimmed = name.trim()
                if (trimmed.isEmpty()) {
                    errorMsg = Strings.get(lang, "empty_market_name_err")
                    return@Button
                }
                val isDuplicate = allMarkets.any {
                    it.name.equals(trimmed, ignoreCase = true) && it.id != existingMarket?.id
                }
                if (isDuplicate) {
                    errorMsg = Strings.get(lang, "duplicate_market_err")
                    return@Button
                }
                onSave(trimmed, description)
            }) {
                Text(Strings.get(lang, "save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get(lang, "cancel")) }
        }
    )
}

// ============================================================================
// 11. PHARMACY MANAGEMENT SCREEN (AUTO STATUS, CALL, QUICK ADD NUMBER)
// ============================================================================

@Composable
fun PharmaciesScreen(
    db: MediRouteDatabase,
    initialMarketFilterId: String?,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    val lang = db.settings.language
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedMarketId by remember(initialMarketFilterId) { mutableStateOf(initialMarketFilterId) }
    var statusFilter by remember { mutableStateOf("ALL") } // "ALL", "COLLECTED", "PENDING"

    var showPharmacyForm by remember { mutableStateOf(false) }
    var editingPharmacy by remember { mutableStateOf<Pharmacy?>(null) }
    var quickNumberPharmacy by remember { mutableStateOf<Pharmacy?>(null) }
    var pharmacyToDelete by remember { mutableStateOf<Pharmacy?>(null) }

    val marketMap = remember(db.markets) { db.markets.associateBy { it.id } }

    val filteredPharmacies = remember(db.pharmacies, searchQuery, selectedMarketId, statusFilter) {
        db.pharmacies.filter { ph ->
            val matchesMarket = selectedMarketId == null || ph.marketId == selectedMarketId
            val matchesStatus = when (statusFilter) {
                "COLLECTED" -> ph.isNumberCollected
                "PENDING" -> !ph.isNumberCollected
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                ph.name.contains(searchQuery, ignoreCase = true) ||
                ph.ownerName.contains(searchQuery, ignoreCase = true) ||
                ph.mobileNumber.contains(searchQuery, ignoreCase = true)
            matchesMarket && matchesStatus && matchesSearch
        }
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (db.markets.isNotEmpty()) {
                        editingPharmacy = null
                        showPharmacyForm = true
                    }
                },
                containerColor = if (db.markets.isNotEmpty()) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (db.markets.isNotEmpty()) Color(0xFF002112) else MaterialTheme.colorScheme.onSurfaceVariant,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(Strings.get(lang, "add_pharmacy"), fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = Strings.get(lang, "nav_pharmacies"),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(10.dp))

            if (db.markets.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SunsetCoral.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = Strings.get(lang, "select_market_first"),
                        modifier = Modifier.padding(14.dp),
                        color = SunsetCoral,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(Strings.get(lang, "search_pharmacies")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(10.dp))

            // Status Filter Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = statusFilter == "ALL",
                    onClick = { statusFilter = "ALL" },
                    label = { Text(Strings.get(lang, "filter_all")) }
                )
                FilterChip(
                    selected = statusFilter == "COLLECTED",
                    onClick = { statusFilter = "COLLECTED" },
                    label = { Text(Strings.get(lang, "status_collected")) }
                )
                FilterChip(
                    selected = statusFilter == "PENDING",
                    onClick = { statusFilter = "PENDING" },
                    label = { Text(Strings.get(lang, "status_pending")) }
                )
            }

            // Market Filter Horizontal Chips
            if (db.markets.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedMarketId == null,
                            onClick = { selectedMarketId = null },
                            label = { Text("${Strings.get(lang, "nav_markets")}: ${Strings.get(lang, "filter_all")}") }
                        )
                    }
                    items(db.markets) { m ->
                        FilterChip(
                            selected = selectedMarketId == m.id,
                            onClick = { selectedMarketId = if (selectedMarketId == m.id) null else m.id },
                            label = { Text(m.name) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filteredPharmacies.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(Strings.get(lang, "no_pharmacies"), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredPharmacies, key = { it.id }) { ph ->
                        val marketName = marketMap[ph.marketId]?.name ?: "Unknown Market"
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = CyberViolet.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = marketName,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CyberViolet
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(ph.name, style = MaterialTheme.typography.titleMedium)

                                        // Owner Name: Optional — NEVER display empty label if missing
                                        if (ph.ownerName.trim().isNotEmpty()) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = "${Strings.get(lang, "owner_label")}: ${ph.ownerName.trim()}",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    // Automatic Status Badge
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (ph.isNumberCollected) EmeraldPrimary.copy(alpha = 0.16f) else SolarAmber.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = Strings.get(lang, if (ph.isNumberCollected) "status_collected" else "status_pending"),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (ph.isNumberCollected) EmeraldPrimary else SolarAmber
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (ph.isNumberCollected) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.PhoneIphone, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(ph.mobileNumber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    } else {
                                        FilledTonalButton(
                                            onClick = { quickNumberPharmacy = ph },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Rounded.AddCall, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(Strings.get(lang, "quick_add_number"), fontSize = 12.sp)
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (ph.isNumberCollected) {
                                            IconButton(onClick = {
                                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ph.mobileNumber.trim()}"))
                                                context.startActivity(dialIntent)
                                            }) {
                                                Icon(Icons.Rounded.Call, contentDescription = Strings.get(lang, "call_now"), tint = EmeraldPrimary)
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingPharmacy = ph
                                            showPharmacyForm = true
                                        }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = Strings.get(lang, "edit"), tint = ElectricCyan)
                                        }
                                        IconButton(onClick = { pharmacyToDelete = ph }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = Strings.get(lang, "delete"), tint = SunsetCoral)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPharmacyForm) {
        PharmacyFormDialog(
            existingPharmacy = editingPharmacy,
            markets = db.markets,
            defaultMarketId = selectedMarketId ?: db.markets.firstOrNull()?.id ?: "",
            lang = lang,
            onDismiss = { showPharmacyForm = false },
            onSave = { marketId, name, owner, mobile ->
                val updated = if (editingPharmacy == null) {
                    db.pharmacies + Pharmacy(
                        marketId = marketId,
                        name = name.trim(),
                        ownerName = owner.trim(),
                        mobileNumber = mobile.trim()
                    )
                } else {
                    db.pharmacies.map {
                        if (it.id == editingPharmacy!!.id) {
                            it.copy(
                                marketId = marketId,
                                name = name.trim(),
                                ownerName = owner.trim(),
                                mobileNumber = mobile.trim()
                            )
                        } else it
                    }
                }
                onUpdateDb(db.copy(pharmacies = updated))
                showPharmacyForm = false
            }
        )
    }

    if (quickNumberPharmacy != null) {
        var quickPhone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { quickNumberPharmacy = null },
            title = { Text("${Strings.get(lang, "quick_add_number")} • ${quickNumberPharmacy!!.name}") },
            text = {
                OutlinedTextField(
                    value = quickPhone,
                    onValueChange = { quickPhone = it },
                    label = { Text(Strings.get(lang, "mobile_number")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (quickPhone.trim().isNotEmpty()) {
                        val updated = db.pharmacies.map {
                            if (it.id == quickNumberPharmacy!!.id) it.copy(mobileNumber = quickPhone.trim()) else it
                        }
                        onUpdateDb(db.copy(pharmacies = updated))
                        quickNumberPharmacy = null
                    }
                }) {
                    Text(Strings.get(lang, "save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { quickNumberPharmacy = null }) { Text(Strings.get(lang, "cancel")) }
            }
        )
    }

    if (pharmacyToDelete != null) {
        AlertDialog(
            onDismissRequest = { pharmacyToDelete = null },
            title = { Text(pharmacyToDelete!!.name) },
            text = { Text(if (lang == "BN") "এই ফার্মেসিটি মুছে ফেলতে চান?" else "Delete this pharmacy record?") },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDb(db.copy(pharmacies = db.pharmacies.filterNot { it.id == pharmacyToDelete!!.id }))
                    pharmacyToDelete = null
                }) {
                    Text(Strings.get(lang, "delete"), color = SunsetCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pharmacyToDelete = null }) { Text(Strings.get(lang, "cancel")) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmacyFormDialog(
    existingPharmacy: Pharmacy?,
    markets: List<Market>,
    defaultMarketId: String,
    lang: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var selectedMarketId by remember { mutableStateOf(existingPharmacy?.marketId ?: defaultMarketId) }
    var name by remember { mutableStateOf(existingPharmacy?.name ?: "") }
    var owner by remember { mutableStateOf(existingPharmacy?.ownerName ?: "") }
    var mobile by remember { mutableStateOf(existingPharmacy?.mobileNumber ?: "") }
    var expanded by remember { mutableStateOf(false) }

    val selectedMarketName = markets.find { it.id == selectedMarketId }?.name ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.get(lang, if (existingPharmacy == null) "add_pharmacy" else "edit_pharmacy")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedMarketName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(Strings.get(lang, "select_market")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        markets.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    selectedMarketId = m.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(Strings.get(lang, "pharmacy_name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = owner,
                    onValueChange = { owner = it },
                    label = { Text(Strings.get(lang, "owner_name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text(Strings.get(lang, "mobile_number")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (selectedMarketId.isNotEmpty() && name.trim().isNotEmpty()) {
                    onSave(selectedMarketId, name, owner, mobile)
                }
            }) {
                Text(Strings.get(lang, "save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get(lang, "cancel")) }
        }
    )
}

// ============================================================================
// 12. UNIFIED DAILY WORK, SALARY & TRAVEL EXPENSE + SEPARATE PAYMENTS SCREEN
// ============================================================================

@Composable
fun SalaryAndTravelScreen(
    db: MediRouteDatabase,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    val lang = db.settings.language
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Daily Work & TA, 1 = Salary & TA Payments

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = Strings.get(lang, "nav_salary"),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(12.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
            ) {
                Text(if (lang == "BN") "দৈনিক কাজ ও যাতায়াত" else "Daily Work & TA", fontSize = 12.sp)
            }
            SegmentedButton(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
            ) {
                Text(if (lang == "BN") "পেমেন্ট ও বকেয়া" else "Payments & Dues", fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(12.dp))

        if (selectedSubTab == 0) {
            UnifiedDailyWorkTab(db = db, onUpdateDb = onUpdateDb)
        } else {
            SeparatePaymentsLedgerTab(db = db, onUpdateDb = onUpdateDb)
        }
    }
}

@Composable
fun UnifiedDailyWorkTab(
    db: MediRouteDatabase,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    val lang = db.settings.language
    val recentDates = remember { getLast7Dates() }
    var selectedDate by remember { mutableStateOf(todayDateString()) }
    var customDateInput by remember { mutableStateOf(todayDateString()) }

    // Check if an entry already exists for selectedDate (prevents duplicate entries!)
    val existingEntryForDate = remember(db.workEntries, selectedDate) {
        db.workEntries.find { it.date == selectedDate }
    }

    var isMarkedWorked by remember(selectedDate, existingEntryForDate) {
        mutableStateOf(existingEntryForDate != null || selectedDate == todayDateString())
    }
    var travelExpenseText by remember(selectedDate, existingEntryForDate) {
        mutableStateOf(
            if (existingEntryForDate != null && existingEntryForDate.travelExpense > 0)
                formatMoney(existingEntryForDate.travelExpense).replace(",", "")
            else ""
        )
    }
    var workNote by remember(selectedDate, existingEntryForDate) {
        mutableStateOf(existingEntryForDate?.note ?: "")
    }
    var entryToDelete by remember { mutableStateOf<DailyWorkEntry?>(null) }

    val dailySalaryRate = existingEntryForDate?.salaryEarned ?: db.settings.dailySalaryRate
    val parsedTravel = travelExpenseText.toDoubleOrNull() ?: 0.0
    val combinedSummary = dailySalaryRate + parsedTravel

    // Weekly & Monthly Calculations
    val monthPrefix = currentMonthPrefix()
    val weeklyEntries = db.workEntries.filter { isWithinLast7Days(it.date) }
    val weeklySalary = weeklyEntries.sumOf { it.salaryEarned }
    val weeklyTa = weeklyEntries.sumOf { it.travelExpense }

    val monthlyEntries = db.workEntries.filter { it.date.startsWith(monthPrefix) }
    val monthlySalary = monthlyEntries.sumOf { it.salaryEarned }
    val monthlyTa = monthlyEntries.sumOf { it.travelExpense }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Date Selector Strip + Custom Date Input
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(Strings.get(lang, "select_date"), style = MaterialTheme.typography.titleMedium)

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(recentDates) { d ->
                            val isSel = d == selectedDate
                            val hasEntry = db.workEntries.any { it.date == d }
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedDate = d
                                    customDateInput = d
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(d.substring(5)) // MM-DD
                                        if (hasEntry) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldPrimary)
                                        }
                                    }
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = customDateInput,
                        onValueChange = {
                            customDateInput = it
                            if (it.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                selectedDate = it
                            }
                        },
                        label = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (existingEntryForDate != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SolarAmber.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = Strings.get(lang, "duplicate_date_warning"),
                                modifier = Modifier.padding(10.dp),
                                fontSize = 12.sp,
                                color = SolarAmber,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Manual Worked Toggle (Never auto-generates weekdays)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = Strings.get(lang, "mark_worked"),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Switch(
                            checked = isMarkedWorked,
                            onCheckedChange = { isMarkedWorked = it }
                        )
                    }
                }
            }
        }

        // Two Separate Cards in Same Daily Entry when Marked Worked
        if (isMarkedWorked) {
            // CARD 1: Daily Salary
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text(Strings.get(lang, "daily_salary_card"), style = MaterialTheme.typography.titleMedium)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Strings.get(lang, "daily_salary_rate"), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                            Text("৳${formatMoney(db.settings.dailySalaryRate)}", fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(Strings.get(lang, "salary_earned_day"), fontWeight = FontWeight.Bold)
                            Text("৳${formatMoney(dailySalaryRate)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = EmeraldPrimary)
                        }
                    }
                }
            }

            // CARD 2: Today's Travel Expense (Single daily total input)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DirectionsBike, contentDescription = null, tint = SolarAmber)
                            Spacer(Modifier.width(8.dp))
                            Text(Strings.get(lang, "today_travel_card"), style = MaterialTheme.typography.titleMedium)
                        }

                        OutlinedTextField(
                            value = travelExpenseText,
                            onValueChange = { travelExpenseText = it },
                            label = { Text(Strings.get(lang, "travel_amount_input")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = workNote,
                            onValueChange = { workNote = it },
                            label = { Text(Strings.get(lang, "payment_note")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        )

                        // Combined Daily Summary Card (Summary only — ledgers stay separate)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CyberViolet.copy(alpha = 0.14f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = Strings.get(lang, "combined_daily_summary"),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "৳${formatMoney(combinedSummary)}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp,
                                        color = CyberViolet
                                    )
                                }
                                Text(
                                    text = Strings.get(lang, "combined_note"),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val validDate = if (customDateInput.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) customDateInput else selectedDate
                                val taVal = max(0.0, travelExpenseText.toDoubleOrNull() ?: 0.0)
                                val existing = db.workEntries.find { it.date == validDate }

                                val updatedWork = if (existing != null) {
                                    db.workEntries.map {
                                        if (it.id == existing.id) {
                                            it.copy(
                                                salaryEarned = dailySalaryRate,
                                                travelExpense = taVal,
                                                note = workNote.trim(),
                                                updatedAt = System.currentTimeMillis()
                                            )
                                        } else it
                                    }
                                } else {
                                    db.workEntries + DailyWorkEntry(
                                        date = validDate,
                                        salaryEarned = dailySalaryRate,
                                        travelExpense = taVal,
                                        note = workNote.trim()
                                    )
                                }
                                onUpdateDb(db.copy(workEntries = updatedWork))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                Strings.get(lang, if (existingEntryForDate != null) "update_work_entry" else "save_work_entry"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Weekly & Monthly Work Summaries
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(Strings.get(lang, "worked_days_count"), fontWeight = FontWeight.Bold)
                        Text("${db.workEntries.size}", fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Text(Strings.get(lang, "weekly_summary"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Salary: ৳${formatMoney(weeklySalary)}", color = EmeraldPrimary, fontSize = 13.sp)
                        Text("TA: ৳${formatMoney(weeklyTa)}", color = SolarAmber, fontSize = 13.sp)
                    }
                    Text(Strings.get(lang, "monthly_report"), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Salary: ৳${formatMoney(monthlySalary)}", color = EmeraldPrimary, fontSize = 13.sp)
                        Text("TA: ৳${formatMoney(monthlyTa)}", color = SolarAmber, fontSize = 13.sp)
                    }
                }
            }
        }

        // Previous Work Entries List (Edit / Delete)
        if (db.workEntries.isNotEmpty()) {
            item {
                Text(Strings.get(lang, "previous_entries"), style = MaterialTheme.typography.titleMedium)
            }
            items(db.workEntries.sortedByDescending { it.date }, key = { it.id }) { entry ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(formatPrettyDate(entry.date), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(
                                "Salary: ৳${formatMoney(entry.salaryEarned)} • TA: ৳${formatMoney(entry.travelExpense)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "Total: ৳${formatMoney(entry.combinedTotal)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberViolet
                            )
                        }
                        Row {
                            IconButton(onClick = {
                                selectedDate = entry.date
                                customDateInput = entry.date
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = ElectricCyan)
                            }
                            IconButton(onClick = { entryToDelete = entry }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = SunsetCoral)
                            }
                        }
                    }
                }
            }
        }
    }

    if (entryToDelete != null) {
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text(entryToDelete!!.date) },
            text = { Text(if (lang == "BN") "এই দিনের কাজের হিসাব মুছে ফেলতে চান?" else "Delete this daily work entry?") },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDb(db.copy(workEntries = db.workEntries.filterNot { it.id == entryToDelete!!.id }))
                    entryToDelete = null
                }) {
                    Text(Strings.get(lang, "delete"), color = SunsetCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) { Text(Strings.get(lang, "cancel")) }
            }
        )
    }
}

// ============================================================================
// 13. SEPARATE SALARY PAYMENTS & TRAVEL ALLOWANCE REIMBURSEMENTS TAB
// ============================================================================

@Composable
fun SeparatePaymentsLedgerTab(
    db: MediRouteDatabase,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    val lang = db.settings.language
    var activeCategory by remember { mutableStateOf(PaymentCategory.SALARY) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    var editingPayment by remember { mutableStateOf<PaymentRecord?>(null) }
    var paymentToDelete by remember { mutableStateOf<PaymentRecord?>(null) }

    // Strict Isolation: Salary payments ONLY reduce Salary Due; TA payments ONLY reduce TA Due
    val totalSalaryEarned = db.workEntries.sumOf { it.salaryEarned }
    val totalSalaryReceived = db.payments.filter { it.category == PaymentCategory.SALARY }.sumOf { it.amount }
    val salaryDue = max(0.0, totalSalaryEarned - totalSalaryReceived)

    val totalTaExpenses = db.workEntries.sumOf { it.travelExpense }
    val totalTaReceived = db.payments.filter { it.category == PaymentCategory.TRAVEL_ALLOWANCE }.sumOf { it.amount }
    val taDue = max(0.0, totalTaExpenses - totalTaReceived)

    val visiblePayments = remember(db.payments, activeCategory) {
        db.payments.filter { it.category == activeCategory }.sortedByDescending { it.date }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Two Separate Balance Cards (Salary vs Travel Allowance)
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    onClick = { activeCategory = PaymentCategory.SALARY },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = if (activeCategory == PaymentCategory.SALARY) BorderStroke(2.dp, EmeraldPrimary) else null,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(Strings.get(lang, "salary_due"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("৳${formatMoney(salaryDue)}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary)
                        Text("Paid: ৳${formatMoney(totalSalaryReceived)}", fontSize = 11.sp)
                    }
                }

                Card(
                    onClick = { activeCategory = PaymentCategory.TRAVEL_ALLOWANCE },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    border = if (activeCategory == PaymentCategory.TRAVEL_ALLOWANCE) BorderStroke(2.dp, SolarAmber) else null,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(Strings.get(lang, "ta_due"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("৳${formatMoney(taDue)}", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = SolarAmber)
                        Text("Paid: ৳${formatMoney(totalTaReceived)}", fontSize = 11.sp)
                    }
                }
            }
        }

        // Action Buttons for Recording Salary vs TA Reimbursement Separately
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        activeCategory = PaymentCategory.SALARY
                        editingPayment = null
                        showPaymentDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF002112))
                ) {
                    Text("+ ${Strings.get(lang, "salary_payments_tab")}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        activeCategory = PaymentCategory.TRAVEL_ALLOWANCE
                        editingPayment = null
                        showPaymentDialog = true
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SolarAmber, contentColor = Color(0xFF261700))
                ) {
                    Text("+ ${Strings.get(lang, "ta_payments_tab")}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Payment History List for Active Category
        item {
            Text(
                text = Strings.get(
                    lang,
                    if (activeCategory == PaymentCategory.SALARY) "salary_payments_tab" else "ta_payments_tab"
                ),
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (visiblePayments.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = if (lang == "BN") "এই খাতে এখনও কোনো পেমেন্ট রেকর্ড নেই" else "No payment records in this category yet.",
                        modifier = Modifier.padding(20.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(visiblePayments, key = { it.id }) { pay ->
                val accent = if (pay.category == PaymentCategory.SALARY) EmeraldPrimary else SolarAmber
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("৳${formatMoney(pay.amount)}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = accent)
                                Spacer(Modifier.width(8.dp))
                                MiniBadge(
                                    text = Strings.get(lang, if (pay.isFullSettlement) "full_payment" else "partial_payment"),
                                    color = accent
                                )
                            }
                            Text(formatPrettyDate(pay.date), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (pay.note.isNotBlank()) {
                                Text(pay.note, fontSize = 12.sp)
                            }
                        }
                        Row {
                            IconButton(onClick = {
                                activeCategory = pay.category
                                editingPayment = pay
                                showPaymentDialog = true
                            }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = ElectricCyan)
                            }
                            IconButton(onClick = { paymentToDelete = pay }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = SunsetCoral)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPaymentDialog) {
        val currentDue = if (activeCategory == PaymentCategory.SALARY) salaryDue else taDue
        PaymentFormDialog(
            category = activeCategory,
            existingPayment = editingPayment,
            currentDue = currentDue,
            lang = lang,
            onDismiss = { showPaymentDialog = false },
            onSave = { date, amount, note, isFull ->
                val updatedPayments = if (editingPayment == null) {
                    db.payments + PaymentRecord(
                        category = activeCategory,
                        date = date,
                        amount = amount,
                        note = note.trim(),
                        isFullSettlement = isFull
                    )
                } else {
                    db.payments.map {
                        if (it.id == editingPayment!!.id) {
                            it.copy(date = date, amount = amount, note = note.trim(), isFullSettlement = isFull)
                        } else it
                    }
                }
                onUpdateDb(db.copy(payments = updatedPayments))
                showPaymentDialog = false
            }
        )
    }

    if (paymentToDelete != null) {
        AlertDialog(
            onDismissRequest = { paymentToDelete = null },
            title = { Text("৳${formatMoney(paymentToDelete!!.amount)}") },
            text = { Text(if (lang == "BN") "এই পেমেন্ট রেকর্ডটি মুছে ফেলতে চান?" else "Delete this payment record?") },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateDb(db.copy(payments = db.payments.filterNot { it.id == paymentToDelete!!.id }))
                    paymentToDelete = null
                }) {
                    Text(Strings.get(lang, "delete"), color = SunsetCoral, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { paymentToDelete = null }) { Text(Strings.get(lang, "cancel")) }
            }
        )
    }
}

@Composable
fun PaymentFormDialog(
    category: PaymentCategory,
    existingPayment: PaymentRecord?,
    currentDue: Double,
    lang: String,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, Boolean) -> Unit
) {
    var date by remember { mutableStateOf(existingPayment?.date ?: todayDateString()) }
    var amountText by remember {
        mutableStateOf(
            if (existingPayment != null) formatMoney(existingPayment.amount).replace(",", "") else ""
        )
    }
    var note by remember { mutableStateOf(existingPayment?.note ?: "") }
    var isFullSettlement by remember { mutableStateOf(existingPayment?.isFullSettlement ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                Strings.get(
                    lang,
                    if (category == PaymentCategory.SALARY) "record_salary_payment" else "record_ta_payment"
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (currentDue > 0) {
                    AssistChip(
                        onClick = {
                            amountText = formatMoney(currentDue).replace(",", "")
                            isFullSettlement = true
                        },
                        label = {
                            Text("${Strings.get(lang, "full_payment")}: ৳${formatMoney(currentDue)}")
                        }
                    )
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("YYYY-MM-DD") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        val v = it.toDoubleOrNull() ?: 0.0
                        isFullSettlement = currentDue > 0 && v >= currentDue
                    },
                    label = { Text(Strings.get(lang, "payment_amount")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(Strings.get(lang, "payment_note")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (amt > 0.0 && date.isNotBlank()) {
                    onSave(date.trim(), amt, note, isFullSettlement)
                }
            }) {
                Text(Strings.get(lang, "save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get(lang, "cancel")) }
        }
    )
}

// ============================================================================
// 14. SETTINGS, APP LOCK & BACKUP / RESTORE SCREEN
// ============================================================================

@Composable
fun SettingsAndBackupScreen(
    db: MediRouteDatabase,
    repository: MediRouteRepository,
    snackbarHostState: SnackbarHostState,
    onUpdateDb: (MediRouteDatabase) -> Unit
) {
    val lang = db.settings.language
    val context = LocalContext.current
    var salaryRateInput by remember(db.settings.dailySalaryRate) {
        mutableStateOf(formatMoney(db.settings.dailySalaryRate).replace(",", ""))
    }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var showRestoreDialog by remember { mutableStateOf(false) }
    var pendingToast by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingToast) {
        if (pendingToast != null) {
            snackbarHostState.showSnackbar(pendingToast!!)
            pendingToast = null
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = Strings.get(lang, "nav_settings"),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // Daily Salary Rate Configuration Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(Strings.get(lang, "daily_salary_rate"), style = MaterialTheme.typography.titleMedium)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = salaryRateInput,
                            onValueChange = { salaryRateInput = it },
                            label = { Text("BDT (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        Button(
                            onClick = {
                                val parsed = salaryRateInput.toDoubleOrNull()
                                if (parsed != null && parsed >= 0.0) {
                                    onUpdateDb(db.copy(settings = db.settings.copy(dailySalaryRate = parsed)))
                                    pendingToast = if (lang == "BN") "দৈনিক বেতনের হার সংরক্ষিত হয়েছে" else "Daily salary rate updated!"
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(Strings.get(lang, "save"))
                        }
                    }
                }
            }
        }

        // Instant Language Switcher (বাংলা / English) & Dark/Light Mode
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, tint = CyberViolet)
                            Spacer(Modifier.width(10.dp))
                            Text(Strings.get(lang, "language"), style = MaterialTheme.typography.titleMedium)
                        }

                        SingleChoiceSegmentedButtonRow {
                            SegmentedButton(
                                selected = lang == "BN",
                                onClick = {
                                    onUpdateDb(db.copy(settings = db.settings.copy(language = "BN")))
                                },
                                shape = SegmentedButtonDefaults.itemShape(0, 2)
                            ) {
                                Text("বাংলা")
                            }
                            SegmentedButton(
                                selected = lang == "EN",
                                onClick = {
                                    onUpdateDb(db.copy(settings = db.settings.copy(language = "EN")))
                                },
                                shape = SegmentedButtonDefaults.itemShape(1, 2)
                            ) {
                                Text("English")
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = SolarAmber)
                            Spacer(Modifier.width(10.dp))
                            Text(Strings.get(lang, "theme_mode"), style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(
                            checked = db.settings.isDarkMode,
                            onCheckedChange = { dark ->
                                onUpdateDb(db.copy(settings = db.settings.copy(isDarkMode = dark)))
                            }
                        )
                    }
                }
            }
        }

        // App Lock (4-6 Digit PIN) Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(10.dp))
                            Text(Strings.get(lang, "app_lock"), style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(
                            checked = db.settings.appLockEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    showPinSetupDialog = true
                                } else {
                                    onUpdateDb(db.copy(settings = db.settings.copy(appLockEnabled = false)))
                                }
                            }
                        )
                    }

                    if (db.settings.appLockEnabled) {
                        OutlinedButton(
                            onClick = { showPinSetupDialog = true },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Strings.get(lang, "change_pin"))
                        }
                    }
                }
            }
        }

        // Backup & Restore System (Copy All Data, Share Backup, Restore JSON — NO Excel/PDF)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (lang == "BN") "ব্যাকআপ ও পুনরুদ্ধার (Backup & Restore)" else "Backup & Restore",
                        style = MaterialTheme.typography.titleMedium
                    )

                    // 1. Copy All Data (Market-grouped clean format)
                    Button(
                        onClick = {
                            val formattedText = repository.generateFormattedCopyText(db)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("MediRoute Data", formattedText))
                            pendingToast = Strings.get(lang, "copied_toast")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF002112))
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(Strings.get(lang, "copy_all_data"), fontWeight = FontWeight.Bold)
                    }

                    // 2. Share Full Restorable JSON Backup
                    FilledTonalButton(
                        onClick = {
                            val jsonPayload = repository.serializeDatabaseToJson(db)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "MediRoute Backup (${todayDateString()})")
                                putExtra(Intent.EXTRA_TEXT, jsonPayload)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, Strings.get(lang, "share_backup")))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(Strings.get(lang, "share_backup"), fontWeight = FontWeight.Bold)
                    }

                    // 3. Restore from Backup with Validation & Confirmation
                    OutlinedButton(
                        onClick = { showRestoreDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(Strings.get(lang, "restore_backup"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showPinSetupDialog) {
        PinSetupDialog(
            lang = lang,
            onDismiss = { showPinSetupDialog = false },
            onPinConfirmed = { newPin ->
                onUpdateDb(
                    db.copy(
                        settings = db.settings.copy(
                            appLockEnabled = true,
                            appLockPin = newPin
                        )
                    )
                )
                showPinSetupDialog = false
                pendingToast = if (lang == "BN") "অ্যাপ লক PIN সেট হয়েছে!" else "App Lock PIN saved!"
            }
        )
    }

    if (showRestoreDialog) {
        RestoreBackupDialog(
            repository = repository,
            lang = lang,
            onDismiss = { showRestoreDialog = false },
            onRestored = { restoredDb ->
                onUpdateDb(restoredDb)
                showRestoreDialog = false
                pendingToast = Strings.get(lang, "restore_success")
            }
        )
    }
}

@Composable
fun PinSetupDialog(
    lang: String,
    onDismiss: () -> Unit,
    onPinConfirmed: (String) -> Unit
) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.get(lang, "set_pin")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin1 = it; err = null },
                    label = { Text(Strings.get(lang, "set_pin")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin2 = it; err = null },
                    label = { Text(Strings.get(lang, "confirm_pin")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (err != null) {
                    Text(err!!, color = SunsetCoral, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (pin1.length !in 4..6) {
                    err = if (lang == "BN") "PIN অবশ্যই ৪ থেকে ৬ সংখ্যার হতে হবে" else "PIN must be 4 to 6 digits"
                } else if (pin1 != pin2) {
                    err = if (lang == "BN") "দুটি PIN মেলেনি!" else "PINs do not match!"
                } else {
                    onPinConfirmed(pin1)
                }
            }) {
                Text(Strings.get(lang, "save"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get(lang, "cancel")) }
        }
    )
}

@Composable
fun RestoreBackupDialog(
    repository: MediRouteRepository,
    lang: String,
    onDismiss: () -> Unit,
    onRestored: (MediRouteDatabase) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    var validatedDb by remember { mutableStateOf<MediRouteDatabase?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(Strings.get(lang, "restore_backup")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (validatedDb == null) {
                    OutlinedTextField(
                        value = rawText,
                        onValueChange = {
                            rawText = it
                            errorText = null
                        },
                        placeholder = { Text(Strings.get(lang, "paste_backup_hint")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (errorText != null) {
                        Text(errorText!!, color = SunsetCoral, fontSize = 12.sp)
                    }
                } else {
                    Text(
                        text = Strings.get(lang, "restore_confirm"),
                        color = SolarAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Markets: ${validatedDb!!.markets.size} | Pharmacies: ${validatedDb!!.pharmacies.size} | Work Days: ${validatedDb!!.workEntries.size}",
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            if (validatedDb == null) {
                Button(onClick = {
                    try {
                        validatedDb = repository.parseJsonToDatabase(rawText.trim())
                    } catch (e: Exception) {
                        errorText = Strings.get(lang, "restore_invalid")
                    }
                }) {
                    Text(if (lang == "BN") "যাচাই করুন" else "Validate")
                }
            } else {
                Button(
                    onClick = { onRestored(validatedDb!!) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color(0xFF002112))
                ) {
                    Text(Strings.get(lang, "confirm"))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.get(lang, "cancel")) }
        }
    )
}
