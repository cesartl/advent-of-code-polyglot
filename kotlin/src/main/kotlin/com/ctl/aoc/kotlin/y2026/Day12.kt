package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Dijkstra
import com.ctl.aoc.kotlin.utils.E
import com.ctl.aoc.kotlin.utils.Grid
import com.ctl.aoc.kotlin.utils.N
import com.ctl.aoc.kotlin.utils.Orientation
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.S
import com.ctl.aoc.kotlin.utils.W
import com.ctl.aoc.kotlin.utils.parseGrid

object Day12 {

    /**
     * A class that represents an entry point of a room. The offset is a coordinate offset
     */
    data class BoundaryPosition(val orientation: Orientation, val offset: Int) {
        fun opposite(): BoundaryPosition {
            return BoundaryPosition(orientation.opposite(), offset)
        }
    }

    /**
     * A class that represents an entry point on a tile
     */
    data class Doorway(
        val tile: Position,
        val boundary: BoundaryPosition
    )

    /**
     * From -> To -> Steps
     */
    typealias BoundaryPathing = Map<BoundaryPosition, Map<BoundaryPosition, Long>>

    data class RoomSpec(val name: Char, val recursive: Grid<Char>, val mundane: Grid<Char>) {

        val size = mundane.xRange.last + 1

        val mundanePaths: BoundaryPathing by lazy {
            val entries = mundane.map.entries
            val west = entries.first { (p, c) -> c == '.' && p.x == 0 }.key
            val east = entries.first { (p, c) -> c == '.' && p.x == size - 1 }.key
            val north = entries.first { (p, c) -> c == '.' && p.y == 0 }.key
            val south = entries.first { (p, c) -> c == '.' && p.y == size - 1 }.key

            val walls = setOf('#')

            val translation = mapOf(
                west to BoundaryPosition(W, west.y),
                east to BoundaryPosition(E, east.y),
                north to BoundaryPosition(N, north.x),
                south to BoundaryPosition(S, south.x),
            )

            sequenceOf(west, east, north, south).associate { start ->
                val pathing = mundane.dijkstra(start, walls) { it.adjacent() }
                translation.getValue(start) to sequenceOf(west, east, north, south)
                    .filterNot { end -> end == start }
                    .mapNotNull { end -> pathing.steps[end]?.let { translation.getValue(end) to it } }
                    .toMap()
            }
        }
    }


    class Workshop(val rooms: Map<Char, RoomSpec>) {

        val cache: MutableMap<Pair<Char, Int>, BoundaryPathing> = mutableMapOf()

        /**
         * Method that recursively compute the paths from the edges of the room
         */
        fun getPaths(roomName: Char, depth: Int): BoundaryPathing {
            //check cached value
            cache[roomName to depth]?.let { return it }
            val room = rooms.getValue(roomName)

            //At depth -1 no more recursion is needed and we can use the paths from the mundate map
            if (depth == -1) return room.mundanePaths

            //Otherwise we recursively compute the path for the room
            val size = room.size
            val grid = room.recursive

            //Helper function to check if a doorway is on the edge
            fun isEdge(doorway: Doorway): Boolean {
                val (tile, boundary) = doorway
                val (x, y) = tile
                return when (boundary.orientation) {
                    W -> x == grid.xRange.first
                    N -> y == grid.yRange.first
                    S -> y == grid.yRange.last
                    E -> x == grid.xRange.last
                }
            }

            /*
                The goal is to find all the positions on the grid that are on the edge. Then for each of those
                we recursively get the BoundaryPathing. Then we do a pathing on the parent grid. Two tile can communicate
                if they have Boundary conditions which align (same offset and opposite direction)
             */

            val edges: List<Doorway> = grid.map.keys
                .asSequence()
                //we only care about the edges
                .filter { p -> p.x == grid.xRange.first || p.y == grid.yRange.first || p.x == grid.xRange.last || p.y == grid.yRange.last }
                .flatMap { p ->
                    val roomRef = grid.map.getValue(p)
                    //Recursive call
                    val roomPaths = getPaths(roomRef, depth - 1)
                    roomPaths.keys.map { Doorway(p, it) }
                }
                .filter { isEdge(it) }
                .toList()

            //We compute path from all edges to all other tiles
            val allPathing = edges.associateWith { start ->
                Dijkstra.traverse(
                    start = start,
                    end = null,
                    nodeGenerator = { (tile, boundary) ->
                        sequence {
                            //first we check if it's connecting to another tile
                            boundary
                                .orientation
                                .move(tile)
                                .takeIf { grid.inScope(it) }
                                ?.let { yield(Doorway(it, boundary.opposite())) }

                            //Alternatively we check for travel to another boundary within the tile
                            val roomRef = grid.map.getValue(tile)
                            //Because this is cached we can just call the recursive method without worrying
                            val roomPaths = getPaths(roomRef, depth - 1)
                            //Here we use the pathing results to travel to another boundary within the same tile
                            roomPaths.getOrDefault(boundary, emptyMap()).keys
                                .asSequence()
                                .map { Doorway(tile, it) }
                                .forEach { yield(it) }
                        }
                    },
                    distance = { from, to ->
                        //The distance is either 1 if crossing a tile, or the distance stored in the child pathing
                        if (from.tile == to.tile) {
                            val roomRef = grid.map.getValue(from.tile)
                            //Because this is cached we can just call the recursive method without worrying
                            val roomPaths = getPaths(roomRef, depth - 1)
                            roomPaths.getValue(from.boundary).getValue(to.boundary)
                        } else {
                            check(from.boundary == to.boundary.opposite())
                            1
                        }
                    }
                )
            }

            //This method implement the final step. We need to remap the Boundary positions so their offset is relation
            //to the parent room rather than the child room
            fun adjustOffset(doorway: Doorway): BoundaryPosition {
                val boundary = doorway.boundary
                val (x, y) = doorway.tile
                return when (boundary.orientation) {
                    E, W -> boundary.copy(offset = boundary.offset + y * size)
                    N, S -> boundary.copy(offset = boundary.offset + x * size)
                }
            }

            //Now we only keep pathing to edges
            val result = buildMap {
                edges.forEach { start ->
                    val paths = allPathing.getValue(start)
                    val innerMap = buildMap {
                        edges.asSequence()
                            .filter { end -> end != start }
                            .forEach { end ->
                                paths.steps[end]?.let {
                                    put(adjustOffset(end), it)
                                }
                            }
                    }
                    if (innerMap.isNotEmpty()) {
                        put(adjustOffset(start), innerMap)
                    }
                }
            }
            cache[roomName to depth] = result
            return result
        }
    }

    fun solve1(input: String): Long {
        val rooms: Map<Char, RoomSpec> = parseSpecs(input).associateBy { it.name }
        val workshop = Workshop(rooms)
        val paths = workshop.getPaths('T', 8)
        return findShortedDistance(paths)
    }

    private fun findShortedDistance(paths: BoundaryPathing): Long = paths.entries.first { it.key.orientation == W }
        .value
        .entries
        .first { it.key.orientation == E }
        .value

    private val roomNameRegex = """Room "(\w)":""".toRegex()

    private fun parseSpecs(input: String): List<RoomSpec> {
        return input.splitToSequence("\n\n\n")
            .map { it.trim() }
            .filterNot { it.isEmpty() }
            .map { parseRoomSpec(it) }
            .toList()
    }

    private fun parseRoomSpec(input: String): RoomSpec {
        val (n, r, m) = input.split("\n\n")
        val name = roomNameRegex.matchEntire(n)?.groupValues?.drop(1)?.first()?.first() ?: error(n)
        val recursive = parseGrid(r.splitToSequence("\n"))
        val mundane = parseGrid(m.splitToSequence("\n"))
        return RoomSpec(name, recursive, mundane)
    }
}
