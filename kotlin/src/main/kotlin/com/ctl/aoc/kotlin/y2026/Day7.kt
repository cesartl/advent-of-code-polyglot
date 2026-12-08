package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.BuildOrder
import com.ctl.aoc.kotlin.utils.Graph
import com.ctl.aoc.kotlin.utils.Position
import com.ctl.aoc.kotlin.utils.buildOrder
import kotlin.collections.getValue
import kotlin.math.abs

object Day7 {
    sealed class Location {
        abstract val source: String

        data class Exact(override val source: String, val position: Position) : Location()
        data class Relative(override val source: String, val relativeTo: String, val offset: Position) : Location()
        data class Between(override val source: String, val target1: String, val target2: String) : Location()
    }

    data class Equation(
        val coefficients: Map<String, Long>,
        val rhsX: Long,
        val rhsY: Long,
    )

    private fun Location.toEquation(): Equation = when (this) {
        is Location.Exact -> Equation(
            coefficients = mapOf(this.source to 1L),
            rhsX = this.position.x.toLong(),
            rhsY = this.position.y.toLong()
        )

        is Location.Relative -> Equation(
            coefficients = mapOf(this.source to 1L, this.relativeTo to -1L),
            rhsX = this.offset.x.toLong(),
            rhsY = this.offset.y.toLong()
        )

        is Location.Between -> Equation(
            coefficients = mapOf(this.source to 2L, this.target1 to -1L, this.target2 to -1L),
            rhsX = 0L,
            rhsY = 0L
        )
    }

    fun solve1(input: Sequence<String>): Position {
        val locations = parse(input)
        return solve(locations, "SHOVEL")
    }

    fun solve2(input: Sequence<String>): Position {
        val locations = parse(input)
        return solve(locations, "X")
    }

    private fun solve(locations: List<Location>, variable: String): Position {
        val equations = locations.map { it.toEquation() }.toMutableList()
        while (true) {
            val solved = equations.firstOrNull {
                it.coefficients.keys == setOf(variable)
            }
            if (solved != null) {
                val coefficient = solved.coefficients.getValue(variable)
                check(solved.rhsX % coefficient == 0L && solved.rhsY % coefficient == 0L)
                return Position(
                    Math.toIntExact(solved.rhsX / coefficient),
                    Math.toIntExact(solved.rhsY / coefficient),
                )
            }

            val pivotIdx = equations.indices
                .filter { i ->
                    equations[i].coefficients.any { (name, coeff) ->
                        name != variable && (coeff == 1L || coeff == -1L)
                    }
                }
                .minByOrNull { i -> equations[i].coefficients.size }

            val selectedPivotIdx = pivotIdx ?: equations.indices
                .filter { i -> equations[i].coefficients.keys.any { it != variable } }
                .minByOrNull { i -> equations[i].coefficients.size }
            ?: error("Could not determine $variable")

            val pivot = equations.removeAt(selectedPivotIdx)

            val pivotVariable = pivot.coefficients.entries.first { (name, coeff) ->
                name != variable && (pivotIdx == null || coeff == 1L || coeff == -1L)
            }.key
            equations.indices.forEach { i ->
                val equation = equations[i]
                val rowCoeff = equation.coefficients[pivotVariable] ?: return@forEach
                val pivotCoeff = pivot.coefficients.getValue(pivotVariable)
                val rowMultiplier = pivotCoeff
                val pivotMultiplier = rowCoeff

                val coefficients = (equation.coefficients.keys + pivot.coefficients.keys)
                    .associateWith { name ->
                        val rowTerm = equation.coefficients[name] ?: 0L
                        val pivotTerm = pivot.coefficients[name] ?: 0L
                        rowMultiplier * rowTerm - pivotMultiplier * pivotTerm
                    }
                    .filterValues { it != 0L }

                val rhsX = rowMultiplier * equation.rhsX - pivotMultiplier * pivot.rhsX
                val rhsY = rowMultiplier * equation.rhsY - pivotMultiplier * pivot.rhsY
                val divisor = coefficients.values.fold(gcd(rhsX, rhsY), ::gcd)
                equations[i] = if (divisor > 1L) {
                    Equation(
                        coefficients = coefficients.mapValues { (_, coefficient) -> coefficient / divisor },
                        rhsX = rhsX / divisor,
                        rhsY = rhsY / divisor,
                    )
                } else {
                    Equation(coefficients, rhsX, rhsY)
                }
            }
        }
    }

    private tailrec fun gcd(a: Long, b: Long): Long =
        if (b == 0L) abs(a) else gcd(b, a % b)

    private fun parse(input: Sequence<String>): List<Location> = input.map { line ->
        val (name, description) = line.split(" is ", limit = 2)
        when {
            description.startsWith("at ") -> {
                Location.Exact(name, parsePosition(description.removePrefix("at ")))
            }

            description.startsWith("between ") -> {
                val (first, second) = description.removePrefix("between ").split(" and ", limit = 2)
                Location.Between(name, first, second)
            }

            else -> {
                val (offset, relativeTo) = description.split(" from ", limit = 2)
                val p = parsePosition(offset)
                Location.Relative(name, relativeTo, p)
            }

        }
    }.toList()

    private fun parsePosition(coordinates: String): Position {
        val (x, y) = coordinates.split(',')
        return Position(x.toInt(), y.toInt())
    }
}
