package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day6Test {

    val puzzleInput = InputUtils.downloadAndGetLines(2026, 6)

    val example = """foo""".lineSequence()

    @Test
    fun solve1() {
        println(Day6.solve1(example))
        println(Day6.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day6.solve2(example))
        println(Day6.solve2(puzzleInput))
    }
}
