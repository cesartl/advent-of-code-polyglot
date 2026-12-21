package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import com.ctl.aoc.kotlin.utils.timedMs
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day9Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 9) }

    val example = """..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
""".lineSequence()

    @Test
    fun solve1() {
        println(Day9.solve1(example))
        println(Day9.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
//        println(Day9.solve2(example))
//        println(timedMs { Day9.solve2(puzzleInput) })
        println(timedMs { Day9.solve2Fast(puzzleInput) })
    }
}
