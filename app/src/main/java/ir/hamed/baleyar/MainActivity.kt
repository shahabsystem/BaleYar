package ir.hamed.baleyar

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.app.DownloadManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

private val Bg = Color(0xFF080F1E)
private val Panel = Color(0xFF121D31)
private val Cyan = Color(0xFF24D6C5)
private val Muted = Color(0xFF9BAAC2)
private val VazirFont = FontFamily(Font(R.font.vazir_light, FontWeight.Light))

/** Store API credentials encrypted using AndroidX Security Crypto (AES-256-GCM). */
private object ApiCredentialStore {
    private const val PREFS_FILE = "baleyar_secure_api_settings"
    private const val KEY_PROVIDER = "provider"
    private const val KEY_BASE_URL = "base_url"
    private const val KEY_MODEL = "model"
    private const val KEY_API_KEY = "api_key"

    private fun prefs(context: Context) = EncryptedSharedPreferences.create(
        context,
        PREFS_FILE,
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun load(context: Context): Map<String, String> {
        val p = prefs(context)
        return mapOf(
            KEY_PROVIDER to (p.getString(KEY_PROVIDER, "OpenRouter (رایگان‌های محدود)") ?: "OpenRouter (رایگان‌های محدود)"),
            KEY_BASE_URL to (p.getString(KEY_BASE_URL, "https://openrouter.ai/api/v1") ?: "https://openrouter.ai/api/v1"),
            KEY_MODEL to (p.getString(KEY_MODEL, "openrouter/free") ?: "openrouter/free"),
            KEY_API_KEY to (p.getString(KEY_API_KEY, "") ?: "")
        )
    }

    fun save(context: Context, provider: String, baseUrl: String, model: String, apiKey: String) {
        prefs(context).edit()
            .putString(KEY_PROVIDER, provider.trim())
            .putString(KEY_BASE_URL, baseUrl.trim())
            .putString(KEY_MODEL, model.trim())
            .putString(KEY_API_KEY, apiKey.trim())
            .apply()
    }

    fun deleteApiKey(context: Context) {
        prefs(context).edit().remove(KEY_API_KEY).apply()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(primary = Cyan, background = Bg, surface = Panel, onBackground = Color(0xFFF4F7FC), onSurface = Color(0xFFF4F7FC)),
                typography = Typography().let { t ->
                    t.copy(
                        displayLarge = t.displayLarge.copy(fontFamily = VazirFont),
                        displayMedium = t.displayMedium.copy(fontFamily = VazirFont),
                        displaySmall = t.displaySmall.copy(fontFamily = VazirFont),
                        headlineLarge = t.headlineLarge.copy(fontFamily = VazirFont),
                        headlineMedium = t.headlineMedium.copy(fontFamily = VazirFont),
                        headlineSmall = t.headlineSmall.copy(fontFamily = VazirFont),
                        titleLarge = t.titleLarge.copy(fontFamily = VazirFont),
                        titleMedium = t.titleMedium.copy(fontFamily = VazirFont),
                        titleSmall = t.titleSmall.copy(fontFamily = VazirFont),
                        bodyLarge = t.bodyLarge.copy(fontFamily = VazirFont),
                        bodyMedium = t.bodyMedium.copy(fontFamily = VazirFont),
                        bodySmall = t.bodySmall.copy(fontFamily = VazirFont),
                        labelLarge = t.labelLarge.copy(fontFamily = VazirFont),
                        labelMedium = t.labelMedium.copy(fontFamily = VazirFont),
                        labelSmall = t.labelSmall.copy(fontFamily = VazirFont)
                    )
                }
            ) {
                BaleYarHome(onNotificationAccess = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) })
            }
        }
    }
}

@Composable
private fun BaleYarHome(onNotificationAccess: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    Surface(Modifier.fillMaxSize(), color = Bg) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SmartToy, null, tint = Cyan, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("بله‌یار", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("دستیار هوشمند پاسخگویی", color = Muted, fontSize = 12.sp)
                }
            }
            NavigationBar(containerColor = Panel) {
                NavigationBarItem(selected = page == 0, onClick = { page = 0 }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("خانه") })
                NavigationBarItem(selected = page == 1, onClick = { page = 1 }, icon = { Icon(Icons.Rounded.Psychology, null) }, label = { Text("هوش مصنوعی") })
                NavigationBarItem(selected = page == 2, onClick = { page = 2 }, icon = { Icon(Icons.Rounded.HelpOutline, null) }, label = { Text("کمک") })
                NavigationBarItem(selected = page == 3, onClick = { page = 3 }, icon = { Icon(Icons.Rounded.Settings, null) }, label = { Text("تنظیمات") })
            }
            when (page) {
                0 -> HomePage(onNotificationAccess)
                1 -> AiPage()
                2 -> HelpPage()
                else -> SettingsPage()
            }
        }
    }
}

@Composable private fun HomePage(onNotificationAccess: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StatusCard("وضعیت اتصال بله", "برای آزمایش پاسخ سریع، دسترسی اعلان‌ها را فعال کن.", "فعال‌سازی دسترسی", onNotificationAccess)
        InfoCard("وضعیت پاسخ خودکار", "در این نسخه ارسال خودکار هنوز غیرفعال است؛ ابتدا باید روی اعلان واقعی بله وجود گزینه پاسخ سریع بررسی شود.")
        InfoCard("شروع سریع", "۱. دسترسی اعلان را فعال کن.\n۲. از حساب دیگری یک پیام آزمایشی بفرست.\n۳. در Logcat عبارت BaleYarProbe را جستجو کن.")
        Text("نسخه ۰.۲.۰ • مدل محلی آزمایشی • سازگار با Android 11 به بالا", color = Muted, fontSize = 11.sp)
    }
}

@Composable private fun AiPage() {
    val context = LocalContext.current
    val saved = remember { ApiCredentialStore.load(context) }
    var selected by remember { mutableStateOf(saved["provider"] ?: "OpenRouter (رایگان‌های محدود)") }
    var baseUrl by remember { mutableStateOf(saved["base_url"] ?: "https://openrouter.ai/api/v1") }
    var model by remember { mutableStateOf(saved["model"] ?: "openrouter/free") }
    var key by remember { mutableStateOf(saved["api_key"] ?: "") }
    var showKey by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("هوش مصنوعی محلی و آفلاین", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        val localReady = remember { mutableStateOf(LocalModelManager.isInstalled(context)) }
        var modelProgress by remember { mutableIntStateOf(0) }
        var localPrompt by remember { mutableStateOf("سلام، قیمت و موجودی این محصول رو می‌فرمایید؟") }
        var localAnswer by remember { mutableStateOf("") }
        var localStatus by remember { mutableStateOf(if (localReady.value) "مدل روی گوشی نصب است؛ برای تولید پاسخ نیازی به اینترنت نیست." else "برای بار اول باید فایل مدل حدود ۵۰۰ مگابایت دانلود شود.") }
        var localBusy by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        if (!localReady.value) {
            Button(onClick = { runCatching { LocalModelManager.startDownload(context); localStatus = "دانلود شروع شد؛ اعلان دانلود اندروید وضعیت را نشان می‌دهد." }.onFailure { localStatus = "شروع دانلود ناموفق: ${it.localizedMessage}" } }, modifier = Modifier.fillMaxWidth()) { Text("دانلود و نصب خودکار مدل کوچک (حدود ۵۰۰ مگابایت)") }
            OutlinedButton(onClick = { modelProgress = LocalModelManager.progress(context); val st = LocalModelManager.status(context); if (st == DownloadManager.STATUS_SUCCESSFUL) { localReady.value = LocalModelManager.isInstalled(context); localStatus = if (localReady.value) "مدل با موفقیت نصب شد؛ اکنون آماده پاسخ‌سازی آفلاین است." else "فایل مدل کامل نیست؛ دانلود را دوباره انجام بده." } else if (st == DownloadManager.STATUS_FAILED) localStatus = "دانلود هنوز شروع نشده یا ناموفق است." else localStatus = "در حال دانلود: ${modelProgress}%" }, modifier = Modifier.fillMaxWidth()) { Text("بررسی وضعیت دانلود") }
        } else {
            OutlinedTextField(localPrompt, { localPrompt = it }, label = { Text("پیام آزمایشی مشتری") }, modifier = Modifier.fillMaxWidth())
            Button(enabled = !localBusy, onClick = { localBusy = true; localAnswer = ""; scope.launch { try { localAnswer = LocalAiService.reply(context, localPrompt); localStatus = "پاسخ با مدل روی خود گوشی ساخته شد." } catch (e: Exception) { localStatus = "خطای مدل محلی: ${e.localizedMessage ?: "نامشخص"}" } finally { localBusy = false } } }, modifier = Modifier.fillMaxWidth()) { Text(if (localBusy) "در حال تولید پاسخ…" else "تولید پاسخ آفلاین آزمایشی") }
            if (localAnswer.isNotBlank()) InfoCard("پاسخ پیشنهادی AI", localAnswer)
        }
        Text(localStatus, color = Cyan, fontSize = 13.sp)
        InfoCard("مدل و مصرف حافظه", "Qwen2.5-0.5B-Instruct با کوانتایز Q4_K_M؛ فایل مدل جدا از APK و در فضای خصوصی برنامه ذخیره می‌شود. موتور محلی llama.cpp، پنجره متن ۲۰۴۸ و دو رشته CPU تنظیم شده تا فشار حافظه و پردازنده محدود بماند. کیفیت پاسخ فارسی باید روی پیام‌های واقعی فروشگاه ارزیابی شود.")
        Divider(color = Muted.copy(alpha = .3f))
        Text("سرویس‌های ابری (اختیاری)", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        listOf("OpenRouter (رایگان‌های محدود)", "Google Gemini", "Groq", "سرویس دلخواه (سازگار با OpenAI)", "Ollama (پیشرفته / رایانه محلی)").forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected == item, onClick = {
                    selected = item
                    when (item) {
                        "Google Gemini" -> { baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai/"; model = "gemini-2.0-flash" }
                        "Groq" -> { baseUrl = "https://api.groq.com/openai/v1"; model = "llama-3.3-70b-versatile" }
                        "OpenRouter (رایگان‌های محدود)" -> { baseUrl = "https://openrouter.ai/api/v1"; model = "openrouter/free" }
                    }
                })
                Text(item, fontSize = 14.sp)
            }
        }
        OutlinedTextField(baseUrl, { baseUrl = it }, label = { Text("آدرس API") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(model, { model = it }, label = { Text("نام مدل") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            value = key,
            onValueChange = { key = it; status = "" },
            label = { Text("کلید API") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = { TextButton(onClick = { showKey = !showKey }) { Text(if (showKey) "پنهان" else "نمایش") } }
        )
        Button(onClick = {
            runCatching { ApiCredentialStore.save(context, selected, baseUrl, model, key) }
                .onSuccess { status = "تنظیمات و کلید API به‌صورت رمزگذاری‌شده روی دستگاه ذخیره شد." }
                .onFailure { status = "ذخیره‌سازی ناموفق بود: ${it.localizedMessage ?: "خطای نامشخص"}" }
        }, modifier = Modifier.fillMaxWidth()) { Text("ذخیره امن تنظیمات و کلید") }
        OutlinedButton(onClick = {
            runCatching { ApiCredentialStore.deleteApiKey(context); key = "" }
                .onSuccess { status = "کلید API از حافظهٔ رمزگذاری‌شده حذف شد." }
                .onFailure { status = "حذف کلید ناموفق بود: ${it.localizedMessage ?: "خطای نامشخص"}" }
        }, modifier = Modifier.fillMaxWidth()) { Text("حذف کلید ذخیره‌شده") }
        if (status.isNotBlank()) Text(status, color = if (status.contains("ناموفق")) Color(0xFFFF8A80) else Cyan, fontSize = 13.sp)
        InfoCard("امنیت کلید", "کلید API در فایل تنظیمات رمزگذاری‌شده با AndroidX Security Crypto ذخیره می‌شود (کلید اصلی AES-256-GCM و رمزگذاری مقدار AES-256-GCM). کلید به‌صورت متن ساده در SharedPreferences نگهداری نمی‌شود. با این حال، روی دستگاه روت‌شده یا هنگام اجرای برنامه، امنیت مطلق تضمین نمی‌شود.")
        InfoCard("راهنما", "برای گزینه‌های رایگان نیز معمولاً ساخت حساب و دریافت کلید لازم است. رایگان بودن به معنی نامحدود بودن نیست؛ سهمیه و مدل‌ها ممکن است تغییر کنند. در این نسخه، ذخیرهٔ امن کلید اضافه شده اما اتصال عملی تولید پاسخ AI و ارسال خودکار هنوز پیاده‌سازی نشده است.")
    }
}

@Composable private fun HelpPage() {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("راهنمای بله‌یار", fontWeight = FontWeight.Bold, fontSize = 20.sp)
        InfoCard("۱. OpenRouter؛ گزینه شروع", "به openrouter.ai بروید، حساب بسازید و از بخش API Keys کلید بسازید. آدرس API برابر https://openrouter.ai/api/v1 است. مدل openrouter/free مدل رایگان موجود را انتخاب می‌کند؛ سهمیه روزانه و محدودیت سرعت دارد.")
        LinkButton("باز کردن OpenRouter", "https://openrouter.ai/keys") { openPage(context, it) }
        InfoCard("۲. Google Gemini", "به Google AI Studio بروید، با حساب گوگل وارد شوید و گزینه Get API key را انتخاب کنید. سهمیه رایگان، دسترسی منطقه‌ای و محدودیت‌ها تابع شرایط روز گوگل است.")
        LinkButton("باز کردن Google AI Studio", "https://aistudio.google.com/apikey") { openPage(context, it) }
        InfoCard("۳. Groq", "در console.groq.com حساب بسازید و از API Keys کلید دریافت کنید. آدرس سازگار با OpenAI: https://api.groq.com/openai/v1 . محدودیت‌های پلن رایگان را در داشبورد بررسی کنید.")
        LinkButton("باز کردن پنل Groq", "https://console.groq.com/keys") { openPage(context, it) }
        InfoCard("۴. Ollama؛ برای کاربران حرفه‌ای", "Ollama معمولاً روی رایانه نصب می‌شود و گوشی از طریق شبکه محلی به آن وصل می‌شود. اجرای مدل روی گوشی‌های عادی ممکن است سنگین باشد و برای شروع پیشنهاد نمی‌شود.")
        LinkButton("وب‌سایت Ollama", "https://ollama.com/") { openPage(context, it) }
        InfoCard("دریافت API ربات بله", "راهنمای توسعه‌دهندگان بله را بررسی کنید. توکن API مربوط به ربات است و به حساب شخصی تعلق ندارد. دریافت توکن ربات، دسترسی API به حساب شخصی ایجاد نمی‌کند. برای حساب شخصی در این نسخه فقط بررسی اعلان و قابلیت پاسخ سریع انجام می‌شود.")
        LinkButton("مستندات توسعه‌دهندگان بله", "https://dev.bale.ai/") { openPage(context, it) }
        InfoCard("امنیت", "متن پیام برای تولید پاسخ به سرویس انتخاب‌شده ارسال می‌شود. اطلاعات حساس، رمزها و کدهای یک‌بارمصرف را ارسال نکنید. پاسخ خودکار را ابتدا با نظارت انسانی آزمایش کنید.")
        Divider(color = Muted.copy(alpha = .3f))
        Text("حمایت از توسعه بله‌یار", fontWeight = FontWeight.Bold)
        LinkButton("حمایت از طریق کافی‌بده", "https://coffeebede.com/shahabsystem") { openPage(context, it) }
        LinkButton("حمایت از طریق ریمیت", "https://reymit.ir/shahabsystem") { openPage(context, it) }
        InfoCard("تبلیغات", "محل بنر آنلاین در انتهای این صفحه رزرو شده است. اتصال به سرویس دریافت تنظیمات بنر و پنهان‌سازی خودکار هنگام قطع اینترنت در مرحله بعد اضافه می‌شود.")
    }
}

@Composable private fun SettingsPage() {
    var fontScale by remember { mutableFloatStateOf(1f) }
    var accent by remember { mutableStateOf("فیروزه‌ای") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("تنظیمات ظاهری", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("اندازه نوشته: ${(fontScale * 100).toInt()}٪", color = Muted)
        Slider(value = fontScale, onValueChange = { fontScale = it }, valueRange = .85f..1.25f)
        Text("رنگ اصلی")
        listOf("فیروزه‌ای", "آبی", "بنفش", "سبز").forEach { c -> Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(accent == c, { accent = c }); Text(c) } }
        InfoCard("سفارشی‌سازی بیشتر", "انتخاب رنگ پنجره‌ها، ذخیره تنظیمات، فونت وزیرمتن و تنظیمات بنر در به‌روزرسانی بعدی کامل می‌شوند.")
    }
}

@Composable private fun StatusCard(title: String, subtitle: String, action: String, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = Muted, fontSize = 13.sp)
        Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(action) }
    }
}
@Composable private fun InfoCard(title: String, body: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold); Text(body, color = Muted, fontSize = 13.sp, lineHeight = 20.sp)
    }
}
@Composable private fun LinkButton(label: String, url: String, onOpen: (String) -> Unit) {
    OutlinedButton(onClick = { onOpen(url) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
}
private fun openPage(context: android.content.Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}
