package com.fortnitecloudsync.partysocial

import com.fortnitecloudsync.eosparties.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.PrivateKey
import java.util.Base64

// Fake ids, fixed inputs, and values computed with Python's cryptography and
// json for the same inputs. They are not real accounts and hold no secret.
private const val ME = "0123456789abcdef0123456789abcdef"
private const val CONV = "11112222333344445555666677778888"
private const val MID = "AABBCCDDEEFF00112233445566778899"
private const val TST = 1765490000L

// The key at SEED, made with Python's Ed25519 implementation.
private const val SEED_B64 = "AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8="
private const val PUBLIC_B64 = "A6EHv/POEL4dcN0Y50vAmWfk1jCbpQ1fHdyGZBJVMbg="
private const val SIGNATURE_OF_ABC =
    "cc46d62d3754f41754b27b6ea2cb2c272bafa7a5a1f6062bd060f414e50caaeac2da66ad39cef4424a90236ea907b7d8057e3443dc5abfc9986967ee7213a407"

// Python computed these three bodies and signatures from build_body with the
// inputs above, so a change in key order, escaping or padding shows up here.
private const val BODY_HELLO =
    "eyJtaWQiOiJBQUJCQ0NEREVFRkYwMDExMjIzMzQ0NTU2Njc3ODg5OSIsInNpZCI6IjAxMjM0NTY3ODlhYmNkZWYwMTIzNDU2Nzg5YWJjZGVmIiwicmlkIjoiMTExMTIyMjIzMzMzNDQ0NDU1NTU2NjY2Nzc3Nzg4ODgiLCJtc2ciOiJoZWxsbyIsInRzdCI6MTc2NTQ5MDAwMCwic2VxIjoxLCJyZWMiOnRydWUsIm10cyI6W10sImN0eSI6IlBlcnNpc3RlbnQifQ=="
private const val SIG_HELLO =
    "PSFHW2zsoBjTrMYZ4eCwQwxiRC6eO1HwH2OscgPdJC/bS522/yRLljS3Ou4Z+9Nk9xUd2+DWn0SZNDlfoK/vCQ=="
private const val BODY_ACCENTED =
    "eyJtaWQiOiJBQUJCQ0NEREVFRkYwMDExMjIzMzQ0NTU2Njc3ODg5OSIsInNpZCI6IjAxMjM0NTY3ODlhYmNkZWYwMTIzNDU2Nzg5YWJjZGVmIiwicmlkIjoiMTExMTIyMjIzMzMzNDQ0NDU1NTU2NjY2Nzc3Nzg4ODgiLCJtc2ciOiJoXHUwMGU5bGxvIFx1MjYwMyIsInRzdCI6MTc2NTQ5MDAwMCwic2VxIjoxLCJyZWMiOnRydWUsIm10cyI6W10sImN0eSI6IlBlcnNpc3RlbnQifQ=="
private const val SIG_ACCENTED =
    "c+c4mYhjfrxITIsUWUxzwh6QUEACGI89aYSYXBs542QYXw963/z6jB4oFP6lkLCeY5AWqDAVP9OAXWMUSKt8Dg=="
private const val BODY_ESCAPES =
    "eyJtaWQiOiJBQUJCQ0NEREVFRkYwMDExMjIzMzQ0NTU2Njc3ODg5OSIsInNpZCI6IjAxMjM0NTY3ODlhYmNkZWYwMTIzNDU2Nzg5YWJjZGVmIiwicmlkIjoiMTExMTIyMjIzMzMzNDQ0NDU1NTU2NjY2Nzc3Nzg4ODgiLCJtc2ciOiJsaW5lXG5icmVhayBcInF1b3RlZFwiIiwidHN0IjoxNzY1NDkwMDAwLCJzZXEiOjEsInJlYyI6dHJ1ZSwibXRzIjpbXSwiY3R5IjoiUGVyc2lzdGVudCJ9"

private fun seedKey(): PrivateKey = Ed25519.fromRawPrivate(Base64.getDecoder().decode(SEED_B64))

private fun build(text: String): String = ChatBody.build(ME, CONV, text, messageId = MID, sentAtSeconds = TST)

private fun signatureOf(body: String): String =
    Base64.getEncoder().encodeToString(Ed25519.sign(seedKey(), body.toByteArray(Charsets.UTF_8) + byteArrayOf(0)))

class ChatBodyTest {

    @Test
    fun theBodyForPlainTextMatchesTheReference() {
        assertEquals(BODY_HELLO, build("hello"))
    }

    @Test
    fun accentedCharactersAreEscapedTheWayPythonEscapesThem() {
        assertEquals(BODY_ACCENTED, build("h\u00e9llo \u2603"))
    }

    @Test
    fun newlinesAndQuotesAreEscaped() {
        assertEquals(BODY_ESCAPES, build("line\nbreak \"quoted\""))
    }

    @Test
    fun theSignatureCoversTheBase64TextAndOneNulByte() {
        assertEquals(SIG_HELLO, signatureOf(BODY_HELLO))
        assertEquals(SIG_ACCENTED, signatureOf(BODY_ACCENTED))
    }

    @Test
    fun theRawKeyHalvesMatchTheReferenceAndSignTheSameBytes() {
        // The public half, as Epic's key service receives it.
        assertEquals(PUBLIC_B64, Base64.getEncoder().encodeToString(Ed25519.rawPublic(Ed25519.fromRawPublic(
            Base64.getDecoder().decode(PUBLIC_B64)
        ))))
        // The private half comes back out of its DER wrapper unchanged.
        assertEquals(SEED_B64, Base64.getEncoder().encodeToString(Ed25519.rawPrivate(seedKey())))
        // The signature of "abc" is the reference implementation's signature.
        val signature = Ed25519.sign(seedKey(), "abc".toByteArray(Charsets.UTF_8))
        assertEquals(SIGNATURE_OF_ABC, signature.joinToString("") { "%02x".format(it) })
    }

    @Test
    fun aBodyDecodesBackToItsText() {
        val body = ChatBody.decode(build("hello"))
        assertEquals("hello", body["msg"])
        assertEquals(MID, body["mid"])
        assertEquals(ME, body["sid"])
        assertEquals("Persistent", body["cty"])
        assertEquals(1L, body["seq"])
    }

    @Test
    fun aBodyThatIsNotJsonDecodesToNothingInsteadOfFailing() {
        assertTrue(ChatBody.decode("not base64 at all!!").isEmpty())
        assertTrue(ChatBody.decode("").isEmpty())
    }

    @Test
    fun aMessageIsBuiltFromItsBody() {
        val item = mapOf(
            "msgId" to "msg-1",
            "senderId" to "someone",
            "createdAt" to "2026-12-11T22:48:11.403Z",
            "message" to mapOf("body" to build("hello"))
        )
        val message = ChatBody.parseMessage(item, CONV, "dm")!!
        assertEquals("msg-1", message.id)
        assertEquals("someone", message.senderId)
        assertEquals("hello", message.text)
        assertEquals(CONV, message.conversationId)
        assertEquals("2026-12-11T22:48:11.403Z", message.sentAt.toString())
    }

    @Test
    fun systemEntriesHaveNoMessageAndAreSkipped() {
        assertNull(ChatBody.parseMessage(mapOf("msgId" to "x", "message" to "a system note"), CONV, "dm"))
        assertNull(ChatBody.parseMessage(mapOf("msgId" to "x"), CONV, "dm"))
    }
}
