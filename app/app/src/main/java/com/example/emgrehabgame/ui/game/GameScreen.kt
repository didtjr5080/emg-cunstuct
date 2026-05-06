package com.example.emgrehabgame.ui.game

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private const val GAME_DURATION_MS = 30_000L
private const val EMG_THRESHOLD = 600
private const val TARGET_RADIUS = 72f
private const val CURSOR_RADIUS = 32f

@Composable
fun GameScreen(
    patientId: String,
    onFinish: (
        recordId: String,
        score: Int,
        hit: Int,
        miss: Int,
        avgEmg: Int,
        maxEmg: Int,
        durationSec: Int
    ) -> Unit
) {
    var cursor by remember { mutableStateOf(Offset(540f, 900f)) }
    var target by remember { mutableStateOf(Offset(540f, 520f)) }

    var score by remember { mutableIntStateOf(0) }
    var hit by remember { mutableIntStateOf(0) }
    var miss by remember { mutableIntStateOf(0) }

    var emgRaw by remember { mutableIntStateOf(0) }
    var emgSmooth by remember { mutableIntStateOf(0) }
    var clicked by remember { mutableStateOf(false) }

    var emgSum by remember { mutableLongStateOf(0L) }
    var emgCount by remember { mutableIntStateOf(0) }
    var maxEmg by remember { mutableIntStateOf(0) }

    var elapsedMs by remember { mutableLongStateOf(0L) }

    val recordId = remember {
        "local-test-${System.currentTimeMillis()}"
    }

    var running by remember { mutableStateOf(true) }

    fun finishGame() {
        if (!running) return

        running = false

        val avgEmg = if (emgCount > 0) {
            (emgSum / emgCount).toInt()
        } else {
            0
        }

        onFinish(
            recordId,
            score,
            hit,
            miss,
            avgEmg,
            maxEmg,
            GAME_DURATION_MS.toInt() / 1000
        )
    }

    LaunchedEffect(Unit) {
        val start = System.currentTimeMillis()

        while (running) {
            delay(100L)

            elapsedMs = System.currentTimeMillis() - start

            if (elapsedMs >= GAME_DURATION_MS) {
                finishGame()
                break
            }
        }
    }

    LaunchedEffect(Unit) {
        var smooth = 0f

        while (running) {
            delay(120L)

            val raw = if (Random.nextFloat() > 0.78f) {
                Random.nextInt(650, 900)
            } else {
                Random.nextInt(250, 560)
            }

            smooth = if (smooth == 0f) {
                raw.toFloat()
            } else {
                smooth * 0.75f + raw * 0.25f
            }

            emgRaw = raw
            emgSmooth = smooth.toInt()

            emgSum += emgSmooth.toLong()
            emgCount += 1

            if (emgSmooth > maxEmg) {
                maxEmg = emgSmooth
            }

            val isClick = emgSmooth >= EMG_THRESHOLD
            clicked = isClick

            if (isClick) {
                val distance = distance(cursor, target)
                val isHit = distance <= TARGET_RADIUS + CURSOR_RADIUS

                if (isHit) {
                    hit += 1
                    score += 100

                    target = Offset(
                        x = Random.nextInt(160, 920).toFloat(),
                        y = Random.nextInt(260, 1280).toFloat()
                    )
                } else {
                    miss += 1
                }

                delay(320L)
                clicked = false
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            running = false
        }
    }

    GameScreenContent(
        patientId = patientId,
        cursor = cursor,
        target = target,
        score = score,
        hit = hit,
        miss = miss,
        emgRaw = emgRaw,
        emgSmooth = emgSmooth,
        clicked = clicked,
        elapsedMs = elapsedMs,
        onCursorMove = { cursor = it },
        onFinishClick = {
            finishGame()
        }
    )
}

@Composable
private fun GameScreenContent(
    patientId: String,
    cursor: Offset,
    target: Offset,
    score: Int,
    hit: Int,
    miss: Int,
    emgRaw: Int,
    emgSmooth: Int,
    clicked: Boolean,
    elapsedMs: Long,
    onCursorMove: (Offset) -> Unit,
    onFinishClick: () -> Unit
) {
    val progress = (elapsedMs.toFloat() / GAME_DURATION_MS.toFloat()).coerceIn(0f, 1f)
    val remainingSec = ((GAME_DURATION_MS - elapsedMs).coerceAtLeast(0L) / 1000L).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1620))
            .padding(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF7F7F7)
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "EMG Rehab Game",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Patient ID: $patientId",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricText("Score", score.toString())
                    MetricText("Hit", hit.toString())
                    MetricText("Miss", miss.toString())
                    MetricText("Time", "${remainingSec}s")
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFF101F2A))
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        onCursorMove(change.position)
                    }
                }
        ) {
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val sx = size.width / 1080f
                val sy = size.height / 1600f

                val mappedTarget = Offset(
                    x = target.x * sx,
                    y = target.y * sy
                )

                val mappedCursor = Offset(
                    x = cursor.x.coerceIn(0f, 1080f) * sx,
                    y = cursor.y.coerceIn(0f, 1600f) * sy
                )

                drawCircle(
                    color = Color(0x44E53935),
                    radius = TARGET_RADIUS * 1.55f,
                    center = mappedTarget
                )

                drawCircle(
                    color = Color(0xFFE53935),
                    radius = TARGET_RADIUS,
                    center = mappedTarget
                )

                drawCircle(
                    color = if (clicked) Color(0x7700E676) else Color(0x5500BCD4),
                    radius = CURSOR_RADIUS * 2.3f,
                    center = mappedCursor
                )

                drawCircle(
                    color = if (clicked) Color(0xFF00E676) else Color(0xFF00BCD4),
                    radius = CURSOR_RADIUS,
                    center = mappedCursor
                )
            }

            Text(
                text = "드래그: 커서 이동\nFake EMG threshold 초과 시 자동 클릭",
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF172A38)
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp)
            ) {
                Text(
                    text = "수행 상태",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricTextDark("Raw", emgRaw.toString())
                    MetricTextDark("Smooth", emgSmooth.toString())
                    MetricTextDark("Threshold", EMG_THRESHOLD.toString())
                    MetricTextDark("Click", if (clicked) "ON" else "OFF")
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onFinishClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("게임 종료 및 기록 저장")
                }
            }
        }
    }
}

@Composable
private fun MetricText(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.DarkGray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = Color.Black
        )
    }
}

@Composable
private fun MetricTextDark(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.LightGray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White
        )
    }
}

private fun distance(a: Offset, b: Offset): Float {
    return hypot(
        x = a.x - b.x,
        y = a.y - b.y
    )
}

@Preview(
    name = "Game Screen Preview",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun GameScreenPreview() {
    MaterialTheme {
        GameScreenContent(
            patientId = "preview-patient",
            cursor = Offset(540f, 900f),
            target = Offset(540f, 520f),
            score = 300,
            hit = 3,
            miss = 1,
            emgRaw = 735,
            emgSmooth = 688,
            clicked = true,
            elapsedMs = 12_000L,
            onCursorMove = {},
            onFinishClick = {}
        )
    }
}