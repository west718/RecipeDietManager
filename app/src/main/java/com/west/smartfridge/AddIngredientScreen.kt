package com.west.smartfridge

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddIngredientScreen(
    onSave: (Ingredient) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dbHelper = remember { IngredientDbHelper(context) }
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("蔬菜") }
    var shelfLifeDays by remember { mutableStateOf("") }
    var purchaseDateLong by remember { mutableStateOf(System.currentTimeMillis()) }

    var errorMessage by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    var isRecognizing by remember { mutableStateOf(false) }

    // 拍照 Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            errorMessage = "📷 拍照成功！"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) cameraLauncher.launch(null) else errorMessage = "需要相机权限"
    }

    // 相册选择 Launcher（仅用于扫二维码）
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            errorMessage = "📸 正在解析二维码..."
            isRecognizing = true

            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }

                scanQrCodeFromBitmap(bitmap) { resultText ->
                    if (resultText.isNotEmpty()) {
                        // =========================================================
                        // 【核心优化】智能拆解二维码里的富文本内容
                        // =========================================================
                        val lines = resultText.split("\n")

                        // 1. 默认把第一行填为名称
                        if (lines.isNotEmpty()) {
                            name = lines[0].trim()
                        }

                        // 2. 遍历每一行提取更多信息
                        lines.forEach { line ->
                            val text = line.trim()
                            // 识别数量 (如 "5个")
                            if (text.contains("个") || text.contains("数量")) {
                                val num = text.filter { it.isDigit() }
                                if (num.isNotEmpty()) quantity = num
                            }
                            // 识别分类
                            if (text.contains("蔬菜")) category = "蔬菜"
                            if (text.contains("水果")) category = "水果"
                            if (text.contains("肉类")) category = "肉类"
                            if (text.contains("饮品")) category = "饮品"
                            if (text.contains("生鲜")) category = "生鲜"
                            if (text.contains("零食")) category = "零食"

                            // 识别保质期 (如 "保质期: 90天")
                            if (text.contains("保质期") || text.contains("天")) {
                                val num = text.filter { it.isDigit() }
                                if (num.isNotEmpty()) shelfLifeDays = num
                            }

                            // 识别购买日期 (可选，如果二维码里有日期)
                            // 如果你的草料二维码里有特定的日期格式，比如 "2026-11-30购买"
                            // 可以在这里进一步解析并修改 purchaseDateLong
                        }

                        errorMessage = "✅ 扫码解析成功：$name"
                    } else {
                        errorMessage = "❌ 未识别到二维码/条形码"
                    }
                    isRecognizing = false
                }
            } catch (e: Exception) {
                isRecognizing = false
                errorMessage = "图片解析失败"
            }
        }
    }

    val categories = listOf("蔬菜", "水果", "生鲜", "肉类", "饮品", "零食", "其他")

    val bgColor = Color(0xFFFAF9F6)
    val textDark = Color(0xFF2C3E50)
    val textGray = Color(0xFF8E9EAB)
    val themeBlue = Color(0xFF4A90E2)

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val purchaseDateText = sdf.format(Date(purchaseDateLong))

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = purchaseDateLong)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { purchaseDateLong = it }
                    showDatePicker = false
                }) { Text("确定", color = themeBlue) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("取消", color = Color.Gray) } }
        ) { DatePicker(state = datePickerState) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("添加食材", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textDark) },
                navigationIcon = { TextButton(onClick = onBack) { Text("< 返回", color = textGray) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶部大标题区
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text("添加食材", fontSize = 28.sp, fontWeight = FontWeight.Black, color = textDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text("选择录入方式", fontSize = 14.sp, color = textGray)
            }

            // 顶部录入卡片：三个按钮排排坐
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. 拍照识别
                EntryOptionCard(
                    icon = Icons.Filled.PhotoCamera,
                    label = "拍照识别",
                    bgColor = Color(0xFFF3E5F5),
                    iconColor = Color(0xFFAB47BC),
                    modifier = Modifier.weight(1f),
                    onClick = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) }
                )

                // 2. 扫二维码
                EntryOptionCard(
                    icon = Icons.Filled.QrCodeScanner,
                    label = "扫二维码",
                    bgColor = Color(0xFFFFF3E0),
                    iconColor = Color(0xFFF57C00),
                    modifier = Modifier.weight(1f),
                    onClick = { galleryLauncher.launch("image/*") }
                )

                // 3. 手动输入
                EntryOptionCard(
                    icon = Icons.Filled.Edit,
                    label = "手动输入",
                    bgColor = Color(0xFFE3F2FD),
                    iconColor = Color(0xFF4A90E2),
                    isSelected = true,
                    modifier = Modifier.weight(1f),
                    onClick = { }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 表单区
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 食材名称
                InputCard(title = "食材名称", iconEmoji = "🏷️") {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = "" },
                        placeholder = { Text("输入食材名称...", color = Color.LightGray, fontSize = 15.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                }

                // 数量
                InputCard(title = "数量", iconEmoji = "⚖️") {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { if (it.all { char -> char.isDigit() }) quantity = it; errorMessage = "" },
                            placeholder = { Text("例: 1", color = Color.LightGray, fontSize = 15.sp) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalIconButton(
                            onClick = { val current = quantity.toIntOrNull() ?: 0; if (current > 1) quantity = (current - 1).toString() },
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = Color(0xFFF0F0F0), contentColor = textDark)
                        ) { Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold) }

                        Spacer(modifier = Modifier.width(8.dp))

                        FilledIconButton(
                            onClick = { val current = quantity.toIntOrNull() ?: 0; quantity = (current + 1).toString() },
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = themeBlue)
                        ) { Text("+", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }

                // 食物分类
                Column {
                    Text("食物分类", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textDark, modifier = Modifier.padding(bottom = 12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        categories.forEach { cat ->
                            val isSelected = category == cat
                            val catColor = when (cat) {
                                "蔬菜" -> Color(0xFFE8F5E9)
                                "水果" -> Color(0xFFFFF3E0)
                                "生鲜", "肉类" -> Color(0xFFFFEBEE)
                                "饮品" -> Color(0xFFE3F2FD)
                                else -> Color(0xFFF3E5F5)
                            }
                            val catIcon = when (cat) {
                                "蔬菜" -> "🥬"
                                "水果" -> "🍎"
                                "生鲜" -> "🥚"
                                "肉类" -> "🥩"
                                "饮品" -> "🥛"
                                "零食" -> "🍪"
                                else -> "🍽️"
                            }

                            Surface(
                                color = if (isSelected) catColor else Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, themeBlue) else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                modifier = Modifier.clickable { category = cat }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = catIcon, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = cat,
                                        color = if (isSelected) themeBlue else textGray,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // 购买日期
                InputCard(title = "购买日期", iconEmoji = "📅") {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = purchaseDateText, fontSize = 15.sp, color = textDark)
                        Icon(Icons.Filled.DateRange, contentDescription = "日历", tint = textGray, modifier = Modifier.size(20.dp))
                    }
                }

                // 保质期
                InputCard(title = "保质期（天）", iconEmoji = "⏳") {
                    OutlinedTextField(
                        value = shelfLifeDays,
                        onValueChange = { if (it.all { char -> char.isDigit() }) shelfLifeDays = it; errorMessage = "" },
                        placeholder = { Text("例: 7", color = Color.LightGray, fontSize = 15.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent
                        ),
                        singleLine = true
                    )
                }
            }

            if (isRecognizing) {
                CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp), color = themeBlue, strokeWidth = 2.dp)
            }

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = if (errorMessage.contains("成功")) Color(0xFF43A047) else if (errorMessage.contains("正在")) themeBlue else Color.Red,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp, start = 24.dp, end = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // 底部保存按钮
            Button(
                onClick = {
                    if (name.isEmpty() || quantity.isEmpty() || shelfLifeDays.isEmpty()) {
                        errorMessage = "请完整填写所有信息"
                        return@Button
                    }

                    val days = shelfLifeDays.toIntOrNull() ?: 0
                    val calendar = Calendar.getInstance()
                    calendar.timeInMillis = purchaseDateLong
                    calendar.add(Calendar.DAY_OF_YEAR, days)
                    val expirationDateLong = calendar.timeInMillis

                    val tempIngredient = Ingredient(
                        name = name, category = category, quantity = quantity.toIntOrNull() ?: 1,
                        expirationDate = expirationDateLong, imageUrl = "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&q=80"
                    )
                    onSave(tempIngredient)

                    coroutineScope.launch {
                        val realImageUrl = dbHelper.getSmartImageUrl(name)
                        val inserted = dbHelper.getAllIngredients().lastOrNull { it.name == name }
                        if (inserted != null) {
                            dbHelper.updateIngredientImage(inserted.id, realImageUrl)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeBlue),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("保存食材", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

// =========================================================================
// 专属的二维码/条形码识别逻辑（保持不变）
// =========================================================================
fun scanQrCodeFromBitmap(bitmap: Bitmap, onResult: (String) -> Unit) {
    val image = InputImage.fromBitmap(bitmap, 0)
    val scanner = BarcodeScanning.getClient()

    scanner.process(image)
        .addOnSuccessListener { barcodes ->
            if (barcodes.isNotEmpty()) {
                val rawValue = barcodes.first().rawValue
                if (rawValue != null) {
                    onResult(rawValue)
                    return@addOnSuccessListener
                }
            }
            onResult("")
        }
        .addOnFailureListener {
            onResult("")
        }
}

// =========================================================================
// 辅助组件：顶部彩色录入卡片
// =========================================================================
@Composable
fun EntryOptionCard(
    icon: ImageVector,
    label: String,
    bgColor: Color,
    iconColor: Color,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, Color(0xFF4A90E2)) else null
    Card(
        modifier = modifier.height(80.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = iconColor, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = if (isSelected) Color(0xFF4A90E2) else iconColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// =========================================================================
// 辅助组件：独立悬浮的纯白输入卡片
// =========================================================================
@Composable
fun InputCard(
    title: String,
    iconEmoji: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Text(text = iconEmoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2C3E50))
            }
            content()
        }
    }
}