package com.fortnitecloud.endpoint.auth

import com.fortnitecloud.endpoint.TestTokens
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class JwtPermissionsTest {

    @Test
    fun `reads a realistic permission list and finds social party`() {
        val permissions = (1..173).map { "account:service:action:$it" } +
            listOf("social:party", "+social:friends")
        val token = TestTokens.jwt(permissions)

        val parsed = JwtPermissions.permissions(token)

        assertEquals(175, parsed.size)
        assertTrue(parsed.contains("social:party"))
        assertTrue(parsed.contains("social:friends"))
        assertTrue(JwtPermissions.has(token, "social:party"))
        assertFalse(JwtPermissions.has(token, "social:unknown"))
    }

    @Test
    fun `the leading plus marks are removed`() {
        val token = TestTokens.jwt(listOf("+social:party:read", "+social:party:write"))
        assertEquals(listOf("social:party:read", "social:party:write"), JwtPermissions.permissions(token))
    }

    @Test
    fun `an opaque token has no permissions`() {
        assertTrue(JwtPermissions.permissions("0123456789abcdef0123456789abcdef").isEmpty())
        assertFalse(JwtPermissions.has("0123456789abcdef0123456789abcdef", "social:party"))
    }

    @Test
    fun `a JWT without the p claim has no permissions`() {
        val token = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhY2NvdW50LTEifQ.signature"
        assertTrue(JwtPermissions.permissions(token).isEmpty())
    }
}
