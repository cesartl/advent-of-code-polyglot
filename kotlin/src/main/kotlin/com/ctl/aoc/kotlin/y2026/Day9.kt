package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.E
import com.ctl.aoc.kotlin.utils.Graph
import com.ctl.aoc.kotlin.utils.Grid
import com.ctl.aoc.kotlin.utils.N
import com.ctl.aoc.kotlin.utils.Orientation
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.S
import com.ctl.aoc.kotlin.utils.W
import com.ctl.aoc.kotlin.utils.dijkstra
import com.ctl.aoc.kotlin.utils.parseGrid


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

private val tracesPrintTime = mapOf(
    '|' to 2L,
    '-' to 3L,
    'F' to 5L,
    '7' to 7L,
    'L' to 11L,
    'J' to 13L,
)

fun Grid<Char>.display(): String = buildString {
    yRange.forEach { y ->
        xRange.forEach { x ->
            val c = map[Position(x, y)] ?: '.'
            append(c)
        }
        append('\n')
    }
}

fun Grid<Char>.printTime(): Long {
    return map.entries
        .asSequence()
        .filter { it.value != '#' }
        .sumOf {
            val (x, y) = it.key
            val c = tracesPrintTime.getValue(it.value)
            val factor = (1 + x * 1000 + y)
            c * factor
        }
}

private fun buildMainboard(input: Sequence<String>): Grid<Char> {
    val grid = parseGrid(input) {
        when (it) {
            '.' -> null
            else -> it
        }
    }
    return grid
}

private fun Map<Position, Char>.allowedTraces(p: Position, mainboard: Grid<Char>): List<Char> {
    return tracesPrintTime.keys.asSequence()
        .filter { isAllowed(it, p, mainboard) }
        .toList()
}

private fun Map<Position, Char>.isAllowed(trace: Char, p: Position, mainboard: Grid<Char>): Boolean {
    val connections = trace.connect()?.toList()?.toSet() ?: error("no connections for $trace")
    val other = setOf(N, S, E, W) - connections
    val a = connections
        .asSequence()
        .map { it.move(p) }
        .all { to -> mainboard.inScope(to) && canConnect(p, to, mainboard) }
    val b = other
        .asSequence()
        .map { it.move(p) }
        .filter { mainboard.inScope(it) }
        .none { to -> canConnect(p, to, mainboard, false) }
    return a && b
}

private fun Map<Position, Char>.canConnect(
    from: Position,
    to: Position,
    mainboard: Grid<Char>,
    b: Boolean = true
): Boolean {
    val trace = this[to] ?: return b
    val connections = trace.connect() ?: return false
    return connections.toList()
        .asSequence()
        .map { it.move(to) }
        .filter { mainboard.inScope(it) }
        .any { it == from }
}

object Day9 {
    fun solve1(input: Sequence<String>): Long {
        val updatedMainboard = fillKnownTraces(input)
        println(updatedMainboard.display())
        return updatedMainboard.printTime()
    }

    private fun fillKnownTraces(input: Sequence<String>): Grid<Char> {
        val mainboard = buildMainboard(input)
        println(mainboard.display())
        val map = mainboard.map.toMutableMap()
        do {
            var updated = false
            mainboard.yRange.forEach { y ->
                mainboard.xRange.forEach { x ->
                    val p = Position(x, y)
                    if (!map.containsKey(p)) {
                        val allowedTraces = map.allowedTraces(p, mainboard)
                        if (allowedTraces.size == 1) {
                            updated = true
                            map[p] = allowedTraces.first()
                        }
                    }
                }
            }
        } while (updated)
        val updatedMainboard = mainboard.copy(map = map)
        return updatedMainboard
    }

    fun solve2(input: Sequence<String>): Long {
        val updatedMainboard = fillKnownTraces(input)
        val full = backtrack(mainboard = updatedMainboard) ?: error("couldn't build full board")
        println(full.display())
        return full.printTime()
    }

    private fun backtrack(mainboard: Grid<Char>): Grid<Char>? {
        if (reject(mainboard)) {
            return null
        }
        if (accept(mainboard)) {
            return mainboard
        }
        val p = mainboard.emptyPointsInRange()
            .minBy { mainboard.map.allowedTraces(it, mainboard).size }

        mainboard.map.allowedTraces(p, mainboard).forEach { trace ->
            if (!createsInnerLoop(p, trace, mainboard)) {
                val newMap = mainboard.map + (p to trace)
                backtrack(mainboard.copy(map = newMap))?.let { return it }
            }
        }
        return null
    }

    fun createsInnerLoop(p: Position, trace: Char, mainboard: Grid<Char>): Boolean {
        val (a, b) = trace.connect() ?: error("no connections for $trace")
        val visited = mutableSetOf<Position>()
        val queue = ArrayDeque<Position>()
        visited.add(p)
        queue.addFirst(a.move(p))
        queue.addFirst(b.move(p))
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            visited.add(current)
            // if a connecting tile is empty we cannot have an inner loop
            val c = mainboard.map[current] ?: return false
            val directions = c.connect()?.toList() ?: error("")
            directions.asSequence()
                .map { it.move(current) }
                .filter { !visited.contains(it) }
                .forEach { queue.addFirst(it) }
        }
        val tracesCount = mainboard.map.count { (_, c) -> c != '#' }
        val empty = mainboard.emptyPointsInRange().count()
        return visited.size < tracesCount + empty
    }

    private fun reject(mainboard: Grid<Char>): Boolean {
        return mainboard.emptyPointsInRange()
            .any { mainboard.map.allowedTraces(it, mainboard).isEmpty() }
    }

    private fun accept(mainboard: Grid<Char>): Boolean {
        if (mainboard.emptyPointsInRange().count() > 0) {
            return false
        }
        val graph = Graph<Position>()
        val connections = mutableSetOf<Pair<Position, Position>>()
        mainboard.map.entries
            .asSequence()
            .filterNot { it.value == '#' }
            .forEach { (p, c) ->
                val (a, b) = c.connect() ?: error("no connections for $c")
                connections.add(p to a.move(p))
                connections.add(p to b.move(p))
            }
        connections.forEach { (left, right) ->
            if (connections.contains(right to left)) {
                graph.addEdge(left, right)
            }
        }
        val start = mainboard.map.entries.first { (_, c) -> c != '#' }.key
        val r = graph.dijkstra(start = start, end = null)
        val mapCount = mainboard.map.count { (_, c) -> c != '#' }
        println("map count: $mapCount")
        println("step size ${r.steps.size}")
        return r.steps.size == mapCount
    }
}
