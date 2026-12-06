package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Dijkstra
import com.ctl.aoc.kotlin.utils.InputUtils
import com.ctl.aoc.kotlin.utils.Position
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import kotlin.time.measureTimedValue

internal class Day6Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 6) }

    val example = """7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3""".lineSequence()

    @Test
    fun solve1() {
        println(Day6.solve1(example))
        println(Day6.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
        println(Day6.solve2(puzzleInput))
    }
}
