package com.fortnitecloudsync.partysocial

import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.Signature
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec

// Ed25519 with only the JDK. Java 15 and later ship the algorithm as "Ed25519",
// so no library is needed.
//
// Epic's key service wants the raw 32-byte halves, but the JDK wraps a key in
// DER: a private key in PKCS#8 and a public key in X.509. Both wrappers are a
// fixed 16-byte header in front of the raw bytes for this algorithm, so this
// object adds or removes that header. That is the whole conversion.
object Ed25519 {

    private val privateHeader = byteArrayOf(
        0x30, 0x2e, 0x02, 0x01, 0x00, 0x30, 0x05, 0x06, 0x03,
        0x2b, 0x65, 0x70, 0x04, 0x22, 0x04, 0x20
    )

    private val publicHeader = byteArrayOf(
        0x30, 0x2a, 0x30, 0x05, 0x06, 0x03, 0x2b, 0x65, 0x70, 0x03, 0x21, 0x00
    )

    fun generate(): KeyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()

    fun rawPublic(key: PublicKey): ByteArray {
        val encoded = key.encoded
        require(encoded.size == publicHeader.size + 32) { "not an Ed25519 public key" }
        return encoded.copyOfRange(publicHeader.size, encoded.size)
    }

    fun rawPrivate(key: PrivateKey): ByteArray {
        val encoded = key.encoded
        require(encoded.size == privateHeader.size + 32) { "not an Ed25519 private key" }
        return encoded.copyOfRange(privateHeader.size, encoded.size)
    }

    fun fromRawPrivate(raw: ByteArray): PrivateKey {
        require(raw.size == 32) { "an Ed25519 private key is 32 bytes" }
        return KeyFactory.getInstance("Ed25519").generatePrivate(PKCS8EncodedKeySpec(privateHeader + raw))
    }

    fun fromRawPublic(raw: ByteArray): PublicKey {
        require(raw.size == 32) { "an Ed25519 public key is 32 bytes" }
        return KeyFactory.getInstance("Ed25519").generatePublic(X509EncodedKeySpec(publicHeader + raw))
    }

    fun sign(key: PrivateKey, message: ByteArray): ByteArray =
        Signature.getInstance("Ed25519").run {
            initSign(key)
            update(message)
            sign()
        }

    fun verify(key: PublicKey, message: ByteArray, signature: ByteArray): Boolean =
        Signature.getInstance("Ed25519").run {
            initVerify(key)
            update(message)
            verify(signature)
        }
}
