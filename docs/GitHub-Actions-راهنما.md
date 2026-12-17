# راهنمای رفع مشکل دیده‌نشدن GitHub Actions

## محل فایل Workflow
باید دقیقاً این فایل در شاخه پیش‌فرض مخزن وجود داشته باشد:

`.github/workflows/android-apk.yml`

## آپلود از ZIP
1. ZIP را روی کامپیوتر استخراج کنید.
2. وارد پوشه `BaleYar_LocalAI_v0.2.0` شوید.
3. همه محتویات آن را به ریشه مخزن GitHub منتقل کنید؛ `.github` پوشه مخفی است و باید آن هم آپلود شود.
4. Commit روی شاخه `main` انجام دهید.
5. در تب Actions workflow با عنوان `BaleYar Android APK (Local Qwen AI)` باید نمایش داده شود.
6. از Run workflow آن را اجرا کنید یا یک Commit جدید روی main بزنید.
7. پس از موفقیت، در صفحه اجرای workflow بخش Artifacts فایل `BaleYar-LocalAI-debug-apk` را دانلود کنید.

## اگر صفحه Actions خالی است
- در Settings → Actions → General بررسی کنید Actions برای مخزن مجاز باشد.
- مطمئن شوید workflow در شاخه پیش‌فرض مخزن قرار دارد.
- مطمئن شوید فایل پسوند `.yml` یا `.yaml` دارد و در پوشه `.github/workflows` است.
- در صفحه Code به شاخه `main` بروید و مسیر فایل را باز کنید؛ وجود فایل در ZIP محلی کافی نیست.

## خطای glslc
Workflow ابتدا مسیر استاندارد `$ANDROID_NDK_HOME/shader-tools/glslc` را بررسی می‌کند و سپس در NDK جست‌وجو می‌کند. اگر پیدا نشود، build با پیام تشخیصی روشن متوقف می‌شود.

## حدود عملکرد
ساخت APK فقط موفقیت کامپایل را نشان می‌دهد؛ اجرای مدل GGUF و رفتار NotificationListener باید روی گوشی واقعی تست شود. نسخه فعلی پاسخ را از متن تست دستی تولید می‌کند و خودکار به Bale ارسال نمی‌کند.
