package com.setu.app.service

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Captures up to N seconds of audio (default 30) into the app cache.
 * Returns the recorded file when stopped, or null on error.
 */
class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var output: File? = null

    fun start(): File? {
        return try {
            val dir = File(context.cacheDir, "recordings").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
            val file = File(dir, "alert-$stamp.m4a")

            @Suppress("DEPRECATION")
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }

            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(64_000)
            mr.setAudioSamplingRate(22_050)
            mr.setOutputFile(file.absolutePath)
            mr.prepare()
            mr.start()

            recorder = mr
            output = file
            file
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start recording", t)
            release()
            null
        }
    }

    fun stop(): File? {
        val file = output
        return try {
            recorder?.apply {
                runCatching { stop() }
                runCatching { reset() }
                release()
            }
            recorder = null
            file
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to stop recording", t)
            release()
            file
        }
    }

    private fun release() {
        runCatching { recorder?.release() }
        recorder = null
    }

    companion object {
        private const val TAG = "AudioRecorder"
        const val DEFAULT_DURATION_MS = 30_000L
    }
}
