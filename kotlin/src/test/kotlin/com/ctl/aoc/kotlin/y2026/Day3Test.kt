package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day3Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 3) }

    val example = """#######
#######
#######
#######
#######
#######
#######

""".lineSequence()

    @Test
    fun solve1() {
        println(Day3.solve1(example))
        println(Day3.solve1(puzzleInput))
        //>262
    }

    @Test
    fun solve2() {
        println(Day3.solve2(example))
        println(Day3.solve2(puzzleInput))
        //>1105
    }
}
