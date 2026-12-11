package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.E
import com.ctl.aoc.kotlin.utils.Graph
import com.ctl.aoc.kotlin.utils.N
import com.ctl.aoc.kotlin.utils.Orientation
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.S
import com.ctl.aoc.kotlin.utils.W


/**
 * The wires are arranged in a two-dimensional grid of tiles:
 *
 *     | is a vertical wire connecting north and south.
 *     - is a horizontal wire connecting east and west.
 *     L is a 90-degree bend connecting north and east.
 *     J is a 90-degree bend connecting north and west.
 *     7 is a 90-degree bend connecting south and west.
 *     F is a 90-degree bend connecting south and east.
 *     . is ground; there is no wire in this tile.
 */
private fun Char.connect(): Pair<Orientation, Orientation>? = when (this) {
    '|' -> N to S
    '-' -> E to W
    'L' -> N to E
    'J' -> N to W
    '7' -> S to W
    'F' -> S to E
    else -> null
}

private const val traces = "|-LJ7F"
private val tracesLookup: Map<Set<Orientation>, Char> = traces
    .asSequence()
    .associateBy { it.connect()?.toList()?.toSet() ?: error("") }

private val tracesPrintTime = mapOf(
    '|' to 2L,
    '-' to 3L,
    'F' to 5L,
    '7' to 7L,
    'L' to 11L,
    'J' to 13L,
)

data class Mainboard(
    val graph: Graph<Position>,
    val yRange: IntRange,
    val xRange: IntRange,
    val charMap: Map<Position, Char>
) {
    fun inRange(position: Position): Boolean {
        val (x, y) = position
        return x in xRange && y in yRange
    }

    fun display(): String = buildString {
        yRange.forEach { y ->
            xRange.forEach { x ->
                val c = charMap[Position(x, y)] ?: '.'
                append(c)
            }
            append('\n')
        }
    }

    fun printTime(): Long {
        return charMap.entries
            .asSequence()
            .filter { it.value != '#' }
            .sumOf {
                val (x, y) = it.key
                val c = tracesPrintTime.getValue(it.value)
                val factor = (1 + x * 1000 + y)
                c * factor
            }
    }
}

private fun buildMainboard(input: Sequence<String>): Mainboard {
    val graph = Graph<Position>()
    val connections = mutableSetOf<Pair<Position, Position>>()
    val charMap: MutableMap<Position, Char> = mutableMapOf()
    input.filter { it.isNotEmpty() }.forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            val p = Position(x, y)
            if (c != '.') {
                charMap[p] = c
                c.connect()?.let { (a, b) ->
                    connections.add(p to a.move(p))
                    connections.add(p to b.move(p))
                }
            }
        }
    }
    connections.forEach { (left, right) ->
        if (connections.contains(right to left)) {
            graph.addEdge(left, right)
        }
    }
    val yRange = 0..<input.count { it.isNotEmpty() }
    val xRange = input.first().indices
    return Mainboard(graph, yRange, xRange, charMap)
}

private fun Map<Position, Char>.allowedTraces(p: Position, mainboard: Mainboard): List<Char> {
    return traces.asSequence()
        .filter { isAllowed(it, p, mainboard) }
        .toList()
}

private fun Map<Position, Char>.isAllowed(trace: Char, p: Position, mainboard: Mainboard): Boolean {
    val connections = trace.connect()?.toList()?.toSet() ?: error("no connections for $trace")
    val other = setOf(N, S, E, W) - connections
    val a = connections
        .asSequence()
        .map { it.move(p) }
        .all { to -> mainboard.inRange(to) && canConnect(p, to, mainboard) }
    val b = other
        .asSequence()
        .map { it.move(p) }
        .filter { mainboard.inRange(it) }
        .none { to -> canConnect(p, to, mainboard, false) }
    return a && b
}

private fun Map<Position, Char>.canConnect(
    from: Position,
    to: Position,
    mainboard: Mainboard,
    b: Boolean = true
): Boolean {
    val trace = this[to] ?: return b
    val connections = trace.connect() ?: return false
    return connections.toList()
        .asSequence()
        .map { it.move(to) }
        .filter { mainboard.inRange(it) }
        .any { it == from }
}

object Day9 {
    fun solve1(input: Sequence<String>): Long {
        val mainboard = buildMainboard(input)
        println(mainboard.display())

        val grid = mainboard.charMap.toMutableMap()


        do {
            var updated = false
            mainboard.yRange.forEach { y ->
                mainboard.xRange.forEach { x ->
                    val p = Position(x, y)
                    if (!grid.containsKey(p)) {
                        val allowedTraces = grid.allowedTraces(p, mainboard)
//                        println("$p: $allowedTraces")
                        if (allowedTraces.size == 1) {
                            updated = true
                            grid[p] = allowedTraces.first()
                        }
                    }
                }
            }
        } while (updated)
        val updatedMainboard = mainboard.copy(charMap = grid)
        println(updatedMainboard.display())
        return updatedMainboard.printTime()
    }

    fun solve2(input: Sequence<String>): Int {
        TODO()
    }
}
