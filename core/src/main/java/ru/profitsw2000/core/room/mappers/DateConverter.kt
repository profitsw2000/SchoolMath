package ru.profitsw2000.core.room.mappers

import androidx.room.TypeConverter
import java.util.Date

class DateConverter {

    @TypeConverter
    fun toDate(dateLong: Long) : Date {
        return Date(dateLong)
    }

    @TypeConverter
    fun fromDate(date: Date) : Long {
        return date.time
    }

}