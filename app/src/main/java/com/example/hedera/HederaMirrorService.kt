package com.example.hedera

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface HederaMirrorApi {
    @GET("api/v1/accounts/{accountId}")
    suspend fun getAccount(@Path("accountId") accountId: String): MirrorAccountResponse

    @GET("api/v1/tokens/{tokenId}")
    suspend fun getTokenInfo(@Path("tokenId") tokenId: String): MirrorTokenInfoResponse
}

class HederaMirrorRepository {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val testnetApi: HederaMirrorApi by lazy { buildApi(HederaNetwork.TESTNET) }
    private val mainnetApi: HederaMirrorApi by lazy { buildApi(HederaNetwork.MAINNET) }

    private fun buildApi(network: HederaNetwork): HederaMirrorApi {
        return Retrofit.Builder()
            .baseUrl(network.mirrorBaseUrl)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(HederaMirrorApi::class.java)
    }

    private fun apiFor(network: HederaNetwork): HederaMirrorApi = when (network) {
        HederaNetwork.TESTNET -> testnetApi
        HederaNetwork.MAINNET -> mainnetApi
    }

    suspend fun fetchAccountPortfolio(
        network: HederaNetwork,
        accountId: String
    ): Result<Pair<String, List<HederaTokenBalance>>> = runCatching {
        val cleanId = accountId.trim()
        require(HederaValidators.isValidHederaId(cleanId)) {
            "Invalid Hedera Account ID format (expected 0.0.x)"
        }

        val api = apiFor(network)
        val accountResp = api.getAccount(cleanId)
        val evmAddr = accountResp.evm_address ?: HederaValidators.entityIdToEvmAddress(cleanId)

        val results = mutableListOf<HederaTokenBalance>()

        // Always include native HBAR balance (8 decimals in tinybars)
        val tinybars = accountResp.balance?.balance ?: 0L
        results.add(
            HederaTokenBalance(
                tokenId = "HBAR",
                symbol = "HBAR",
                name = "Hedera Native HBAR",
                rawBalance = tinybars,
                decimals = 8,
                evmAddress = "0x0000000000000000000000000000000000000000"
            )
        )

        // Resolve up to 16 associated HTS fungible tokens with real symbol & decimals
        val tokenEntries = accountResp.balance?.tokens.orEmpty().take(16)
        for (entry in tokenEntries) {
            if (!HederaValidators.isValidHederaId(entry.tokenId)) continue
            val info = runCatching { api.getTokenInfo(entry.tokenId) }.getOrNull()
            if (info?.type == "NON_FUNGIBLE_UNIQUE") continue
            val decimals = info?.decimals?.toIntOrNull()?.coerceIn(0, 18) ?: 0
            results.add(
                HederaTokenBalance(
                    tokenId = entry.tokenId,
                    symbol = info?.symbol?.takeIf { it.isNotBlank() } ?: entry.tokenId,
                    name = info?.name?.takeIf { it.isNotBlank() } ?: "Hedera Token ${entry.tokenId}",
                    rawBalance = entry.balance,
                    decimals = decimals,
                    evmAddress = HederaValidators.entityIdToEvmAddress(entry.tokenId)
                )
            )
        }

        evmAddr to results
    }

    suspend fun lookupSingleToken(
        network: HederaNetwork,
        tokenId: String
    ): Result<HederaTokenBalance> = runCatching {
        val cleanToken = tokenId.trim()
        require(HederaValidators.isValidHederaId(cleanToken)) {
            "Invalid HTS Token ID format (expected 0.0.x)"
        }
        val info = apiFor(network).getTokenInfo(cleanToken)
        require(info.type != "NON_FUNGIBLE_UNIQUE") {
            "Only fungible HTS tokens can be wagered"
        }
        HederaTokenBalance(
            tokenId = cleanToken,
            symbol = info.symbol?.takeIf { it.isNotBlank() } ?: cleanToken,
            name = info.name?.takeIf { it.isNotBlank() } ?: "HTS Token $cleanToken",
            rawBalance = 0L,
            decimals = info.decimals?.toIntOrNull()?.coerceIn(0, 18) ?: 8,
            evmAddress = HederaValidators.entityIdToEvmAddress(cleanToken)
        )
    }
}
