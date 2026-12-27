package com.northfield.bayscope.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.bayscope.MainActivity
import com.northfield.bayscope.R
import com.northfield.bayscope.data.local.UserPreferencesRepository
import com.northfield.bayscope.data.local.UserPreferencesState



class BayScopeGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = runCatching {
            UserPreferencesRepository(context).getSnapshot()
        }.getOrElse { UserPreferencesState() }

        provideContent {
            GlanceTheme {
                BayScopeWidgetContent(context = context, state = snapshot)
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(BayScopeGlanceWidget::class.java)
                val widget = BayScopeGlanceWidget()
                ids.forEach { widget.update(context, it) }
            }
        }
    }
}

@Composable
private fun BayScopeWidgetContent(
    context: Context,
    state: UserPreferencesState,
) {
    val deckIntent = Intent(context, MainActivity::class.java).apply {
        putExtra(MainActivity.EXTRA_DESTINATION, "deck")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val atlasIntent = Intent(context, MainActivity::class.java).apply {
        putExtra(MainActivity.EXTRA_DESTINATION, "atlas")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ColorProvider(Color(0xFF101214)))
            .cornerRadius(16.dp)
            .padding(12.dp)
            .clickable(actionStartActivity(deckIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_brand_caps),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFE07A16)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = context.getString(R.string.widget_health_fmt, state.lastHealthScore),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF4CB2D4)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
        }
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = "${state.lastDtcCode} • ${state.lastDtcTitle}",
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFF1F3F5)),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = state.lastVehicleName,
            maxLines = 1,
            style = TextStyle(
                color = ColorProvider(Color(0xFFAEB6BF)),
                fontSize = 11.sp,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = context.getString(R.string.shortcut_decode_short),
                modifier = GlanceModifier
                    .background(ColorProvider(Color(0xFFE07A16)))
                    .cornerRadius(8.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionStartActivity(deckIntent)),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF101214)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.width(8.dp))
            Text(
                text = context.getString(R.string.shortcut_atlas_short),
                modifier = GlanceModifier
                    .background(ColorProvider(Color(0xFF22272D)))
                    .cornerRadius(8.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(actionStartActivity(atlasIntent)),
                style = TextStyle(
                    color = ColorProvider(Color(0xFFF1F3F5)),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }
}
