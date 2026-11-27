package com.west.smartfridge

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews

class NewFridgeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.west.smartfridge.ACTION_WIDGET_REFRESH_NEW") {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                ComponentName(context, NewFridgeWidgetProvider::class.java)
            )
            for (id in ids) {
                val views = RemoteViews(context.packageName, R.layout.widget_new_layout)
                // 点击刷新时，先显示加载中
                views.setTextViewText(R.id.widget_status, "刷新中...")
                appWidgetManager.updateAppWidget(id, views)

                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    updateAppWidget(context, appWidgetManager, id)
                }, 500)
            }
        }
    }

    companion object {
        fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_new_layout)

            try {
                val dbHelper = IngredientDbHelper(context)
                val ingredients = dbHelper.getAllIngredients()
                val now = System.currentTimeMillis()
                val threeDaysLater = now + 3 * 24 * 60 * 60 * 1000L

                val expired = ingredients.filter { it.expirationDate < now }.sortedBy { it.expirationDate }
                val expiring = ingredients.filter { it.expirationDate in now..threeDaysLater }.sortedBy { it.expirationDate }

                views.setTextViewText(R.id.widget_count, "${ingredients.size} 件")

                when {
                    expired.isNotEmpty() -> {
                        views.setTextViewText(R.id.widget_icon, "🚨")
                        views.setTextViewText(R.id.widget_status, "已过期")
                        views.setTextColor(R.id.widget_status, Color.parseColor("#E53935"))

                        val expiredNames = expired.take(2).joinToString("、") { it.name }
                        val moreText = if (expired.size > 2) " 等 ${expired.size} 件食材" else ""
                        views.setTextViewText(R.id.widget_content, "【$expiredNames】$moreText 已过期，请立即清理！")
                    }
                    expiring.isNotEmpty() -> {
                        views.setTextViewText(R.id.widget_icon, "⚠️")
                        views.setTextViewText(R.id.widget_status, "快过期")
                        views.setTextColor(R.id.widget_status, Color.parseColor("#F57C00"))

                        val expiringNames = expiring.take(2).joinToString("、") { it.name }
                        val moreText = if (expiring.size > 2) " 等 ${expiring.size} 件食材" else ""
                        views.setTextViewText(R.id.widget_content, "【$expiringNames】$moreText 即将到期，建议优先食用。")
                    }
                    else -> {
                        views.setTextViewText(R.id.widget_icon, "✅")
                        views.setTextViewText(R.id.widget_status, "全部新鲜")
                        views.setTextColor(R.id.widget_status, Color.parseColor("#43A047"))
                        views.setTextViewText(R.id.widget_content, "冰箱里的食材状态完美，继续保持！")
                    }
                }

                val recommended = RecipeRecommender.recommendRecipes(ingredients)
                val bestRecipe = recommended.firstOrNull()
                if (bestRecipe != null) {
                    views.setTextViewText(R.id.widget_recommend, "🍳 今日推荐：${bestRecipe.first.name}")
                } else {
                    views.setTextViewText(R.id.widget_recommend, "🍳 冰箱没食材啦，去逛逛吧！")
                }

            } catch (e: Exception) {
                views.setTextViewText(R.id.widget_status, "加载失败")
                views.setTextViewText(R.id.widget_content, "请打开 App 重试")
            }

            // --- 点击事件处理 ---
            // 1. 点击内容跳转 App
            val mainIntent = Intent(context, MainActivity::class.java)
            val mainPendingIntent = PendingIntent.getActivity(context, 0, mainIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_title, mainPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_content, mainPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_recommend, mainPendingIntent)

            // 2. 【核心修改】点击右上角的 🔄 按钮，触发刷新
            val refreshIntent = Intent(context, NewFridgeWidgetProvider::class.java).apply {
                action = "com.west.smartfridge.ACTION_WIDGET_REFRESH_NEW"
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(context, 1, refreshIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_refresh_btn, refreshPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}