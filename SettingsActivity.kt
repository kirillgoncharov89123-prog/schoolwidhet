package kz.schoolwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class SettingsActivity : Activity() {
    private val themes = listOf("Серое стекло", "Dark", "Purple Haze", "Sunset", "Ocean", "Forest", "Classic")
    private lateinit var selected: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            setBackgroundColor(Color.rgb(25, 26, 30))
        }
        root.addView(TextView(this).apply {
            text = "Настройка виджета"
            textSize = 25f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 20)
        })
        root.addView(TextView(this).apply {
            text = "Тема оформления"
            textSize = 18f
            setTextColor(Color.WHITE)
        })
        val themeSpinner = Spinner(this)
        themeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, themes)
        themeSpinner.setSelection(themes.indexOf(prefs.getString("theme", "Серое стекло")).coerceAtLeast(0))
        root.addView(themeSpinner)

        root.addView(TextView(this).apply {
            text = "Прозрачность виджета"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(0, 22, 0, 0)
        })
        val transparency = SeekBar(this).apply {
            max = 100
            progress = prefs.getInt("transparency", 80)
        }
        root.addView(transparency)

        val gradient = Switch(this).apply {
            text = "Мягкий градиент"
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean("gradient", true)
        }
        root.addView(gradient)

        val animations = Switch(this).apply {
            text = "Плавные переходы"
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean("animations", true)
        }
        root.addView(animations)

        val save = Button(this).apply { text = "Сохранить настройки" }
        root.addView(save)
        root.addView(TextView(this).apply {
            text = "Чтобы добавить виджет: удерживай палец на пустом месте рабочего стола → Виджеты → Расписание."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 22, 0, 0)
        })
        save.setOnClickListener {
            prefs.edit()
                .putString("theme", themes[themeSpinner.selectedItemPosition])
                .putInt("transparency", transparency.progress)
                .putBoolean("gradient", gradient.isChecked)
                .putBoolean("animations", animations.isChecked)
                .apply()
            updateWidgets()
            Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun updateWidgets() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, ScheduleWidget::class.java))
        ids.forEach { ScheduleWidget.update(this, manager, it) }
    }
}
