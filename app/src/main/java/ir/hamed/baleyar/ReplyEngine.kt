package ir.hamed.baleyar

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object ReplyEngine {
    private val defaults = listOf(
        "سلام" to "سلام، وقتتون بخیر 🌷 چطور می‌تونم کمکتون کنم؟",
        "قیمت" to "سلام 🌷 لطفاً محصول موردنظرتون یا عکسش رو بفرستید تا قیمت و جزئیات رو خدمتتون اعلام کنم.",
        "موجود" to "برای بررسی موجودی لطفاً نام یا عکس محصول رو ارسال کنید 🌷",
        "ارسال" to "سفارش‌ها در اولین فرصت آماده و ارسال می‌شن. اگر شهر و محصول رو بفرمایید، جزئیات ارسال رو می‌گم.",
        "سفارش" to "برای ثبت سفارش لطفاً نام محصول، تعداد و آدرس ارسال رو پیام بدید. همکاران فروش پیگیری می‌کنن.",
        "ممنون" to "خواهش می‌کنم 🌸 خوشحالیم که در خدمتتون هستیم.",
        "خداحافظ" to "روز خوبی داشته باشید 🌷 هر زمان سوالی داشتید در خدمتتون هستیم."
    )

    fun defaultsText() = defaults.joinToString("\n") { "${it.first}|${it.second}" }

    fun standaloneReply(context: Context, message: String): String? {
        val entries = context.getSharedPreferences("baleyar", 0).getString("rules", defaultsText()) ?: defaultsText()
        val normalized = normalize(message)
        val rules = entries.lines().mapNotNull { line ->
            val p = line.split('|', limit = 2)
            if (p.size == 2 && p[0].isNotBlank() && p[1].isNotBlank()) p[0].trim() to p[1].trim() else null
        }
        val best = rules.filter { normalized.contains(normalize(it.first)) }.maxByOrNull { normalize(it.first).length }
        return best?.second ?: context.getSharedPreferences("baleyar", 0).getString("fallback", "سلام، پیام شما دریافت شد 🌷 در اولین فرصت پاسخ می‌دیم.")
    }

    fun aiReply(context: Context, message: String): String? {
        val p = context.getSharedPreferences("baleyar", 0)
        val endpoint = p.getString("ai_endpoint", "")?.trim().orEmpty()
        val key = p.getString("ai_key", "")?.trim().orEmpty()
        val model = p.getString("ai_model", "gpt-4o-mini")?.trim().orEmpty()
        if (endpoint.isBlank() || key.isBlank() || model.isBlank()) return null
        return try {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"; connectTimeout = 15000; readTimeout = 25000; doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $key")
            }
            val body = JSONObject().put("model", model).put("messages", org.json.JSONArray()
                .put(JSONObject().put("role", "system").put("content", "به فارسی و کوتاه و مودبانه به مشتری فروشگاه پاسخ بده. قیمت، موجودی یا زمان ارسال را حدس نزن؛ اگر اطلاعات نیست سوال کن. فقط متن پاسخ را بنویس."))
                .put(JSONObject().put("role", "user").put("content", message))).put("max_tokens", 160).toString()
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            if (conn.responseCode !in 200..299) return null
            JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim()
        } catch (_: Exception) { null }
    }

    private fun normalize(s: String) = s.lowercase().replace('ي','ی').replace('ك','ک').replace("‌", " ").replace("  ", " ").trim()
}
