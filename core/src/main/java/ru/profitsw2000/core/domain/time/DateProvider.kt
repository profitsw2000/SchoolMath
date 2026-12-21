package ru.profitsw2000.core.domain.time

import java.util.Date

fun interface DateProvider {
    fun now(): Date
}