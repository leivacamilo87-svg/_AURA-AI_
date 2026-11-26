package com.aura.ai.modules.voice
import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale
/** Uses the Android device TTS engine; available voices depend on installed voice data. */
class SpeechOutput(context: Context, private val onReady: (Boolean) -> Unit = {}) : TextToSpeech.OnInitListener {
    private var engine: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false
    override fun onInit(status: Int) { ready = status == TextToSpeech.SUCCESS; if (ready) engine?.language = Locale("es", "ES"); onReady(ready) }
    fun speak(text: String, locale: Locale = Locale("es", "ES")) { if (ready) { engine?.language = locale; engine?.speak(text.take(3500), TextToSpeech.QUEUE_FLUSH, null, "aura-${System.currentTimeMillis()}") } }
    fun stop() { engine?.stop() }
    fun close() { engine?.stop(); engine?.shutdown(); engine = null; ready = false }
}
