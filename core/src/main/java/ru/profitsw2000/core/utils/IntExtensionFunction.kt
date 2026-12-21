package ru.profitsw2000.core.utils

import java.util.Locale
import kotlin.time.Duration.Companion.seconds

fun Int.formatSeconds(): String {
    // Защита от отрицательных чисел
    val totalSeconds = this.coerceAtLeast(0)

    return totalSeconds.seconds.toComponents { hours, minutes, seconds, _ ->
        if (hours > 0) {
            // Если есть часы: часы без ведущего нуля, минуты и секунды с двумя цифрами
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            // Если часов нет: минуты без ведущего нуля (даже если 0 -> "0"), секунды с двумя цифрами
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }
}
