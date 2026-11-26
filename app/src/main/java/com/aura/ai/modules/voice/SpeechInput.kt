package com.aura.ai.modules.voice
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
/** Launch this intent from an Activity; recognition needs an installed Android speech service. */
object SpeechInput {
    fun recognitionIntent(languageTag: String = "es-CL"): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con AURA"); putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }
    fun isAvailable(context: Context): Boolean = context.packageManager.queryIntentActivities(recognitionIntent(), 0).isNotEmpty()
}
