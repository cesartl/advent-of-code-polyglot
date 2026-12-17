package com.ctl.aoc.kotlin.utils

data class Grid<T>(
    val map: Map<Position, T>,
    val xRange: IntRange,
    val yRange: IntRange
) {

    val topLeft = Position(xRange.first, yRange.first)
    val bottomRight = Position(xRange.last, yRange.last)

    fun inScope(position: Position): Boolean {
        val (x, y) = position
        return x in xRange && y in yRange
    }

    fun pointsInRange(): Sequence<Position> = sequence {
        yRange.forEach { y ->
            xRange.forEach { x ->
                yield(Position(x, y))
            }
        }
    }

    fun dijkstra(start: Position, walls: Set<T>, nodeGenerator: NodeGenerator<Position>): PathingResult<Position> {
        return Dijkstra.traverse(
            start = start,
            end = null,
            nodeGenerator = {
                nodeGenerator(it)
                    .filter { p -> inScope(p) }
                    .filter { p ->
                        val t = map[p]
                        t == null || !walls.contains(t)
                    }
            },
            distance = { a, b -> 1L },
        )
    }

    fun emptyPointsInRange(): Sequence<Position> = pointsInRange().filterNot { map.containsKey(it) }

    fun display(missingChar: Char = '.'): String = buildString {
        yRange.forEach { y ->
            xRange.forEach { x ->
                val t = map[Position(x, y)] ?: missingChar
                append(t)
            }
            append('\n')
        }
    }
}

fun <T> parseGrid(input: Sequence<String>, f: (Char) -> T?): Grid<T> {
    val map = mutableMapOf<Position, T>()
    input.filter { it.isNotEmpty() }.forEachIndexed { y, line ->
        line.forEachIndexed { x, c ->
            val p = Position(x, y)
            f(c)?.let {
                map[p] = it
            }
        }
    }
    val xRange = 0..<input.first().length
    val yRange = 0..<input.count { it.isNotEmpty() }
    return Grid(map, xRange, yRange)
}

fun parseGrid(input: Sequence<String>): Grid<Char> {
    return parseGrid(input) { it }
}
