package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.frequency

object Day1 {
    fun solve1(input: Sequence<String>): Int {
        return input
            .map { it.toInt() }
            .frequency()
            .entries
            .asSequence()
            .sortedByDescending { it.value }
            .take(3)
            .fold(1){acc, entry -> acc * entry.key}
    }

    fun solve2(input: Sequence<String>): Int {
        return input
            .map { it.toInt() }
            .frequency()
            .entries
            .asSequence()
            .sortedBy { it.value }
            .take(3)
            .fold(1){acc, entry -> acc * entry.key}
    }
}