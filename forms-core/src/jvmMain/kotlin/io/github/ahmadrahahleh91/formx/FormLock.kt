package io.github.ahmadrahahleh91.formx

import java.util.concurrent.locks.ReentrantLock

internal actual class FormLock actual constructor() {
    private val monitor = ReentrantLock()
    actual fun lock() = monitor.lock()
    actual fun unlock() = monitor.unlock()
}
