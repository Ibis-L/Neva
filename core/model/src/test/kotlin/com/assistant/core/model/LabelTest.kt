package com.assistant.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class LabelTest {
    @Test
    fun `label join is associative, commutative, and idempotent`() {
        val a = Label(Trust.USER, Sensitivity.PUBLIC, setOf("u"))
        val b = Label(Trust.SYSTEM, Sensitivity.PRIVATE, setOf("cal"))
        val c = Label(Trust.EXTERNAL, Sensitivity.PERSONAL, setOf("web"))

        // Idempotent
        assertEquals(a, a join a)
        assertEquals(b, b join b)

        // Commutative
        assertEquals(a join b, b join a)
        assertEquals(b join c, c join b)

        // Associative
        assertEquals((a join b) join c, a join (b join c))
    }
}
