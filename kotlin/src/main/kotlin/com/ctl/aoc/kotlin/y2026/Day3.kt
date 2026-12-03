package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Grid
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.parseGrid
import kotlin.math.min


object Day3 {
    fun solve1(input: Sequence<String>): Int {
        val grid = parseGrid(input) {
            when (it) {
                '.' -> null
                else -> it
            }
        }
        return count(grid) { grid.squareCandidates(it) }
    }

    fun solve2(input: Sequence<String>): Int {
        val grid = parseGrid(input) {
            when (it) {
                '.' -> null
                else -> it
            }
        }
        return count(grid) { grid.allCandidates(it) }
    }

    private fun count(grid: Grid<Char>, candidates: (Position) -> Sequence<List<Position>>): Int {
        val trees = grid.map.keys
        return trees.sumOf { current ->
            candidates(current).count { trees.containsAll(it) }
        }
    }
}

private fun Grid<Char>.squareCandidates(current: Position): Sequence<List<Position>> {
    val grid = this
    return sequence {
        val maxX = grid.xRange.last - current.x
        val maxY = grid.yRange.last - current.y
        val m = min(maxX, maxY)
        (1..m).forEach { d ->
            listOf(Position(d, 0), Position(0, d), Position(d, d)).map { it + current }.run {
                yield(this)
            }
        }
    }
}

private fun Grid<Char>.allCandidates(current: Position): Sequence<List<Position>> {
    val grid = this
    return sequence {
        val maxX = grid.xRange.last - current.x
        val maxY = grid.yRange.last - current.y
        (0..maxY).forEach { y ->
            (1..maxX).forEach { x ->
                val v = Position(x, y)
                val r = v.rotate270()
                yield(listOf(current + v, current + r, current + r + v))
            }
        }
    }
}
