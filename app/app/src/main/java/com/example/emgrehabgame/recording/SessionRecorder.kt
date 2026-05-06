package com.example.emgrehabgame.recording

import android.content.Context
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import java.io.File

class SessionRecorder(private val context: Context) {
    private var recording: Recording? = null
    fun videoCapture(): VideoCapture<Recorder> = VideoCapture.withOutput(Recorder.Builder().build())
    fun makeFile(recordId: String): File {
        val dir = File(context.filesDir, "local/session_videos").apply { mkdirs() }
        return File(dir, "$recordId.mp4")
    }
    fun start(capture: VideoCapture<Recorder>, file: File, onEvent: (VideoRecordEvent) -> Unit) {
        val output = FileOutputOptions.Builder(file).build()
        recording = capture.output.prepareRecording(context, output).withAudioEnabled().start(ContextCompat.getMainExecutor(context), onEvent)
    }
    fun stop() { recording?.stop(); recording = null }
}
