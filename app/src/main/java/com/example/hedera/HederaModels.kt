package com.example.hedera

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

enum class HederaNetwork(
    val label: String,
    val caipChainId: String,
    val mirrorBaseUrl: String
) {
    TESTNET(
        label = "Hedera Testnet",
        caipChainId = "hedera:testnet",
        mirrorBaseUrl = "https://testnet.mirrornode.hedera.com/"
    ),
    MAINNET(
        label = "Hedera Mainnet",
        caipChainId = "hedera:mainnet",
        mirrorBaseUrl = "https://mainnet-public.mirrornode.hedera.com/"
    )
}

enum class WalletProvider(
    val displayName: String,
    val deepLinkPrefix: String,
    val fallbackPrefix: String
) {
    HASHPACK(
        displayName = "HashPack",
        deepLinkPrefix = "hashpack://wc?uri=",
        fallbackPrefix = "https://link.hashpack.app/wc?uri="
    ),
    CHAMPAGNE(
        displayName = "Champagne Wallet",
        deepLinkPrefix = "champagne://wc?uri=",
        fallbackPrefix = ""
    )
}

data class HederaTokenBalance(
    val tokenId: String,
    val symbol: String,
    val name: String,
    val rawBalance: Long,
    val decimals: Int,
    val evmAddress: String
) {
    val isHbar: Boolean get() = tokenId == "HBAR"

    fun formattedBalance(): String {
        val divisor = Math.pow(10.0, decimals.toDouble())
        val value = rawBalance.toDouble() / divisor
        return if (decimals == 0) {
            rawBalance.toString()
        } else {
            "%.${decimals.coerceAtMost(4)}f".format(value).trimEnd('0').trimEnd('.')
        }
    }

    fun smallestUnitsForBet(wholeUnits: Double): Long {
        val factor = Math.pow(10.0, decimals.toDouble())
        return (wholeUnits * factor).toLong().coerceAtLeast(1L)
    }
}

@JsonClass(generateAdapter = true)
data class MirrorAccountResponse(
    val account: String? = null,
    val evm_address: String? = null,
    val balance: MirrorBalance? = null
)

@JsonClass(generateAdapter = true)
data class MirrorBalance(
    val balance: Long = 0L,
    val tokens: List<MirrorAccountToken> = emptyList()
)

@JsonClass(generateAdapter = true)
data class MirrorAccountToken(
    @Json(name = "token_id") val tokenId: String,
    val balance: Long = 0L
)

@JsonClass(generateAdapter = true)
data class MirrorTokenInfoResponse(
    @Json(name = "token_id") val tokenId: String? = null,
    val symbol: String? = null,
    val name: String? = null,
    val decimals: String? = null,
    val type: String? = null
)

object HederaValidators {
    private val ACCOUNT_OR_TOKEN_REGEX = Regex("^0\\.0\\.[1-9][0-9]{0,10}$")
    private val EVM_ADDRESS_REGEX = Regex("^0x[0-9a-fA-F]{40}$")

    fun isValidHederaId(id: String): Boolean = ACCOUNT_OR_TOKEN_REGEX.matches(id.trim())

    fun isValidEvmAddress(addr: String): Boolean = EVM_ADDRESS_REGEX.matches(addr.trim())

    /**
     * Converts a Hedera entity ID (0.0.<num>) into its canonical 20-byte long-zero EVM address.
     */
    fun entityIdToEvmAddress(entityId: String): String {
        val trimmed = entityId.trim()
        if (!isValidHederaId(trimmed)) return "0x0000000000000000000000000000000000000000"
        val parts = trimmed.split(".")
        val shard = parts[0].toLongOrNull() ?: 0L
        val realm = parts[1].toLongOrNull() ?: 0L
        val num = parts[2].toLongOrNull() ?: 0L
        return "0x%08x%016x%016x".format(shard, realm, num)
    }
}
