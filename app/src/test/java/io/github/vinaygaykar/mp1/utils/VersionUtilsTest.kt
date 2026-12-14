package io.github.vinaygaykar.mp1.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionUtilsTest {

    @Test
    fun returnsTrueWhenLatestIsHigher() {
        assertTrue(VersionUtils.isUpdateAvailable("1.0", "v1.1"))
        assertTrue(VersionUtils.isUpdateAvailable("1.0.0", "v1.0.1"))
        assertTrue(VersionUtils.isUpdateAvailable("1.2.0", "2.0.0"))
    }

    @Test
    fun returnsFalseWhenEqualOrLower() {
        assertFalse(VersionUtils.isUpdateAvailable("1.0", "v1.0"))
        assertFalse(VersionUtils.isUpdateAvailable("1.2.0", "v1.2.0"))
        assertFalse(VersionUtils.isUpdateAvailable("1.2.0", "v1.1.0"))
    }
}
