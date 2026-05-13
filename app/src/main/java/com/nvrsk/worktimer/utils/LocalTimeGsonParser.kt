package com.nvrsk.worktimer.utils

import com.google.gson.TypeAdapter
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter


class LocalTimeGsonParser : TypeAdapter<LocalTime>() {
    private val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun write(out: JsonWriter, value: LocalTime?) {
        out.value(value?.format(formatter))
    }

    override fun read(`in`: JsonReader): LocalTime? {
        val str = `in`.nextString()
        return LocalTime.parse(str, formatter)
    }
}

class LocalDateTimeGsonParser : TypeAdapter<LocalDateTime>() {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")

    override fun write(out: JsonWriter, value: LocalDateTime?) {
        out.value(value?.format(formatter))
    }

    override fun read(`in`: JsonReader): LocalDateTime? {
        val str = `in`.nextString()
        return LocalDateTime.parse(str, formatter)
    }
}
