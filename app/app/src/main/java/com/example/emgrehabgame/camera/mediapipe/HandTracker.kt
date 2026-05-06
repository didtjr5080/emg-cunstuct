package com.example.emgrehabgame.camera.mediapipe

import android.content.Context
import android.graphics.Bitmap
import com.example.emgrehabgame.camera.tracking.HandPoint
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

class HandTracker(context: Context) {
    private val landmarker: HandLandmarker = HandLandmarker.createFromOptions(
        context,
        HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("models/hand_landmarker.task").build())
            .setRunningMode(RunningMode.IMAGE)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.55f)
            .setMinTrackingConfidence(0.55f)
            .build()
    )

    fun detect(bitmap: Bitmap): HandPoint? {
        val result: HandLandmarkerResult = landmarker.detect(BitmapImageBuilder(bitmap).build())
        val hand = result.landmarks().firstOrNull() ?: return null
        val indexTip = hand.getOrNull(8) ?: hand.getOrNull(9) ?: return null
        return HandPoint(indexTip.x(), indexTip.y(), result.handedness().firstOrNull()?.firstOrNull()?.score())
    }
    fun close() = landmarker.close()
}
