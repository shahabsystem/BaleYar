package ir.hamed.baleyar

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("baleyar", MODE_PRIVATE) }
    private lateinit var mode: Spinner
    private lateinit var enabled: Switch
    private lateinit var pkg: EditText
    private lateinit var rules: EditText
    private lateinit var fallback: EditText
    private lateinit var endpoint: EditText
    private lateinit var model: EditText
    private lateinit var apiKey: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 18, 24); window.navigationBarColor = Color.rgb(10, 18, 24)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(10,18,24)); setPadding(22,18,22,22) }
        val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
        root.addView(label("بله‌یار | پاسخ‌گوی هوشمند پیام‌ها", 24, true))
        root.addView(label("نسخه ۰.۳ — پاسخ از طریق قابلیت پاسخ سریع اعلان بله", 14))
        enabled = Switch(this).apply { text = "فعال‌سازی پاسخ خودکار"; setTextColor(Color.WHITE); isChecked = prefs.getBoolean("enabled", false) }
        root.addView(enabled)
        root.addView(button("فعال‌کردن دسترسی اعلان اندروید") { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
        root.addView(label("حالت پاسخ‌گویی", 18, true))
        mode = Spinner(this).apply { adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("مستقل؛ پاسخ از فهرست قواعد", "هوش مصنوعی؛ API سازگار با OpenAI")) }
        mode.setSelection(if (prefs.getString("mode", "standalone") == "ai") 1 else 0); root.addView(mode)
        root.addView(label("شناسه بسته برنامه بله (در صورت تفاوت، اصلاح کنید)", 14))
        pkg = edit(prefs.getString("bale_package", "ir.nasim") ?: "ir.nasim"); root.addView(pkg)
        root.addView(label("قواعد پاسخ مستقل — هر خط: کلیدواژه|پاسخ (قابل ویرایش)", 16, true))
        rules = edit(prefs.getString("rules", ReplyEngine.defaultsText()) ?: ReplyEngine.defaultsText(), 8); root.addView(rules)
        root.addView(label("پاسخ پیش‌فرض وقتی کلیدواژه‌ای پیدا نشد", 14))
        fallback = edit(prefs.getString("fallback", "سلام، پیام شما دریافت شد 🌷 در اولین فرصت پاسخ می‌دیم.") ?: ""); root.addView(fallback)
        root.addView(label("تنظیمات حالت هوش مصنوعی (سرویس سازگار با OpenAI)", 18, true))
        root.addView(label("آدرس کامل API؛ نمونه: https://api.example.com/v1/chat/completions", 12))
        endpoint = edit(prefs.getString("ai_endpoint", "") ?: ""); root.addView(endpoint)
        root.addView(label("مدل", 12)); model = edit(prefs.getString("ai_model", "gpt-4o-mini") ?: ""); root.addView(model)
        root.addView(label("کلید API (روی گوشی ذخیره می‌شود؛ برای سرویس ابری)", 12)); apiKey = edit(prefs.getString("ai_key", "") ?: "", 1); apiKey.inputType = 129; root.addView(apiKey)
        root.addView(button("ذخیره تنظیمات") { save(); status.text = "تنظیمات ذخیره شد." })
        root.addView(label("راهنما و وضعیت", 18, true))
        root.addView(label("۱) حالت مستقل به اینترنت یا کلید API نیاز ندارد. قواعد را با قالب کلیدواژه|پاسخ وارد کنید.\n۲) حالت AI به API و اینترنت نیاز دارد؛ در صورت محدودیت دسترسی سرویس ممکن است پاسخ ندهد.\n۳) برای ارسال خودکار، اعلان بله باید اکشن پاسخ سریع (RemoteInput) داشته باشد.\n۴) ابتدا در حالت مستقل با یک حساب آزمایشی تست کنید؛ پاسخ خودکار ممکن است پیام نامناسب ارسال کند.\n۵) نام بسته بله در گوشی ممکن است متفاوت باشد؛ از تنظیمات برنامه یا لاگ آن قابل بررسی است.", 13))
        status = label("", 14); root.addView(status)
        root.addView(button("بازکردن تنظیمات برنامه‌ها / اعلان‌ها") { startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, "ir.nasim")) })
        root.addView(label("پاسخ خودکار فقط پیام‌های ورودی دارای متن و اکشن Reply را هدف می‌گیرد؛ اعلان‌های گروهی و اعلان‌های جاری را نادیده می‌گیرد.", 12))
    }

    private fun save() {
        prefs.edit().putBoolean("enabled", enabled.isChecked)
            .putString("mode", if (mode.selectedItemPosition == 1) "ai" else "standalone")
            .putString("bale_package", pkg.text.toString().trim())
            .putString("rules", rules.text.toString())
            .putString("fallback", fallback.text.toString())
            .putString("ai_endpoint", endpoint.text.toString().trim())
            .putString("ai_model", model.text.toString().trim())
            .putString("ai_key", apiKey.text.toString().trim()).apply()
    }
    private fun label(text: String, size: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size.toFloat(); setTextColor(Color.rgb(230,239,244)); if (bold) setTypeface(null, 1)
        setPadding(0, 12, 0, 8)
    }
    private fun edit(text: String, lines: Int = 1) = EditText(this).apply {
        setText(text); setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY); setBackgroundColor(Color.rgb(30,42,52)); setPadding(12,10,12,10)
        minLines = lines; if (lines > 1) gravity = Gravity.TOP
    }
    private fun button(text: String, action: () -> Unit) = Button(this).apply { this.text = text; setOnClickListener { action() } }
}
