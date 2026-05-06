package com.example.emgrehabgame.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun ResultScreen(
    recordId: String,
    score: Int,
    hit: Int,
    miss: Int,
    avgEmg: Int,
    maxEmg: Int,
    durationSec: Int,
    onFeedback: () -> Unit,
    onBackToPatients: () -> Unit
) {
    val total = hit + miss
    val accuracy = if (total > 0) {
        ((hit.toFloat() / total.toFloat()) * 100f).toInt()
    } else {
        0
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1620))
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "수행 결과",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Fake EMG 테스트 결과입니다.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFB0BEC5)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF172A38)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "Record ID",
                        color = Color(0xFF90A4AE),
                        style = MaterialTheme.typography.labelMedium
                    )

                    Text(
                        text = recordId,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    ResultMetricRow(
                        label1 = "Score",
                        value1 = score.toString(),
                        label2 = "Hit",
                        value2 = hit.toString()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ResultMetricRow(
                        label1 = "Miss",
                        value1 = miss.toString(),
                        label2 = "Accuracy",
                        value2 = "$accuracy%"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ResultMetricRow(
                        label1 = "Avg EMG",
                        value1 = avgEmg.toString(),
                        label2 = "Max EMG",
                        value2 = maxEmg.toString()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ResultMetricRow(
                        label1 = "Duration",
                        value1 = "${durationSec}s",
                        label2 = "Upload",
                        value2 = "TEST"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF10232F)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "현재 테스트 범위",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "현재는 Bluetooth, CameraX, MediaPipe, 녹화, 서버 업로드를 제외하고 앱 화면 흐름과 게임 판정 로직만 검증하는 단계입니다.",
                        color = Color(0xFFCFD8DC),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBackToPatients,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("환자 목록으로 돌아가기")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onFeedback,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("피드백 화면 보기")
            }
        }
    }
}

@Composable
private fun ResultMetricRow(
    label1: String,
    value1: String,
    label2: String,
    value2: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ResultMetricCard(
            label = label1,
            value = value1,
            modifier = Modifier.weight(1f)
        )

        ResultMetricCard(
            label = label2,
            value = value2,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ResultMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF243746)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = label,
                color = Color(0xFFB0BEC5),
                style = MaterialTheme.typography.labelMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview(
    name = "Result Screen Preview",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun ResultScreenPreview() {
    MaterialTheme {
        ResultScreen(
            recordId = "local-test-123456789",
            score = 700,
            hit = 7,
            miss = 2,
            avgEmg = 612,
            maxEmg = 842,
            durationSec = 30,
            onFeedback = {},
            onBackToPatients = {}
        )
    }
}