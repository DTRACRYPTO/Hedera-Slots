package com.example.hedera

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import java.net.URLEncoder
import java.security.SecureRandom

/**
 * Generates WalletConnect v2 pairing URIs, HashPack / Champagne Wallet Android deep-link Intents,
 * and ABI-encoded calldata for AureliaSlotsVault.commitSpin / settleSpin on Hedera HSCS.
 */
object HederaWalletBridge {

    private val secureRandom = SecureRandom()

    data class SpinCommitmentPayload(
        val clientSecretHex: String,
        val clientCommitHashHex: String,
        val abiCalldataHex: String,
        val vaultContractAddress: String,
        val deepLinkUri: String
    )

    fun createWalletConnectUri(network: HederaNetwork): String {
        val topicBytes = ByteArray(32)
        val symKeyBytes = ByteArray(32)
        secureRandom.nextBytes(topicBytes)
        secureRandom.nextBytes(symKeyBytes)

        val topic = topicBytes.toHexString()
        val symKey = symKeyBytes.toHexString()
        val rawProjectId = BuildConfig.WALLETCONNECT_PROJECT_ID.trim()
        val projectId = if (rawProjectId.isNotEmpty() && !rawProjectId.startsWith("YOUR_")) rawProjectId else ""
        val projectQuery = if (projectId.isNotEmpty()) "&projectId=$projectId" else ""
        val chainQuery = URLEncoder.encode(network.caipChainId, "UTF-8")
        return "wc:$topic@2?relay-protocol=irn&symKey=$symKey&chains=$chainQuery$projectQuery"
    }

    fun launchWalletDeepLink(
        context: Context,
        provider: WalletProvider,
        wcUri: String
    ): Boolean {
        val encodedWc = URLEncoder.encode(wcUri, "UTF-8")
        val primaryUri = Uri.parse("${provider.deepLinkPrefix}$encodedWc")

        if (tryStartActivity(context, primaryUri)) return true

        if (provider.fallbackPrefix.isNotEmpty()) {
            val fallbackUri = Uri.parse("${provider.fallbackPrefix}$encodedWc")
            if (tryStartActivity(context, fallbackUri)) return true
        }

        // Universal WalletConnect fallback
        return tryStartActivity(context, Uri.parse(wcUri))
    }

    private fun tryStartActivity(context: Context, uri: Uri): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    /**
     * Builds the cryptographic commit secret, commitment hash, and ABI-encoded calldata for:
     * AureliaSlotsVault.commitSpin(uint8 gameId, address token, uint8 activeLines, int64 betPerLine, bytes32 clientCommitHash)
     */
    fun buildCommitSpinPayload(
        provider: WalletProvider,
        network: HederaNetwork,
        gameId: Int,
        tokenEvmAddress: String,
        activeLines: Int,
        betPerLineSmallestUnits: Long
    ): SpinCommitmentPayload {
        val secretBytes = ByteArray(32)
        secureRandom.nextBytes(secretBytes)
        val secretHex = "0x" + secretBytes.toHexString()

        // Solidity AureliaSlotsVault verifies keccak256(abi.encodePacked(clientSecret))
        val commitHashBytes = Keccak256.hash(secretBytes)
        val commitHashHex = "0x" + commitHashBytes.toHexString()

        val cleanToken = if (HederaValidators.isValidEvmAddress(tokenEvmAddress)) {
            tokenEvmAddress.removePrefix("0x").lowercase()
        } else {
            "0000000000000000000000000000000000000000"
        }

        val selector = Keccak256.functionSelectorHex("commitSpin(uint8,address,uint8,int64,bytes32)")
        val wordGameId = gameId.toLong().toAbiWord()
        val wordToken = cleanToken.padStart(64, '0')
        val wordLines = activeLines.toLong().toAbiWord()
        val wordBet = betPerLineSmallestUnits.toAbiWord()
        val wordCommit = commitHashBytes.toHexString().padStart(64, '0')

        val calldata = "0x$selector$wordGameId$wordToken$wordLines$wordBet$wordCommit"
        val contractAddr = BuildConfig.HEDERA_VAULT_CONTRACT_ADDRESS.trim()
            .takeIf { HederaValidators.isValidEvmAddress(it) }
            ?: "Unconfigured (set HEDERA_VAULT_CONTRACT_ADDRESS)"

        val wcUri = createWalletConnectUri(network)
        val encodedWc = URLEncoder.encode(wcUri, "UTF-8")
        val deepLink = "${provider.deepLinkPrefix}$encodedWc"

        return SpinCommitmentPayload(
            clientSecretHex = secretHex,
            clientCommitHashHex = commitHashHex,
            abiCalldataHex = calldata,
            vaultContractAddress = contractAddr,
            deepLinkUri = deepLink
        )
    }

    private fun Long.toAbiWord(): String = java.lang.Long.toHexString(this).padStart(64, '0')

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }
}
