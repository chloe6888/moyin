package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.Locale

private const val TAG = "AudioCoachEngine"

data class RecordedClip(
    val file: File,
    val durationMs: Long,
    val peakAmplitude: Int
)

class AudioCoachEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null

    private var recordingFile: File? = null
    private var recordingStartMs: Long = 0L
    private var peakAmplitudeRecorded: Int = 0

    private val _isTtsReady = MutableStateFlow(false)
    val isTtsReady: StateFlow<Boolean> = _isTtsReady.asStateFlow()

    private val _isSpeakingDemo = MutableStateFlow(false)
    val isSpeakingDemo: StateFlow<Boolean> = _isSpeakingDemo.asStateFlow()

    private val _isPlayingUserAudio = MutableStateFlow(false)
    val isPlayingUserAudio: StateFlow<Boolean> = _isPlayingUserAudio.asStateFlow()

    private val _ttsNotice = MutableStateFlow<String?>(null)
    val ttsNotice: StateFlow<String?> = _ttsNotice.asStateFlow()

    init {
        initTts()
    }

    private fun initTts() {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        _ttsNotice.value = "当前设备未安装中文语音包，请在系统设置中启用中文朗读引擎。"
                        _isTtsReady.value = false
                    } else {
                        _isTtsReady.value = true
                        _ttsNotice.value = null
                    }
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeakingDemo.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeakingDemo.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeakingDemo.value = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeakingDemo.value = false
                        }
                    })
                } else {
                    _ttsNotice.value = "系统语音朗读初始化失败，可先专注口型图解与录音回放。"
                    _isTtsReady.value = false
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "TTS init error", e)
            _ttsNotice.value = "语音引擎暂不可用。"
        }
    }

    fun speakDemo(text: String, slowMode: Boolean) {
        stopPlayback()
        val engine = tts
        if (engine == null || !_isTtsReady.value) {
            _ttsNotice.value = "设备中文朗读暂未就绪，请检查系统文字转语音（TTS）设置。"
            return
        }
        try {
            engine.setSpeechRate(if (slowMode) 0.68f else 0.98f)
            engine.setPitch(1.0f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "demo_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.e(TAG, "speakDemo failed", e)
            _isSpeakingDemo.value = false
        }
    }

    fun stopDemo() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeakingDemo.value = false
    }

    fun startRecording(): Result<File> {
        stopDemo()
        stopPlayback()
        releaseRecorder()
        cleanupOldRecordings(keepCount = 2)
        return try {
            val outFile = File(context.cacheDir, "moyun_recording_${System.currentTimeMillis()}.m4a")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordingFile = outFile
            recordingStartMs = System.currentTimeMillis()
            peakAmplitudeRecorded = 0
            Result.success(outFile)
        } catch (e: Exception) {
            Log.e(TAG, "startRecording failed", e)
            releaseRecorder()
            Result.failure(e)
        }
    }

    fun pollAmplitudeNormalized(): Float {
        val raw = try {
            mediaRecorder?.maxAmplitude ?: 0
        } catch (_: Exception) {
            0
        }
        if (raw > peakAmplitudeRecorded) {
            peakAmplitudeRecorded = raw
        }
        return (raw / 14000f).coerceIn(0.06f, 1.0f)
    }

    fun stopRecording(): Result<RecordedClip> {
        val recorder = mediaRecorder
        val file = recordingFile
        val duration = (System.currentTimeMillis() - recordingStartMs).coerceAtLeast(0L)
        if (recorder == null || file == null) {
            return Result.failure(IllegalStateException("当前未处于录音状态"))
        }
        return try {
            recorder.stop()
            releaseRecorder()
            Result.success(
                RecordedClip(
                    file = file,
                    durationMs = duration,
                    peakAmplitude = peakAmplitudeRecorded
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "stopRecording failed", e)
            releaseRecorder()
            Result.failure(e)
        }
    }

    fun cancelRecording() {
        releaseRecorder()
        recordingFile?.delete()
        recordingFile = null
    }

    fun playUserRecording(file: File) {
        stopDemo()
        stopPlayback()
        if (!file.exists() || file.length() == 0L) {
            _ttsNotice.value = "当前暂无可回放的录音文件，请重新录音后再试。"
            return
        }
        try {
            val player = MediaPlayer()
            player.setDataSource(file.absolutePath)
            player.setOnCompletionListener {
                stopPlayback()
            }
            player.setOnErrorListener { _, _, _ ->
                stopPlayback()
                true
            }
            player.prepare()
            mediaPlayer = player
            _isPlayingUserAudio.value = true
            player.start()
        } catch (e: Exception) {
            Log.e(TAG, "playUserRecording failed", e)
            stopPlayback()
        }
    }

    fun stopPlayback() {
        val player = mediaPlayer
        mediaPlayer = null
        _isPlayingUserAudio.value = false
        if (player != null) {
            try {
                if (player.isPlaying) {
                    player.stop()
                }
            } catch (_: Exception) {
            }
            try {
                player.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun cleanupOldRecordings(keepCount: Int) {
        try {
            val files = context.cacheDir.listFiles { _, name ->
                name.startsWith("moyun_recording_") && name.endsWith(".m4a")
            } ?: return
            if (files.size <= keepCount) return
            files.sortedByDescending { it.lastModified() }
                .drop(keepCount)
                .forEach { it.delete() }
        } catch (e: Exception) {
            Log.w(TAG, "cleanupOldRecordings skipped", e)
        }
    }

    private fun releaseRecorder() {
        try {
            mediaRecorder?.reset()
        } catch (_: Exception) {
        }
        try {
            mediaRecorder?.release()
        } catch (_: Exception) {
        }
        mediaRecorder = null
    }

    fun release() {
        stopDemo()
        stopPlayback()
        releaseRecorder()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}
