package com.aura.ai.advanced.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Android system speech adapters. Device language/installed voices determine quality and availability. */
class AndroidSpeechController(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context, this)
    private var ready = false

    override fun onInit(status: Int) { ready = status == TextToSpeech.SUCCESS }

    fun speak(text: String, profile: VoiceProfile): Boolean {
        if (!ready || text.isBlank()) return false
        val engine = tts ?: return false
        val locale = Locale.forLanguageTag(profile.languageTag)
        if (engine.isLanguageAvailable(locale) < TextToSpeech.LANG_AVAILABLE) return false
        engine.language = locale
        profile.engineVoiceName?.let { wanted ->
            val selected = engine.voices?.firstOrNull { it.name == wanted && it.locale.language == locale.language }
                ?: return false
            engine.voice = selected
        }
        engine.setPitch(profile.pitch)
        engine.setSpeechRate(profile.speechRate)
        return engine.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), profile.id) == TextToSpeech.SUCCESS
    }

    /** Names of voices installed in the current Android TTS engine, suitable for the settings UI. */
    fun installedVoices(): List<String> = tts?.voices
        ?.filter { it.locale.language == "es" }
        ?.map { it.name }
        ?.sorted()
        .orEmpty()

    fun createRecognizer(): SpeechRecognizer? = if (SpeechRecognizer.isRecognitionAvailable(context)) {
        SpeechRecognizer.createSpeechRecognizer(context)
    } else null

    fun recognitionIntent(languageTag: String = "es-CL"): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }

    fun shutdown() { tts?.stop(); tts?.shutdown(); tts = null; ready = false }
}
