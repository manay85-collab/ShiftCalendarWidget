package ru.example.shiftcalendar

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val message = TextView(this).apply {
            text = "Скользящий график 2/2\n\nДобавь виджет на главный экран:\n1. Зажми пустое место на рабочем столе.\n2. Открой «Виджеты».\n3. Найди «Скользящий график».\n4. Перетащи календарь на экран.\n\nНачало цикла: 26 декабря 2026 — первый рабочий день."
            textSize = 18f
            setPadding(28, 36, 28, 28)
        }
        setContentView(message)
    }
}
