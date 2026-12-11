package com.ctl.aoc.kotlin.y2019

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day15Test {

    val puzzleInput = InputUtils.getString(2019, 15).split(",").map { it.trim().toLong() }.toLongArray()

    @Test
    fun solve1() {
        println(Day15.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day15.solve2(puzzleInput))
    }
}