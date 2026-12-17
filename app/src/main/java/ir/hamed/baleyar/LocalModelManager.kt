package ir.hamed.baleyar

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import java.io.File

/** Download a small Qwen GGUF into private app storage. Model is not bundled in the APK. */
object LocalModelManager {
    const val MODEL_NAME = "Qwen2.5-0.5B-Instruct-Q4_K_M.gguf"
    const val MODEL_URL = "https://huggingface.co/bartowski/Qwen2.5-0.5B-Instruct-GGUF/resolve/main/Qwen2.5-0.5B-Instruct-Q4_K_M.gguf"
    private const val PREFS = "local_model"
    private const val DOWNLOAD_ID = "download_id"

    fun modelFile(context: Context) = File(context.getExternalFilesDir(null) ?: context.filesDir, MODEL_NAME)
    fun isInstalled(context: Context) = modelFile(context).exists() && modelFile(context).length() > 400_000_000L

    fun startDownload(context: Context): Long {
        val destination = modelFile(context)
        destination.parentFile?.mkdirs()
        if (destination.exists()) destination.delete()
        val request = DownloadManager.Request(Uri.parse(MODEL_URL))
            .setTitle("بله‌یار: دریافت مدل هوش مصنوعی")
            .setDescription("مدل Qwen کوچک برای پاسخ‌سازی روی گوشی")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(context, null, MODEL_NAME)
        val id = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putLong(DOWNLOAD_ID, id).apply()
        return id
    }

    fun status(context: Context): Int {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(DOWNLOAD_ID, -1)
        if (id < 0) return DownloadManager.STATUS_FAILED
        val cursor = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).query(DownloadManager.Query().setFilterById(id))
        cursor.use { if (!it.moveToFirst()) return DownloadManager.STATUS_FAILED
            return it.getInt(it.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) }
    }

    fun progress(context: Context): Int {
        val id = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(DOWNLOAD_ID, -1)
        if (id < 0) return 0
        val cursor = (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).query(DownloadManager.Query().setFilterById(id))
        cursor.use { if (!it.moveToFirst()) return 0
            val total = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
            val got = it.getLong(it.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
            return if (total > 0) ((got * 100) / total).toInt().coerceIn(0, 100) else 0 }
    }
}
