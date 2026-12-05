package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.y2026.Day5.Button
import com.ctl.aoc.kotlin.y2026.Day5.updateDisplay
import com.ctl.aoc.kotlin.y2026.Day5.updateFourDigitDisplay
import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class Day5Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetString(2026, 5) }

    val example = "[9] [*9] [/2] [1->9] [oct] [bksp]"

    @Test
    fun solve1() {
        println(Day5.solve1(example))
        println(Day5.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day5.solve2(puzzleInput))
    }
}
