package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day1Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 1) }

    val example = """57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76""".lineSequence()

    @Test
    fun solve1() {
        println(Day1.solve1(example))
        println(Day1.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day1.solve2(example))
        println(Day1.solve2(puzzleInput))
    }
}
