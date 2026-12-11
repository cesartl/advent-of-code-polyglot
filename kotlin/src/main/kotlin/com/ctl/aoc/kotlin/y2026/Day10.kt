package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Dijkstra
import com.ctl.aoc.kotlin.utils.E
import com.ctl.aoc.kotlin.utils.Grid
import com.ctl.aoc.kotlin.utils.N
import com.ctl.aoc.kotlin.utils.PathingResultInt
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.S
import com.ctl.aoc.kotlin.utils.W
import com.ctl.aoc.kotlin.utils.parseGrid
import com.ctl.aoc.util.JavaPriorityQueueIntTieBreaker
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
        return robots.sumOf { robot ->
            val r = moveToShelter(robot, grid)
            r.steps.entries.first { grid.map.getOrDefault(it.key, '.') == 'S' }.value.toLong()
        }
    }

    private fun moveToShelter(robot: Position, grid: Grid<Char>): PathingResultInt<Position> {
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
        return r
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

    data class State(
        val robots: List<Position>,
        val shelters: List<Position>,
        val sheltersDistances: List<PathingResultInt<Position>>
    ) {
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
                .map { this.copy(robots = it) }
        }

        fun isComplete(): Boolean {
            return robots == shelters
        }

        val heuristic: Int by lazy(LazyThreadSafetyMode.NONE){
            heuristic()
        }

        private fun heuristic(): Int {
            return robots.zip(sheltersDistances).maxOf { (robot, pathing) ->
                pathing.steps.getValue(robot)
            }
        }
    }

    private fun broadCastRobotsToShelter(grid: Grid<Char>): Long {
        val robots = grid.map.entries
            .asSequence()
            .filter { (_, c) -> c == '@' }
            .map { it.key }
            .toList()
        println("${robots.size} robots")

        val shelters = robots.map {
            val r = moveToShelter(it, grid)
            r.steps.entries.first { grid.map.getOrDefault(it.key, '.') == 'S' }.key
        }

        val pathing = shelters.map { shelter ->
            Dijkstra.traverseInt(
                start = shelter,
                end = null,
                nodeGenerator = { p ->
                    p.adjacent()
                        .filter { grid.inScope(it) }
                        .filter { grid.map[it] == null || grid.map[it] == 'S' || grid.map[it] == '@' }
                },
                distance = { _, _ -> 1 },
            )
        }

        val start = State(robots, shelters, pathing)

        val r = Dijkstra.traverseIntPredicate(
            start = start,
            end = { it?.isComplete() ?: false },
            nodeGenerator = { state -> state.next(grid) },
            distance = { _, _ -> 1 },
            heuristic = { state -> state.heuristic },
            queue = JavaPriorityQueueIntTieBreaker { it.heuristic }
        )
        println("Group done")
        return r.steps.entries.first { it.key.isComplete() }.value.toLong()
    }
}