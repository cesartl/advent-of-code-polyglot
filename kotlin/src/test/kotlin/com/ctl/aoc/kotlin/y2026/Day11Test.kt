package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day11Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 11) }

    val example = """foo""".lineSequence()

    @Test
    fun solve1() {
        println(Day11.solve1(example))
        println(Day11.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day11.solve2(example))
        println(Day11.solve2(puzzleInput))
    }
}
