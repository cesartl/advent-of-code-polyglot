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
        return countSquares(grid)
    }

    private fun countSquares(grid: Grid<Char>): Int {
        val queue = ArrayDeque<Position>()
        queue.addAll(grid.map.keys)

        var squareCount = 0
        var current: Position
        while (queue.isNotEmpty()) {
            current = queue.removeFirst()
            val maxX = grid.xRange.last - current.x
            val maxY = grid.yRange.last - current.y
            val m = min(maxX, maxY)
            (1..m).forEach { d ->
                val corners = listOf(Position(d, 0), Position(0, d), Position(d, d)).map { it + current }
                if (grid.map.keys.containsAll(corners)) {
                    squareCount++
                }

            }
        }
        return squareCount
    }

    fun solve2(input: Sequence<String>): Int {
        val grid = parseGrid(input) {
            when (it) {
                '.' -> null
                else -> it
            }
        }
        return countRotated(grid) + countSquares(grid)
    }

    private fun countRotated(grid: Grid<Char>): Int {
        val queue = ArrayDeque<Position>()
        queue.addAll(grid.map.keys)

        var squareCount = 0
        var current: Position
        while (queue.isNotEmpty()) {
            current = queue.removeFirst()
            val maxX = grid.xRange.last - current.x
            val maxY = grid.yRange.last - current.y
            (1..maxY).forEach { y ->
                (1..maxX).forEach { x ->
                    val v = Position(x, y)
                    val r = v.rotate270()
                    val corners = listOf(current, current + v, current + r, current + r + v)
                    if (grid.map.keys.containsAll(corners)) {
                        squareCount++
                    }
                }
            }
        }
        return squareCount
    }
}
