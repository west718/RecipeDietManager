package com.west.smartfridge

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProRecipeDetailScreen(
    recipe: Recipe,
    onBack: () -> Unit
) {
    val scrollState = rememberLazyListState()
    val textDark = Color(0xFF1E1E1E)
    val themeOrange = Color(0xFFE65100)

    // 收藏状态
    var isFavorite by remember { mutableStateOf(false) }
    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "favScale"
    )

    // 计算滚动偏移量（用于视差效果）
    val scrollOffset = if (scrollState.firstVisibleItemIndex == 0) scrollState.firstVisibleItemScrollOffset else 1000

    // 顶部图片的视差系数（滑动时图片缩放变慢）
    val imageScale = (1f - (scrollOffset / 1500f)).coerceIn(0.5f, 1f)
    val imageAlpha = (1f - (scrollOffset / 800f)).coerceIn(0f, 1f)

    val recipeImageRes = when {
        recipe.name.contains("西红柿炒鸡蛋") -> R.drawable.xihongshichaojidan
        recipe.name.contains("青椒肉丝") -> R.drawable.qingjiaorousi
        else -> R.drawable.xihongshichaojidan
    }

    Scaffold(
        topBar = {}
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(Color.White)) {

            LazyColumn(state = scrollState, modifier = Modifier.fillMaxSize()) {
                item {
                    // 大图头部（带视差）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .graphicsLayer {
                                scaleX = imageScale
                                scaleY = imageScale
                                this.alpha = imageAlpha
                                translationY = scrollOffset * 0.4f // 让图片滑动速度慢于列表
                            }
                    ) {
                        Image(
                            painter = painterResource(id = recipeImageRes),
                            contentDescription = recipe.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // 底部渐变阴影
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f))
                                )
                            )
                        )
                    }
                }

                item {
                    // 内容区，用负边距向上偏移盖住图片一部分
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-40).dp)
                            .background(Color.White, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                            .padding(24.dp)
                    ) {
                        // 标题与收藏按钮
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = recipe.name, fontSize = 28.sp, fontWeight = FontWeight.Black, color = textDark)
                            IconButton(
                                onClick = { isFavorite = !isFavorite },
                                modifier = Modifier.graphicsLayer { scaleX = favScale; scaleY = favScale }
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "收藏",
                                    tint = if (isFavorite) Color.Red else Color.Gray,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 食材、步骤渲染
                        Text("所需食材", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        recipe.requiredIngredients.forEach {
                            Text("• $it", fontSize = 16.sp, modifier = Modifier.padding(vertical = 4.dp))
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text("制作步骤", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        recipe.steps.forEachIndexed { index, step ->
                            Text("${index + 1}. $step", fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            // 吸顶返回按钮（固定在最左上角）
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(top = 40.dp, start = 20.dp)
                    .size(40.dp)
                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
            }
        }
    }
}