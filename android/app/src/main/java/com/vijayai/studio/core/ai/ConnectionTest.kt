package com.vijayai.studio.core.ai

sealed interface ConnectionTest {
    data class Success(val latencyMs: Long, val models: List<String>) : ConnectionTest
    data class Failure(val message: String) : ConnectionTest
}
