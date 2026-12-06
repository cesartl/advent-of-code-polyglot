package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.InputUtils
import org.junit.jupiter.api.Test

import org.junit.jupiter.api.Assertions.*

internal class Day4Test {

    val puzzleInput by lazy { InputUtils.downloadAndGetLines(2026, 4) }

    val example = """rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???""".lineSequence()

    val example2="""rro??
?g
?g???
??r?????
??g?
??
yy?v?o
???v
b?g??
?y??v?or
????r?o
??
?????
?r??v?r""".lineSequence()

    @Test
    fun solve1() {
        println(Day4.solve1(example))
        println(Day4.solve1(puzzleInput))
    }

    @Test
    fun solve2() {
//        println(Day4.solve2(example2))
        println(Day4.solve2(puzzleInput))
    }
}
