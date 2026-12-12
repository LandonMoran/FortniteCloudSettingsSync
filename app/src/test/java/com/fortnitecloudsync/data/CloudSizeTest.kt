package com.fortnitecloudsync.data

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The size column, compared with `FortniteCloudSettingsSync.py`'s `format_size`.
 *
 * The expected strings are what the Python prints for the same numbers; every one was made by
 * running the Python expression, not written by hand:
 *
 * ```
 * for v in (0, 1, 1023, 1024, 1025, 2304, 1048575, 1048576, 2359296, 1100, 1536):
 *     print(v, repr(f"{v / (1024 * 1024):.1f} MB" if v >= 1024 * 1024
 *                   else (f"{v / 1024:.1f} KB" if v >= 1024 else f"{v} bytes")))
 * ```
 *
 * The tie cases are the ones `String.format("%.1f", ...)` gets wrong: Python rounds half to
 * even, so 2304 bytes (2.25 KB) is "2.2 KB" and 2359296 bytes (2.25 MB) is "2.2 MB".
 */
class CloudSizeTest {

    private val sizes = CloudStorageRepository(AuthRepository())

    @Test
    fun the_python_size_strings_are_produced_exactly() {
        val expected = linkedMapOf(
            0L to "0 bytes",
            1L to "1 bytes",
            1023L to "1023 bytes",
            1024L to "1.0 KB",
            1025L to "1.0 KB",
            2304L to "2.2 KB",
            1048575L to "1024.0 KB",
            1048576L to "1.0 MB",
            2359296L to "2.2 MB",
            1100L to "1.1 KB",
            1536L to "1.5 KB",
        )
        for ((bytes, text) in expected) {
            assertEquals("$bytes bytes", text, sizes.formatSize(bytes))
        }
    }
}
