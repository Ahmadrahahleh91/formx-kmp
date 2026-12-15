package io.github.ahmadrahahleh91.formx

/** Internal reentrant platform lock; maintains the original synchronized{} semantics. */
internal expect class FormLock() {
    fun lock()
    fun unlock()
}

/** Inline to preserve non-local returns from the original synchronized blocks. */
internal inline fun <T> FormLock.withLock(block: () -> T): T {
    lock()
    try {
        return block()
    } finally {
        unlock()
    }
}
