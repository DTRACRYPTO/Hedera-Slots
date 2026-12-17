package com.example.hedera

/**
 * Pure-Kotlin Keccak-256 (Ethereum / Hedera EVM standard, 0x01 domain separator) implementation.
 * Ensures commitSpin ABI function selectors and commit-reveal hashes match Solidity keccak256 exactly.
 */
object Keccak256 {

    private val RC = longArrayOf(
        0x0000000000000001L, 0x0000000000008082L, -0x7fffffffffff7f76L, -0x7fffffff7fff8000L,
        0x000000000000808bL, 0x0000000080000001L, -0x7fffffff7fff7f7fL, -0x7fffffffffff7ff7L,
        0x000000000000008aL, 0x0000000000000088L, 0x0000000080008009L, 0x000000008000000aL,
        0x000000008000808bL, -0x7fffffffffffff75L, -0x7fffffffffff7f77L, -0x7fffffffffff7ffdL,
        -0x7fffffffffff7ffeL, -0x7fffffffffffff80L, 0x000000000000800aL, -0x7fffffff7ffffff6L,
        -0x7fffffff7fff7f7fL, -0x7fffffffffff7f80L, 0x0000000080000001L, -0x7fffffff7fff7ff8L
    )

    private val RHO_OFFSETS = intArrayOf(
        0, 1, 62, 28, 27,
        36, 44, 6, 55, 20,
        3, 10, 43, 25, 39,
        41, 45, 15, 21, 8,
        18, 2, 61, 56, 14
    )

    private const val RATE_BYTES = 136 // (1600 - 2*256) / 8

    fun hash(input: ByteArray): ByteArray {
        val state = LongArray(25)
        val padded = pad(input)
        var offset = 0
        while (offset < padded.size) {
            for (i in 0 until RATE_BYTES / 8) {
                state[i] = state[i] xor bytesToLongLE(padded, offset + i * 8)
            }
            keccakF1600(state)
            offset += RATE_BYTES
        }
        val out = ByteArray(32)
        for (i in 0 until 4) {
            longToBytesLE(state[i], out, i * 8)
        }
        return out
    }

    fun functionSelectorHex(signature: String): String {
        val digest = hash(signature.toByteArray(Charsets.UTF_8))
        return digest.copyOfRange(0, 4).joinToString("") { "%02x".format(it) }
    }

    private fun pad(input: ByteArray): ByteArray {
        val rem = input.size % RATE_BYTES
        val padLen = RATE_BYTES - rem
        val out = ByteArray(input.size + padLen)
        System.arraycopy(input, 0, out, 0, input.size)
        out[input.size] = 0x01
        out[out.size - 1] = (out[out.size - 1].toInt() or 0x80).toByte()
        return out
    }

    private fun keccakF1600(a: LongArray) {
        val c = LongArray(5)
        val d = LongArray(5)
        val b = LongArray(25)

        for (round in 0 until 24) {
            // Theta
            for (x in 0 until 5) {
                c[x] = a[x] xor a[x + 5] xor a[x + 10] xor a[x + 15] xor a[x + 20]
            }
            for (x in 0 until 5) {
                d[x] = c[(x + 4) % 5] xor java.lang.Long.rotateLeft(c[(x + 1) % 5], 1)
            }
            for (y in 0 until 5) {
                for (x in 0 until 5) {
                    a[x + 5 * y] = a[x + 5 * y] xor d[x]
                }
            }

            // Rho and Pi
            for (y in 0 until 5) {
                for (x in 0 until 5) {
                    val idx = x + 5 * y
                    val newX = y
                    val newY = (2 * x + 3 * y) % 5
                    b[newX + 5 * newY] = java.lang.Long.rotateLeft(a[idx], RHO_OFFSETS[idx])
                }
            }

            // Chi
            for (y in 0 until 5) {
                val row = 5 * y
                for (x in 0 until 5) {
                    a[row + x] = b[row + x] xor (b[row + ((x + 1) % 5)].inv() and b[row + ((x + 2) % 5)])
                }
            }

            // Iota
            a[0] = a[0] xor RC[round]
        }
    }

    private fun bytesToLongLE(buf: ByteArray, offset: Int): Long {
        var v = 0L
        for (i in 0 until 8) {
            v = v or ((buf[offset + i].toLong() and 0xFFL) shl (8 * i))
        }
        return v
    }

    private fun longToBytesLE(v: Long, out: ByteArray, offset: Int) {
        for (i in 0 until 8) {
            out[offset + i] = ((v ushr (8 * i)) and 0xFFL).toByte()
        }
    }
}
