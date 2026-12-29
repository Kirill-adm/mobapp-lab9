package com.example.tasks.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Локаль подписей: в отчёте и на скриншотах русские даты. */
private val RU: Locale = Locale("ru", "RU")

/** Начало текущих суток по локальному времени. */
fun todayStartMillis(): Long {
    val cal = Calendar.getInstance()
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

/** Локальную полночь -> полночь UTC того же календарного дня (для DatePicker). */
fun localDateToPickerMillis(localMidnightMillis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = localMidnightMillis }
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return utc.timeInMillis
}

/** Полночь UTC из DatePicker -> локальная полночь того же дня. */
fun pickerMillisToLocalDate(pickerMillis: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = pickerMillis }
    val local = Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return local.timeInMillis
}

/** Сдвиг на сутки: через Calendar, а не миллисекундами — не ломается на переходе времени. */
fun addDays(localMidnightMillis: Long, days: Int): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = localMidnightMillis }
    cal.add(Calendar.DAY_OF_YEAR, days)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

/** «21 декабря 2026». */
fun formatDate(localMidnightMillis: Long): String =
    SimpleDateFormat("d MMMM yyyy", RU).format(Date(localMidnightMillis))

/** «понедельник» — для подписи под датой. */
fun formatWeekday(localMidnightMillis: Long): String =
    SimpleDateFormat("EEEE", RU).format(Date(localMidnightMillis))

/** «14:30». */
fun formatTime(minutesOfDay: Int): String =
    String.format(Locale.US, "%02d:%02d", minutesOfDay / 60, minutesOfDay % 60)
