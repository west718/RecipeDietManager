package com.west.smartfridge

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AnimatedWelcomeScreen(onFinish: () -> Unit) {
    // 动画状态
    var scale by remember { mutableStateOf(0.5f) }
    var alpha by remember { mutableStateOf(0f) }
    var textAlpha by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        // ===== 入场动画：Logo 缩放 + 渐显（800ms）=====
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        ) { value, _ ->
            scale = 0.5f + value * 0.5f   // 0.5 → 1.0
            alpha = value                  // 0 → 1
        }

        // 文字延迟渐入（200ms）
        delay(200)
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600)
        ) { value, _ ->
            textAlpha = value
        }

        // ===== 停留 1500ms =====
        delay(1500)

        // ===== 出场动画：整体淡出（300ms）=====
        animate(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = tween(durationMillis = 300)
        ) { value, _ ->
            alpha = value
            textAlpha = value
        }

        // 动画结束，通知主界面切换
        onFinish()
    }

    // 整个欢迎页容器（固定深色渐变背景，不跟随主题）
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF3A506B), Color(0xFF1A252F)),
                    radius = 1200f
                )
            )
            .graphicsLayer {
                this.alpha = alpha
            },
        contentAlignment = Alignment.Center
    ) {
        // ===== 中心 Logo 区域 =====
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
        ) {
            // Logo 卡片（蓝色圆角矩形 + Emoji）
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(Color(0xFF4A90E2), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🧊", fontSize = 64.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // App 名称
            Text(
                "SmartFridge",
                fontSize = 40.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 副标题
            Text(
                "智能冰箱管理",
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.6f),
                letterSpacing = 4.sp,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )
        }

        // ===== 底部版本信息 =====
        Text(
            "v1.0 · Android课程设计",
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.4f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .graphicsLayer { alpha = textAlpha }
        )
    }
}