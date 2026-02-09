package com.example.optbd.utils

data class PerformanceMetrics(
    val loadTimeMs: Long = 0,
    val memoryUsedMb: Double = 0.0,
    val itemsLoaded: Int = 0,
    val cacheHit: Boolean = false
)

object PerformanceMonitor {
    fun measureMemoryUsage(): Double {
        val runtime = Runtime.getRuntime()
        val usedMemory = runtime.totalMemory() - runtime.freeMemory()
        return usedMemory / (1024.0 * 1024.0) // Convert to MB
    }

    inline fun <T> measurePerformance(
        operation: () -> T
    ): Pair<T, PerformanceMetrics> {
        // Force garbage collection for more accurate measurement
        System.gc()
        Thread.sleep(100)

        val runtime = Runtime.getRuntime()
        val memoryBefore = runtime.totalMemory() - runtime.freeMemory()
        val startTime = System.currentTimeMillis()

        val result = operation()

        val endTime = System.currentTimeMillis()

        // Measure memory immediately after operation, before GC
        val memoryAfter = runtime.totalMemory() - runtime.freeMemory()

        // Calculate memory used by the operation
        val memoryUsed = (memoryAfter - memoryBefore) / (1024.0 * 1024.0)

        // For lists, also estimate object size
        val estimatedMemory = when (result) {
            is List<*> -> {
                // Rough estimate: each Product object ~200 bytes
                val objectMemory = (result.size * 200.0) / (1024.0 * 1024.0)
                maxOf(memoryUsed, objectMemory)
            }
            else -> memoryUsed
        }

        val metrics = PerformanceMetrics(
            loadTimeMs = endTime - startTime,
            memoryUsedMb = maxOf(0.0, estimatedMemory), // Ensure non-negative
            itemsLoaded = when (result) {
                is List<*> -> result.size
                else -> 0
            }
        )

        return Pair(result, metrics)
    }
}
