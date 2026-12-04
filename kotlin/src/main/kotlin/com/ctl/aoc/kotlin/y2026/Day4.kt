package com.ctl.aoc.kotlin.y2026

object Day4 {
    fun solve1(input: Sequence<String>): Int {
        return input.sumOf {
            val pattern = findRepeatingPattern(it)
            pattern.length
        }
    }

    fun solve2(input: Sequence<String>): Int {
        val bigBarcode = input.joinToString("")
        return generateSequence(6) { it + 1 }
            .first { canMatchLength(bigBarcode, it) }
    }

    private fun canMatchLength(barcode: String, length: Int): Boolean {
        val colourByRemainder = mutableMapOf<Int, Char>()
        barcode.indices.forEach {
            val c = barcode[it]
            val r = it % length
            if (c != '?' && colourByRemainder.computeIfAbsent(r) { c } != c) {
                return false
            }
        }
        return true
    }


    //part 1
    data class State(val prefix: String, val idx: Int)

    private fun findRepeatingPattern(barcode: String): String {
        val queue = ArrayDeque<State>()
        queue.addFirst(State("", 0))
        while (queue.isNotEmpty()) {
            val (prefix, idx) = queue.removeLast()
            if (isMatching(barcode, prefix)) {
                return prefix
            }
            val c = barcode[idx]
            if (c == '?') {
                "roygbv".forEach {
                    queue.addFirst(State(prefix + it, idx + 1))
                }
            } else {
                queue.addFirst(State(prefix + c, idx + 1))
            }
        }
        error("not found")
    }

    private fun isMatching(barcode: String, pattern: String): Boolean {
        if (pattern.isEmpty()) {
            return false
        }
        return barcode.asSequence()
            .withIndex()
            .all { (index, c) ->
                if (c == '?') {
                    true
                } else {
                    c == pattern[index % pattern.length]
                }
            }
    }
}
