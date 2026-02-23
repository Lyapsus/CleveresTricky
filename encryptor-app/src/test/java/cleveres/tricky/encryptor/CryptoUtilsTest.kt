package cleveres.tricky.encryptor

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CryptoUtilsTest {

    // Mock Signer
    class MockSigner : Signer {
        override fun generateKey() {
            // No-op
        }

        override fun getPublicKeyBase64(): String? {
            return "MOCK_PUBLIC_KEY"
        }

        override fun signData(data: ByteArray): String {
            return "MOCK_SIGNATURE"
        }
    }

    @Before
    fun setUp() {
        CryptoUtils.signer = MockSigner()
    }

    @Test
    fun testEncryptAndWriteCboxStructure() {
        // 1. Generate Key (Mocked)
        CryptoUtils.generateSigningKey()

        // Verify key exists
        assertEquals("Public key mismatch", "MOCK_PUBLIC_KEY", CryptoUtils.getPublicKeyBase64())

        // 2. Encrypt Data
        val outputStream = ByteArrayOutputStream()
        val xmlContent = "<root>test</root>"
        val author = "Test Author"
        val password = "StrongPassword123"

        CryptoUtils.encryptAndWriteCbox(outputStream, xmlContent, author, password)

        val outputBytes = outputStream.toByteArray()

        // 3. Verify Structure
        // [4 bytes: "CBOX"]
        val magic = String(outputBytes.sliceArray(0 until 4))
        assertEquals("Magic bytes mismatch", "CBOX", magic)

        // [4 bytes: version 1]
        // Big endian integer 1 is 00 00 00 01
        val version = outputBytes.sliceArray(4 until 8)
        assertArrayEquals("Version mismatch", byteArrayOf(0, 0, 0, 1), version)

        // [16 bytes: Salt]
        // [12 bytes: IV]
        // Total header size = 4 + 4 + 16 + 12 = 36 bytes
        assertTrue("Output too short", outputBytes.size > 36)

        val salt = outputBytes.sliceArray(8 until 24)
        assertEquals("Salt length mismatch", 16, salt.size)

        val iv = outputBytes.sliceArray(24 until 36)
        assertEquals("IV length mismatch", 12, iv.size)

        // Ciphertext follows
        val ciphertext = outputBytes.sliceArray(36 until outputBytes.size)
        assertTrue("Ciphertext should not be empty", ciphertext.isNotEmpty())
    }
}
