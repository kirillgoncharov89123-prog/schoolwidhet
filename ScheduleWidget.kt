package kz.schoolwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

class ScheduleWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { update(context, manager, it) }
    }

    companion object {
        fun update(context: Context, manager: AppWidgetManager, id: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_schedule)
            val now = LocalTime.now()
            val date = LocalDate.now()
            val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru")).replaceFirstChar { it.uppercase() }
            views.setTextViewText(R.id.widgetDate, "$dayName · ${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.FULL, Locale("ru"))}")
            val lessons = ScheduleData.lessons(date.dayOfWeek)
            val ids = intArrayOf(R.id.lesson1, R.id.lesson2, R.id.lesson3, R.id.lesson4, R.id.lesson5, R.id.lesson6, R.id.lesson7)
            var current: Lesson? = null
            var percent = 0
            lessons.forEachIndexed { index, lesson ->
                val start = LocalTime.parse(lesson.start)
                val end = LocalTime.parse(lesson.end)
                val active = !now.isBefore(start) && now.isBefore(end)
                val row = "${index + 1}.  ${lesson.subject}     ${lesson.start}–${lesson.end}"
                views.setTextViewText(ids[index], row)
                if (active) {
                    current = lesson
                    percent = (((now.toSecondOfDay() - start.toSecondOfDay()).toDouble() /
                        (end.toSecondOfDay() - start.toSecondOfDay())) * 100).toInt().coerceIn(0, 100)
                    views.setInt(ids[index], "setBackgroundResource", R.drawable.widget_highlight)
                } else {
                    views.setInt(ids[index], "setBackgroundResource", 0)
                }
            }
            views.setTextViewText(R.id.currentSubject, current?.subject ?: "Сейчас нет урока")
            views.setTextViewText(R.id.currentTime, current?.let { "${it.start} – ${it.end}" } ?: "Следи за расписанием")
            views.setProgressBar(R.id.lessonProgress, 100, percent, false)
            views.setTextViewText(R.id.progressLabel, "$percent%")
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            val alpha = (prefs.getInt("transparency", 80) * 255 / 100).coerceIn(40, 255)
            val theme = prefs.getString("theme", "Серое стекло")
            val color = when (theme) {
                "Dark" -> 0xDD171923.toInt()
                "Purple Haze" -> 0xCC40335E.toInt()
                "Sunset" -> 0xCC70444B.toInt()
                "Ocean" -> 0xCC244D70.toInt()
                "Forest" -> 0xCC285442.toInt()
                "Classic" -> 0xCC34343A.toInt()
                else -> 0xCC55565C.toInt()
            }
            views.setInt(R.id.widgetRoot, "setBackgroundColor", (color and 0x00FFFFFF) or (alpha shl 24))
            manager.updateAppWidget(id, views)
        }
    }
}
