package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day12Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 12) }

    val example = """foo""".lineSequence()

    @Test
    fun solve1() {
        println(Day12.solve1(example))
        println(Day12.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day12.solve2(example))
        println(Day12.solve2(puzzleInput))
    }
}
