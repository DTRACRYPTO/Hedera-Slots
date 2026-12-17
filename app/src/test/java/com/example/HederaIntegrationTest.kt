package com.example

import com.example.hedera.HederaNetwork
import com.example.hedera.HederaValidators
import com.example.hedera.HederaWalletBridge
import com.example.hedera.Keccak256
import com.example.hedera.WalletProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HederaIntegrationTest {

    @Test
    fun `keccak256 matches canonical empty-string Ethereum vector`() {
        val digestHex = Keccak256.hash(ByteArray(0)).joinToString("") { "%02x".format(it) }
        assertEquals(
            "c5d2460186f7233c927e7db2dcc703c0e500b653ca82273b7bfad8045d85a470",
            digestHex
        )
    }

    @Test
    fun `hedera id validator blocks path traversal and malformed inputs`() {
        assertTrue(HederaValidators.isValidHederaId("0.0.1001"))
        assertTrue(HederaValidators.isValidHederaId("0.0.429274"))
        assertFalse(HederaValidators.isValidHederaId("0.0.0"))
        assertFalse(HederaValidators.isValidHederaId("../tokens/0.0.1"))
        assertFalse(HederaValidators.isValidHederaId("0.0.1001?foo=bar"))
        assertFalse(HederaValidators.isValidHederaId(""))
    }

    @Test
    fun `entityIdToEvmAddress converts 0_0_1001 to canonical long-zero address`() {
        assertEquals(
            "0x00000000000000000000000000000000000003e9",
            HederaValidators.entityIdToEvmAddress("0.0.1001")
        )
    }

    @Test
    fun `buildCommitSpinPayload generates valid 4-byte selector plus 5 ABI words`() {
        val payload = HederaWalletBridge.buildCommitSpinPayload(
            provider = WalletProvider.HASHPACK,
            network = HederaNetwork.TESTNET,
            gameId = 2,
            tokenEvmAddress = "0x00000000000000000000000000000000000003e9",
            activeLines = 5,
            betPerLineSmallestUnits = 2500L
        )
        // 0x + 8 hex selector + 5 * 64 hex words = 330 characters
        assertEquals(330, payload.abiCalldataHex.length)
        assertTrue(payload.deepLinkUri.startsWith("hashpack://wc?uri="))
        assertTrue(payload.clientCommitHashHex.startsWith("0x"))
    }
}
