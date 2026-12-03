package com.ctl.aoc.kotlin.y2026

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
//                        println("Found corners: $corners")
                        squareCount++
//                        println("queue size: ${queue.size}")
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
        val queue = ArrayDeque<Position>()
        queue.addAll(grid.map.keys)

        var squareCount = 0
        var current: Position
        while (queue.isNotEmpty()) {
            current = queue.removeFirst()
            val maxX = grid.xRange.last - current.x
            val maxY = grid.yRange.last - current.y
            ()
            val m = min(maxX, maxY)
            (1..m).forEach { d ->
                val corners = listOf(Position(d, 0), Position(0, d), Position(d, d)).map { it + current }
                if (grid.map.keys.containsAll(corners)) {
//                        println("Found corners: $corners")
                    squareCount++
//                        println("queue size: ${queue.size}")
                }

            }
        }
        return squareCount
    }
}