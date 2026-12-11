package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Dijkstra
import com.ctl.aoc.kotlin.utils.E
import com.ctl.aoc.kotlin.utils.Grid
import com.ctl.aoc.kotlin.utils.N
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.S
import com.ctl.aoc.kotlin.utils.W
import com.ctl.aoc.kotlin.utils.parseGrid
import kotlin.collections.get

object Day10 {
    fun solve1(input: String): Long {
        return input.splitToSequence("\n\n")
            .map { chunk ->
                parseGrid(chunk.lineSequence()) {
                    when (it) {
                        '.' -> null
                        else -> it
                    }
                }
            }
            .map { grid -> robotsToShelter(grid) }
            .fold(1L) { acc, count -> acc * count }
    }

    private fun robotsToShelter(grid: Grid<Char>): Long {
        val robots = grid.map.entries
            .asSequence()
            .filter { (_, c) -> c == '@' }
            .map { it.key }
            .toList()
        return robots.sumOf { robot -> moveToShelter(robot, grid) }
    }

    private fun moveToShelter(robot: Position, grid: Grid<Char>): Long {
        val r = Dijkstra.traverseIntPredicate(
            start = robot,
            end = { p -> grid.map[p] == 'S' },
            nodeGenerator = { p ->
                p.adjacent()
                    .filter { grid.inScope(it) }
                    .filter { grid.map[it] == null || grid.map[it] == 'S' || grid.map[it] == '@' }
            },
            distance = { _, _ -> 1 }
        )
        return r.steps.entries.first { grid.map.getOrDefault(it.key, '.') == 'S' }.value.toLong()
    }

    fun solve2(input: String): Long {
        return input.splitToSequence("\n\n")
            .map { chunk ->
                parseGrid(chunk.lineSequence()) {
                    when (it) {
                        '.' -> null
                        else -> it
                    }
                }
            }
            .map { grid -> broadCastRobotsToShelter(grid) }
            .fold(1L) { acc, count -> acc * count }
    }

    data class State(val robots: List<Position>, val shelters: List<Position>) {
        fun next(grid: Grid<Char>): Sequence<State> {
            return sequenceOf(N, S, E, W)
                .map { direction ->
                    robots.map { robot ->
                        val newRobot = direction.move(robot)
                        val valid = grid.map[newRobot] == null || grid.map[newRobot] == 'S' || grid.map[newRobot] == '@'
                        if (grid.inScope(newRobot) && valid) {
                            newRobot
                        } else {
                            robot
                        }
                    }
                }
                .map { State(it) }
        }

        fun isComplete(grid: Grid<Char>): Boolean {
            return robots.all { grid.map[it] == 'S' }
        }

        fun heuristic(grid: Grid<Char>): Int {

        }
    }

    private fun broadCastRobotsToShelter(grid: Grid<Char>): Long {
        val robots = grid.map.entries
            .asSequence()
            .filter { (_, c) -> c == '@' }
            .map { it.key }
            .toList()

        val shelters = grid.map.entries
            .asSequence()
            .filter { (_, c) -> c == '@' }
            .map { it.key }
            .toList()


        val r = Dijkstra.traverseIntPredicate(
            start = start,
            end = { it?.isComplete(grid) ?: false },
            nodeGenerator = { state -> state.next(grid) },
            distance = { _, _ -> 1 },
            heuristic =
        )
        return r.steps.entries.first { it.key.isComplete(grid) }.value.toLong()
    }
}