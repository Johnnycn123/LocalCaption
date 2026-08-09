package com.johnny.localcaption.service

/** Collects one start-to-stop session's text; safe to call from any thread. */
class CaptionSession(val startedAtMillis: Long) {
    private val segments = mutableListOf<String>()
    private var partial = ""

    @Synchronized
    fun updatePartial(text: String) {
        partial = text.trim()
    }

    @Synchronized
    fun addFinal(text: String) {
        text.trim().takeIf { it.isNotEmpty() }?.let { segments += it }
        partial = ""
    }

    @Synchronized
    fun transcript(): String {
        val lines = segments.toMutableList()
        if (partial.isNotEmpty() && partial != segments.lastOrNull()) lines += partial
        return lines.joinToString("\n")
    }
}
