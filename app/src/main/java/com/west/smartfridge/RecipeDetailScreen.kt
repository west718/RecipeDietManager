package com.west.smartfridge

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    animatedVisibilityScope: AnimatedVisibilityScope,
    sharedTransitionScope: SharedTransitionScope,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val bgWarmGray = Color(0xFFF5F3F0)
    val textDark = Color(0xFF1E1E1E)
    val textGray = Color(0xFF757575)
    val themeOrange = Color(0xFFE65100)

    val scrollState = rememberLazyListState()
    var isFavorite by remember { mutableStateOf(false) }
    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy),
        label = "favScale"
    )

    val scrollOffset = if (scrollState.firstVisibleItemIndex == 0) scrollState.firstVisibleItemScrollOffset else 1000
    val imageScale = (1f - (scrollOffset / 1500f)).coerceIn(0.5f, 1f)
    val imageAlpha = (1f - (scrollOffset / 800f)).coerceIn(0f, 1f)

    var showShoppingList by remember { mutableStateOf(false) }
    val currentFridge = listOf("鸡蛋", "西红柿", "葱")
    val missingIngredients = recipe.requiredIngredients.filter { req ->
        currentFridge.none { it.contains(req) || req.contains(it) }
    }

    val recipeImageRes = when {
        recipe.name.contains("西红柿炒鸡蛋") -> R.drawable.xihongshichaojidan
        recipe.name.contains("青椒肉丝") -> R.drawable.qingjiaorousi
        recipe.name.contains("紫菜蛋花汤") -> R.drawable.zicaiodanhuatang
        recipe.name.contains("牛奶炖蛋") -> R.drawable.niunaidundan
        recipe.name.contains("蒜蓉炒青菜") -> R.drawable.suanrongchaocai
        recipe.name.contains("土豆炖牛肉") -> R.drawable.tudoudunniurou
        recipe.name.contains("鸡蛋羹") -> R.drawable.jidangeng
        recipe.name.contains("洋葱炒肉") -> R.drawable.yangcongchaorou
        recipe.name.contains("黄瓜炒鸡蛋") -> R.drawable.huangguachaojidan
        recipe.name.contains("酸辣土豆丝") -> R.drawable.suanlatudousi
        recipe.name.contains("红烧茄子") -> R.drawable.hongshaoqiezi
        recipe.name.contains("上汤菠菜") -> R.drawable.shangtangbocai
        recipe.name.contains("白灼虾") -> R.drawable.baizhuoxia
        recipe.name.contains("红烧排骨") -> R.drawable.hongshaopaigu
        recipe.name.contains("清蒸鱼") -> R.drawable.qingzhengyu
        recipe.name.contains("香菇炖鸡") -> R.drawable.xianggudunji
        recipe.name.contains("西兰花炒虾仁") -> R.drawable.xilanhuachaoxianren
        recipe.name.contains("萝卜排骨汤") -> R.drawable.luobupaigutang
        recipe.name.contains("牛奶燕麦粥") -> R.drawable.niunaiyanmaizhou
        else -> R.drawable.xihongshichaojidan
    }

    if (showShoppingList) {
        ModalBottomSheet(
            onDismissRequest = { showShoppingList = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp)) {
                Text("🛒 购物清单", fontSize = 24.sp, fontWeight = FontWeight.Black, color = textDark)
                Spacer(modifier = Modifier.height(8.dp))
                Text("做这道【${recipe.name}】还缺以下食材：", fontSize = 14.sp, color = textGray)
                Spacer(modifier = Modifier.height(16.dp))

                if (missingIngredients.isEmpty()) {
                    Text("太棒了！你的冰箱食材很齐全，什么都不用买！", color = Color(0xFF43A047), fontWeight = FontWeight.Bold)
                } else {
                    missingIngredients.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = themeOrange)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(item, fontSize = 18.sp, color = textDark, fontWeight = FontWeight.Medium)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val shareText = "我正在用 SmartFridge 准备做【${recipe.name}】，还差这些食材：\n\n" +
                                    missingIngredients.joinToString("、") + "\n\n谁来帮我买一下呀！"

                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "分享购物清单到...")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = themeOrange)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("分享购物清单给家人", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(bgWarmGray)) {
        LazyColumn(state = scrollState, modifier = Modifier.fillMaxSize()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .graphicsLayer {
                            scaleX = imageScale
                            scaleY = imageScale
                            this.alpha = imageAlpha
                            translationY = scrollOffset * 0.4f
                        }
                ) {
                    with(sharedTransitionScope) {
                        Image(
                            painter = painterResource(id = recipeImageRes),
                            contentDescription = recipe.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "image-${recipe.name}"), // 【修复】state 改为 sharedContentState
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0x66000000), Color.Transparent, bgWarmGray.copy(alpha = 0.8f), bgWarmGray)
                            )
                        )
                    )
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 24.dp, vertical = 20.dp)) {
                        Surface(color = Color.White.copy(alpha = 0.9f), shape = RoundedCornerShape(6.dp)) {
                            Text("✨ 主厨推荐", fontSize = 12.sp, color = themeOrange, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = recipe.name, fontSize = 36.sp, fontWeight = FontWeight.Black, color = textDark)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccessTime, contentDescription = null, tint = textGray, modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("15 分钟", fontSize = 13.sp, color = textGray)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = themeOrange, modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("简单", fontSize = 13.sp, color = textGray)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = textGray, modifier = Modifier.size(16.dp)); Spacer(modifier = Modifier.width(4.dp)); Text("1-2 人", fontSize = 13.sp, color = textGray)
                            }
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-40).dp)
                        .background(bgWarmGray, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .padding(top = 24.dp, start = 24.dp, end = 24.dp)
                ) {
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("所需食材", fontSize = 20.sp, fontWeight = FontWeight.Black, color = textDark)
                        TextButton(onClick = { showShoppingList = true }) {
                            Icon(Icons.Filled.AddShoppingCart, contentDescription = null, tint = themeOrange)
                            Text("缺料一键买", color = themeOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recipe.requiredIngredients.size) { index ->
                            val ingredient = recipe.requiredIngredients[index]
                            val ingredientEmoji = when {
                                ingredient.contains("肉") -> "🥩"
                                ingredient.contains("排骨") -> "🍖"
                                ingredient.contains("鸡") -> "🍗"
                                ingredient.contains("牛") -> "🥩"
                                ingredient.contains("鱼") -> "🐟"
                                ingredient.contains("虾") -> "🦐"
                                ingredient.contains("蛋") -> "🥚"
                                ingredient.contains("葱") -> "🌿"
                                ingredient.contains("蒜") -> "🧄"
                                ingredient.contains("姜") -> "🫚"
                                ingredient.contains("菜") || ingredient.contains("菠菜") -> "🥬"
                                ingredient.contains("土豆") -> "🥔"
                                ingredient.contains("萝卜") -> "🥕"
                                ingredient.contains("西红柿") || ingredient.contains("番茄") -> "🍅"
                                ingredient.contains("茄子") -> "🍆"
                                ingredient.contains("蘑菇") || ingredient.contains("香菇") -> "🍄"
                                ingredient.contains("牛奶") -> "🥛"
                                ingredient.contains("豆腐") -> "🧊"
                                ingredient.contains("燕麦") -> "🌾"
                                else -> "🍽️"
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                modifier = Modifier.width(90.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(
                                                when {
                                                    ingredient.contains("肉") || ingredient.contains("排骨") -> Color(0xFFFFEBEE)
                                                    ingredient.contains("菜") || ingredient.contains("葱") -> Color(0xFFE8F5E9)
                                                    else -> Color(0xFFFFF3E0)
                                                },
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = ingredientEmoji, fontSize = 20.sp)
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = ingredient, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark, maxLines = 1)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                    Text("制作步骤", fontSize = 20.sp, fontWeight = FontWeight.Black, color = textDark)
                    Spacer(modifier = Modifier.height(20.dp))

                    recipe.steps.forEachIndexed { index, step ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).background(themeOrange, CircleShape))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = "0${index + 1}", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF2C3E50))
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(text = step, fontSize = 16.sp, color = textDark, lineHeight = 26.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(60.dp))
                }
            }
        }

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