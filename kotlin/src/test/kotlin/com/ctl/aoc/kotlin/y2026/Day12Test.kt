package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day12Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetString(2026, 12) }

    val example = """foo"""

    @Test
    fun solve1() {
        println(Day12.solve1(example))
        println(Day12.solve1(puzzleInput))
    }
}
