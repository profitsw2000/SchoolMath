package ru.profitsw2000.core.data.time

import ru.profitsw2000.core.domain.time.DateProvider
import java.util.Date

class SystemDateProvider: DateProvider {
    override fun now(): Date = Date()
}