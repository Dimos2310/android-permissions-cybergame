package com.slot.androidpermissions.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import android.os.Handler
import android.os.Looper
import java.util.Locale

class SpeechManager(context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context, this)
    
    private var _isInitialized by mutableStateOf(false)
    val isInitialized: Boolean get() = _isInitialized
    
    private val mainHandler = Handler(Looper.getMainLooper())

    var isSoundEnabled by mutableStateOf(true)
        private set

    var currentTextBeingSpoken by mutableStateOf<String?>(null)
        private set

    var currentWordRange by mutableStateOf<Pair<Int, Int>?>(null)
        private set

    fun toggleSound() {
        isSoundEnabled = !isSoundEnabled
        if (!isSoundEnabled) {
            stop()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            _isInitialized = true
            setupProgressListener()
            // Silent warm-up to load voice libraries and audio track buffers before first actual speech
            tts?.speak(" ", TextToSpeech.QUEUE_FLUSH, null, "warmup")
        }
    }

    private fun setupProgressListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                if (utteranceId == currentTextBeingSpoken?.hashCode()?.toString()) {
                    mainHandler.post {
                        currentTextBeingSpoken = null
                        currentWordRange = null
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId == currentTextBeingSpoken?.hashCode()?.toString()) {
                    mainHandler.post {
                        currentTextBeingSpoken = null
                        currentWordRange = null
                    }
                }
            }

            override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                if (utteranceId == currentTextBeingSpoken?.hashCode()?.toString()) {
                    mainHandler.post {
                        currentWordRange = Pair(start, end)
                    }
                }
            }
        })
    }

    fun speak(text: String, language: Language) {
        android.util.Log.d("SpeechManager", "speak text='$text' isSoundEnabled=$isSoundEnabled isInitialized=$isInitialized")
        if (!isSoundEnabled || !isInitialized) return
        
        currentTextBeingSpoken = text
        currentWordRange = null
        val utteranceId = text.hashCode().toString()
        
        val locale = if (language == Language.EL) {
            Locale.forLanguageTag("el-GR")
        } else {
            Locale.US
        }
        
        tts?.apply {
            this.language = locale
            val result = speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            android.util.Log.d("SpeechManager", "speak result=$result")
        }
    }

    fun stop(associatedText: String? = null) {
        if (associatedText == null || currentTextBeingSpoken == associatedText) {
            tts?.stop()
            currentTextBeingSpoken = null
            currentWordRange = null
        }
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
    }
}

val LocalSpeechManager = staticCompositionLocalOf<SpeechManager> {
    error("No SpeechManager provided")
}

@Composable
fun rememberHighlightedText(
    text: String,
    speechText: String,
    rangeOffset: Int = 0,
    highlightColor: Color = Color(0xFF00E5FF) // CyberCyan
): AnnotatedString {
    val speechManager = LocalSpeechManager.current
    return remember(text, speechText, speechManager.currentTextBeingSpoken, speechManager.currentWordRange) {
        buildAnnotatedString {
            val isThisTextBeingSpoken = speechManager.currentTextBeingSpoken == speechText
            val range = speechManager.currentWordRange
            
            if (isThisTextBeingSpoken && range != null) {
                val start = range.first - rangeOffset
                val end = range.second - rangeOffset
                
                if (start >= 0 && end <= text.length && start < end) {
                    // Before highlight
                    if (start > 0) {
                        append(text.substring(0, start))
                    }
                    // Highlighted word
                    withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold)) {
                        append(text.substring(start, end))
                    }
                    // After highlight
                    if (end < text.length) {
                        append(text.substring(end))
                    }
                } else {
                    append(text)
                }
            } else {
                append(text)
            }
        }
    }
}
