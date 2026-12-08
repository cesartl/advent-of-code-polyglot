package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day8Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 8) }

    val example = """Seed: abcde
Password start: 60
Password length: 8""".lineSequence()

    @Test
    fun solve1() {
        println(Day8.solve1(example))
        println(Day8.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
//        println(Day8.solve2(example))
        println(Day8.solve2(puzzleInput))
    }
}
