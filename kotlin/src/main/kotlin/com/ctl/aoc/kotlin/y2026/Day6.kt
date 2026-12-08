package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Graph
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.dijkstra

object Day6 {

    fun solve1(input: Sequence<String>): Int {
        val graph = buildGraph(input)
        val corners = graph.allNodes()
            .filter { node -> graph.outgoingNodes(node).size == 2 }
            .toList()
        val cornerDistances: List<Map<Int, Long>> = corners.map { graph.dijkstra(it, end = null).steps }
        return graph.allNodes()
            .find { node ->
                //The center node should be the only node equidistant from all corners
                cornerDistances.map { distances -> distances[node] }
                    .distinct().size == 1
            } ?: error("Could not find center")
    }

    fun solve2(input: Sequence<String>): Position {
        val grid: Map<Int, Position> = buildGrid(input)
        val answer = rotateAndFind(grid, 2026)
        if(answer!= null){
            return answer
        }
        //we need to flip the grip
        val flipped = grid.mapValues { (_, p) -> Position(p.y, p.x) }
        return rotateAndFind(flipped, 2026) ?: error("Could not find center")
    }

    fun buildGrid(input: Sequence<String>): Map<Int, Position> {
        val graph = buildGraph(input)
        val corners = graph.allNodes()
            .filter { node -> graph.outgoingNodes(node).size == 2 }
            .toList()
        val cornerDistances: Map<Int, Map<Int, Long>> = corners.associateWith { graph.dijkstra(it, end = null).steps }
        require(corners.size == 4) { "Expected four corners, found ${corners.size}" }

        //We pick any corner as the origin
        val origin = corners.first()
        //We keep a of distances from the origin
        val originDistances: Map<Int, Long> = cornerDistances[origin]!!
        //The opposite corner is the one the furthest away
        val opposite = corners.maxBy { originDistances.getValue(it) }

        //the size of the square
        val span = (originDistances.getValue(opposite) / 2).toInt()
        val (yCorner, xCorner) = corners.filter { it != origin && it != opposite }

        //We can build position for all corners
        val cornerPositions = mapOf(
            origin to Position(0, 0),
            opposite to Position(span, span),
            xCorner to Position(0, span),
            yCorner to Position(span, 0)
        )

        val positions = mutableMapOf<Int, Position>()
        for (x in 0..span) {
            for (y in 0..span) {
                val current = Position(x, y)
                //Manhattan distances by cornerId
                val manhattanDistances: Map<Int, Long> =
                    cornerPositions.mapValues { (_, corner) -> current.distance(corner).toLong() }
                val node = graph.allNodes()
                    .find { node ->
                        //we find the node where computed distance = Manhattan distance
                        corners.all { corner ->
                            //Computed distance from corner to node
                            val computedDistance = cornerDistances.getValue(corner).getValue(node)
                            //Manhattan distance from node to corner
                            val manhattanDistance = manhattanDistances.getValue(corner)
                            computedDistance == manhattanDistance
                        }
                    } ?: error("Could not find node for $current")
                check(positions.put(node, current) == null) { "Node $node matched multiple positions" }
            }
        }
        check(positions.size == graph.allNodes().count()) { "Expected a position for every node" }
        return positions
    }

    fun rotateAndFind(positions: Map<Int, Position>, target: Int): Position? {
        val anchors = mapOf(1 to Position(47, 30), 2 to Position(29, 59), 3 to Position(56, 35))
        val rotations: List<(Position) -> Position> = listOf(
            { it },
            Position::rotate90,
            Position::rotate180,
            Position::rotate270,
        )
        for (rotate in rotations) {
            println("trying to rotate ${rotate(Position(1, 2))}")
            val offset = anchors.getValue(1) - rotate(positions.getValue(1))
            if (anchors.all { (id, target) -> rotate(positions.getValue(id)) + offset == target }) {
                return rotate(positions.getValue(target)) + offset
            }
        }
        return null
    }

    fun buildGraph(input: Sequence<String>): Graph<Int> {
        val graph = Graph<Int>()
        input.forEach { line ->
            val (source, destinations) = line.split("-", limit = 2)
            val sourceNode = source.trim().toInt()
            destinations.split(',').forEach { destination ->
                val destinationNode = destination.trim().toInt()
                graph.addEdge(sourceNode, destinationNode)
            }
        }
        return graph
    }
}
