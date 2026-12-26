package com.mvldev.assignment.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Unit tests for 3-decimal [CoordinateKey] equality. */
class CoordinateKeyTest {
    @Test
    fun `truncates to three decimals so nearby points match`() {
        assertEquals(
            CoordinateKey.from(37.5642, 127.0016),
            CoordinateKey.from(37.5645, 127.0018)
        )
    }

    @Test
    fun `different third decimals are distinct`() {
        assertNotEquals(
            CoordinateKey.from(37.5642, 127.0016),
            CoordinateKey.from(37.5652, 127.0016)
        )
    }

    @Test
    fun `listKey is a stable string of truncated millis`() {
        assertEquals(
            "37564,127001",
            CoordinateKey.from(37.5642, 127.0016).listKey
        )
        assertEquals(
            CoordinateKey.from(37.5642, 127.0016).listKey,
            CoordinateKey.from(37.5645, 127.0018).listKey
        )
    }
}
