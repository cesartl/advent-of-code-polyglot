package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.BuildOrder
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.pairs

object Day7 {
    sealed class Location {
        data class Exact(val position: Position) : Location()
        data class Relative(val relativeTo: String, val offset: Position) : Location()
        data class Between(val target1: String, val target2: String) : Location()
    }

    fun parse(input: Sequence<String>): Map<String, Location> = input.associate { line ->
        val (name, description) = line.split(" is ", limit = 2)
        val location = when {
            description.startsWith("at ") -> {
                Location.Exact(parsePosition(description.removePrefix("at ")))
            }

            description.startsWith("between ") -> {
                val (first, second) = description.removePrefix("between ").split(" and ", limit = 2)
                Location.Between(first, second)
            }

            else -> {
                val (offset, relativeTo) = description.split(" from ", limit = 2)
                Location.Relative(relativeTo, parsePosition(offset))
            }
        }
        name to location
    }

    private fun parsePosition(coordinates: String): Position {
        val (x, y) = coordinates.split(',')
        return Position(x.toInt(), y.toInt())
    }

    fun resolutionOrder(locations: Map<String, Location>): List<String> {
        val dependencies = locations.flatMap { (name, location) ->
            location.dependencies().filter { it in locations }.map { it to name }
        }
        return BuildOrder.buildOrder(locations.keys, dependencies)
    }

    private fun Location.dependencies(): List<String> = when (this) {
        is Location.Exact -> emptyList()
        is Location.Relative -> listOf(relativeTo)
        is Location.Between -> listOf(target1, target2)
    }

    fun resolveAll(locations: Map<String, Location>): Map<String, Position> {
        val resolved = mutableMapOf<String, Position>()
        for (name in resolutionOrder(locations)) {
            val position = locations.getValue(name).resolve(resolved) ?: continue
            resolved[name] = position
        }
        return resolved
    }

    private fun Location.resolve(resolved: Map<String, Position>): Position? {
        if (dependencies().any { it !in resolved }) return null

        return when (this) {
            is Location.Exact -> position
            is Location.Relative -> resolved.getValue(relativeTo) + offset
            is Location.Between -> {
                val first = resolved.getValue(target1)
                val second = resolved.getValue(target2)
                Position(
                    ((first.x.toLong() + second.x) / 2).toInt(),
                    ((first.y.toLong() + second.y) / 2).toInt()
                )
            }
        }
    }

    fun solve1(input: Sequence<String>): Position {
        val locations = parse(input)
        return resolveAll(locations).getValue("X")
    }

    fun solve2(input: Sequence<String>): Int {
        val resolvedMap: Map<String, Position> = resolveAll(parse(input))
        return 0
    }

}
