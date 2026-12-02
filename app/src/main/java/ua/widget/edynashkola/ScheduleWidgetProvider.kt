package ua.widget.edynashkola

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateWidget(context, manager, it) }
    }

    companion object {
        private val bells = listOf(
            "08:30" to "09:15", "09:30" to "10:15",
            "10:30" to "11:15", "11:30" to "12:15",
            "12:30" to "13:15", "13:30" to "14:15",
            "14:30" to "15:15", "15:20" to "16:05"
        )
        private val schedule = mapOf(
            DayOfWeek.MONDAY to listOf("Фізкультура","Громадянська освіта","Англійська мова","Історія України","Хімія","Алгебра","Зарубіжна література","Культура і мистецтво ВБ"),
            DayOfWeek.TUESDAY to listOf("Геометрія","Біологія","Фізика","Англійська мова","Українська мова","Українська мова","Мистецтво","Ділова англійська"),
            DayOfWeek.WEDNESDAY to listOf("Німецька мова","Німецька мова","Англійська мова","Історія України","Громадянська освіта","Хімія","Англійська граматика"),
            DayOfWeek.THURSDAY to listOf("Інформатика","Всесвітня історія","Українська література","Українська література","Англійська мова","Англійська мова","Фізкультура","Фізика С/К"),
            DayOfWeek.FRIDAY to listOf("Фізика","Алгебра","Захист України","Захист України","Географія","Біологія","Геометрія")
        )
        private val dayNames = mapOf(
            DayOfWeek.MONDAY to "ПОНЕДІЛОК", DayOfWeek.TUESDAY to "ВІВТОРОК",
            DayOfWeek.WEDNESDAY to "СЕРЕДА", DayOfWeek.THURSDAY to "ЧЕТВЕР",
            DayOfWeek.FRIDAY to "ПʼЯТНИЦЯ", DayOfWeek.SATURDAY to "СУБОТА",
            DayOfWeek.SUNDAY to "НЕДІЛЯ"
        )

        fun updateWidget(context: Context, manager: AppWidgetManager, id: Int) {
            val now = LocalTime.now()
            var date = LocalDate.now()
            var lessons = schedule[date.dayOfWeek].orEmpty()
            if (lessons.isEmpty() || now >= LocalTime.parse("16:05")) {
                do {
                    date = date.plusDays(1)
                    lessons = schedule[date.dayOfWeek].orEmpty()
                } while (lessons.isEmpty())
            }

            val views = RemoteViews(context.packageName, R.layout.widget_layout)
            val today = date == LocalDate.now()
            val currentTime = if (today) now else LocalTime.MIN
            val currentIndex = lessons.indices.firstOrNull { i ->
                currentTime >= LocalTime.parse(bells[i].first) && currentTime < LocalTime.parse(bells[i].second)
            }
            val nextIndex = lessons.indices.firstOrNull { i -> currentTime < LocalTime.parse(bells[i].first) }
            val chosen = currentIndex ?: nextIndex
            val prefix = if (today) "СЬОГОДНІ" else "НАСТУПНИЙ НАВЧАЛЬНИЙ ДЕНЬ"
            views.setTextViewText(R.id.day_label, "РОЗКЛАД · $prefix · ${dayNames[date.dayOfWeek]}")

            if (chosen == null) {
                views.setTextViewText(R.id.lesson_title, "Уроки на сьогодні завершено")
                views.setTextViewText(R.id.lesson_time, "")
                views.setTextViewText(R.id.next_lesson, "Наступний навчальний день")
            } else {
                val (start, end) = bells[chosen]
                val label = if (currentIndex != null) "ЗАРАЗ · УРОК ${chosen + 1}" else "НАСТУПНИЙ УРОК · ${chosen + 1}"
                views.setTextViewText(R.id.lesson_title, lessons[chosen])
                views.setTextViewText(R.id.lesson_time, "$label · $start–$end")
                val after = chosen + 1
                val nextText = if (after < lessons.size) "Далі: ${lessons[after]} · ${bells[after].first}" else "Останній урок дня"
                views.setTextViewText(R.id.next_lesson, nextText)
            }
            manager.updateAppWidget(id, views)
        }
    }
}
