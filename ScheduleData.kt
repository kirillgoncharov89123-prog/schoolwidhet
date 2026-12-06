package kz.schoolwidget

import java.time.DayOfWeek

data class Lesson(val subject: String, val start: String, val end: String)

object ScheduleData {
    val times = listOf(
        "13:50" to "14:30", "14:35" to "15:15", "15:25" to "16:05",
        "16:10" to "16:50", "17:00" to "17:40", "17:45" to "18:25",
        "18:30" to "19:10"
    )

    private val week = mapOf(
        DayOfWeek.MONDAY to listOf("Английский язык", "Казахский язык", "Русский язык", "Алгебра", "Биология", "География", "Классный час"),
        DayOfWeek.TUESDAY to listOf("Геометрия", "Химия", "Физика", "Биология", "Русский язык", "Английский язык", "Физкультура"),
        DayOfWeek.WEDNESDAY to listOf("Казахский язык", "История Казахстана", "Алгебра", "Русская литература", "Английский язык", "Физкультура", "Закон и порядок"),
        DayOfWeek.THURSDAY to listOf("Физика", "ИВТ", "Химия", "Геометрия", "Казахский язык", "Русская литература", "История Казахстана"),
        DayOfWeek.FRIDAY to listOf("Казахский язык", "Алгебра", "Физкультура", "Всемирная история", "География", "Русская литература", "Технология")
    )

    fun lessons(day: DayOfWeek): List<Lesson> =
        (week[day] ?: List(7) { "Выходной" }).mapIndexed { i, subject ->
            Lesson(subject, times[i].first, times[i].second)
        }
}
