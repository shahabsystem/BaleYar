package ir.hamed.baleyar

import android.content.Context
import com.tensai.llamakt.ChatMessage
import com.tensai.llamakt.LlamaEngine
import com.tensai.llamakt.SamplingParams
import com.tensai.llamakt.chat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.toList

/** Small-memory local response generator. Model inference is performed fully on-device. */
object LocalAiService {
    private var engine: LlamaEngine? = null
    private const val CONTEXT = 2048

    suspend fun reply(context: Context, customerMessage: String, shopInfo: String = ""): String = withContext(Dispatchers.Default) {
        require(LocalModelManager.isInstalled(context)) { "مدل هنوز دریافت نشده است." }
        if (engine == null) {
            engine = LlamaEngine().also { it.load(path = LocalModelManager.modelFile(context).absolutePath, nGpuLayers = 0, nCtx = CONTEXT, nThreads = 2) }
        }
        val system = "تو دستیار پاسخگویی فروشگاه اینترنتی فارسی‌زبان هستی. فقط یک پاسخ کوتاه، مؤدبانه و طبیعی بنویس. " +
            "اطلاعات قیمت، موجودی، زمان ارسال یا مشخصات کالا را حدس نزن؛ اگر در اطلاعات فروشگاه نیست، سؤال روشن‌کننده بپرس. " +
            "پاسخ را فقط به متن مشتری بده و توضیح اضافه نکن. اطلاعات فروشگاه: $shopInfo"
        val tokens = engine!!.chat(listOf(ChatMessage("system", system), ChatMessage("user", customerMessage)),
            SamplingParams(nPredict = 140, temperature = 0.25f, topK = 30, topP = 0.85f)).toList()
        tokens.joinToString("").trim().take(1200)
    }

    fun close() { engine?.free(); engine = null }
}
