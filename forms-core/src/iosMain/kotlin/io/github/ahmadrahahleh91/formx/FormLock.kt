package io.github.ahmadrahahleh91.formx

import platform.Foundation.NSRecursiveLock

internal actual class FormLock actual constructor() {
    private val monitor = NSRecursiveLock()
    actual fun lock() = monitor.lock()
    actual fun unlock() = monitor.unlock()
}
