package com.pipandswap.app.kids

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Reads Kids Zone text aloud with the phone's built-in voice (no audio files needed). */
class Speaker(context: Context) : TextToSpeech.OnInitListener {
    private var ready = false
    private var pending: String? = null
    private val tts = TextToSpeech(context.applicationContext, this)

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        if (ready) {
            tts.language = Locale.US
            tts.setPitch(1.25f)
            tts.setSpeechRate(0.9f)
            pending?.let { say(it) }
            pending = null
        }
    }

    fun say(text: String) {
        if (!ready) {
            pending = text
            return
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pipandswap")
    }

    fun stop() {
        pending = null
        if (ready) tts.stop()
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}
