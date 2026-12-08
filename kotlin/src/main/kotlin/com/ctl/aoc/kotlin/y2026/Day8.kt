package com.ctl.aoc.kotlin.y2026


object Day8 {
    data class Spec(
        val seed: String,
        val start: Int,
        val length: Int
    )

    fun solve1(input: Sequence<String>): String {
        val (seed, start, length) = parseInput(input)
        val totalLength = start + length
        val password = passwords(seed)
            .onEach { println(it.length - seed.length) }
            .first { it.length >= totalLength }
        return password.substring(start - 1, start + length - 1)
    }

    fun solve2(input: Sequence<String>): String {
        val (seed, start, length) = parseInput(input)
        val realStart = 100000000000000L + start - 1
        return (0 until length).map {
            inferCharAt(seed, realStart + it)
        }.joinToString("")
    }

    private fun inferCharAt(seed: String, idx: Long): Char {
        if (idx < 0) {
            error("")
        }
        if (idx < seed.length) {
            return seed[idx.toInt()]
        }
        val appendedIdx = idx - seed.length
        var iUpper = 1L
        val f = { n: Long -> n * (n + 1) / 2 }
        while (f(iUpper) <= appendedIdx) {
            iUpper *= 2
        }
        //i is the step
        val i = binary(appendedIdx, 1, iUpper, f)
        val endIdx = f(i)
        val k = endIdx - appendedIdx - 1
        return inferCharAt(seed, i - 1 + k)
    }

    private fun binary(idx: Long, low: Long, high: Long, f: (Long) -> Long): Long {
        if (low > high) {
            return low
        }
        val mid = (low + high) / 2
        val result = f(mid)
        return if (result > idx) {
            binary(idx, low, mid - 1, f)
        } else {
            binary(idx, mid + 1, high, f)
        }
    }

    fun passwords(seed: String): Sequence<String> = sequence {
        var i = 1
        var current = seed
        while (true) {
            current += current.substring(i - 1, 2 * i - 1).reversed()
            yield(current)
            i++
        }
    }

    private fun parseInput(input: Sequence<String>): Spec {
        val lines = input.toList()
        val (l1, l2, l3) = lines
        val seed = l1.split(":")[1].trim()
        val start = l2.split(":")[1].trim().toInt()
        val length = l3.split(":")[1].trim().toInt()
        return Spec(seed, start, length)
    }
}
