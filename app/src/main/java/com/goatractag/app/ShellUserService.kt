package com.goatractag.app

import android.content.Context
import androidx.annotation.Keep
import java.io.BufferedReader
import java.io.InputStreamReader

@Keep
class ShellUserService : IGoatShellService.Stub() {
    constructor() : super()
    @Keep
    constructor(context: Context) : super()

    override fun setDisplaySize(width: Int, height: Int): String {
        if (width !in 480..3000 || height !in 480..3000) {
            return "Отклонено: допустимый диапазон 480–3000 px."
        }
        if (width == height || width.toLong() * 3 < height.toLong() * 2 ||
            width.toLong() * 2 > height.toLong() * 3) {
            return "Отклонено: для профиля 4:3 требуется соотношение сторон 4:3."
        }
        return runWm("size", "${width}x${height}")
    }

    override fun resetDisplaySize(): String = runWm("size", "reset")

    override fun restoreDisplaySize(hadOverride: Boolean, width: Int, height: Int): String {
        return if (hadOverride && width in 480..3000 && height in 480..3000) {
            runWm("size", "${width}x${height}")
        } else {
            runWm("size", "reset")
        }
    }

    override fun getDisplaySize(): String = runWm("size")

    private fun runWm(vararg args: String): String {
        return try {
            val process = ProcessBuilder(listOf("wm") + args).redirectErrorStream(true).start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }.trim()
            val code = process.waitFor()
            if (code == 0) {
                if (output.isBlank()) "Команда выполнена." else output
            } else {
                "Команда завершилась с кодом $code: $output"
            }
        } catch (e: Exception) {
            "Ошибка выполнения wm: ${e.message ?: "неизвестно"}"
        }
    }

    override fun destroy() {
        System.exit(0)
    }
}
