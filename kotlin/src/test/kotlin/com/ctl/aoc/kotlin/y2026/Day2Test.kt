package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day2Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetString(2026, 2) }

    val example = """obbvb"""

    @Test
    fun solve1() {
        println(Day2.solve1(example))
        println(Day2.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day2.solve2("vrvbvg"))
        println(Day2.solve2("groovyyoyo"))
        println(Day2.solve2("roygbvroygbvroygbv"))
        println(Day2.solve2(puzzleInput))
    }
}
