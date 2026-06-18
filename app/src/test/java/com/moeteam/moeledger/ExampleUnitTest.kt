package com.moeteam.moeledger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

/**
 * 示例单元测试
 */
class ExampleUnitTest {
    
    @Test
    fun `test addition`() {
        val result = 2 + 2
        assertEquals(4, result)
    }
    
    @Test
    fun `test string contains`() {
        val text = "Hello, MoeLedger!"
        assertTrue(text.contains("MoeLedger"))
    }
}
