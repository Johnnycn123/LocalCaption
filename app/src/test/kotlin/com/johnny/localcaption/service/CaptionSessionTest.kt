package com.johnny.localcaption.service

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptionSessionTest {
    @Test
    fun `joins final segments and keeps an unfinished tail`() {
        val session = CaptionSession(startedAtMillis = 0)
        session.addFinal(" 你好 ")
        session.updatePartial("我们开始")
        assertEquals("你好\n我们开始", session.transcript())
    }

    @Test
    fun `does not duplicate a tail that was already finalized`() {
        val session = CaptionSession(startedAtMillis = 0)
        session.updatePartial("hello")
        session.addFinal("hello")
        session.updatePartial("hello")
        assertEquals("hello", session.transcript())
    }

    @Test
    fun `ignores blank segments`() {
        val session = CaptionSession(startedAtMillis = 0)
        session.addFinal("   ")
        assertEquals("", session.transcript())
    }
}
