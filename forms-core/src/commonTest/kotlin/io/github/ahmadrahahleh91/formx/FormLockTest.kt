package io.github.ahmadrahahleh91.formx

import kotlin.test.Test
import kotlin.test.assertEquals

internal class FormLockTest {
    @Test
    fun isReentrant() {
        val lock = FormLock()
        var observed = 0
        lock.withLock {
            lock.withLock { observed++ }
        }
        assertEquals(1, observed)
    }

    @Test
    fun allowsEarlyReturnWhileUnlocking() {
        val lock = FormLock()
        fun compute(): Int = lock.withLock { return 42 }
        assertEquals(42, compute())
        assertEquals(1, lock.withLock { 1 })
    }
}
