package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.frequency

object Day2 {

    private val waypoints: Map<Char, Int> = "roygbv".asSequence().withIndex().associate { it.value to it.index }

    private val n = waypoints.size

    data class State(val currentPosition: Char, val distanceTravelled: Int)

    fun solve1(program: String): Int {
        val start = State('r', 0)
        val final = program.trim().fold(start) { state, waypoint ->
            val (currentPosition, distanceTravelled) = state
            val d = distance(currentPosition, waypoint)
            State(waypoint, distanceTravelled + d)
        }
        return final.distanceTravelled
    }

    fun solve2(program: String): Int {
        val programFreq: MutableMap<Char, Int> = program.trim().asSequence().frequency().toMutableMap()
        var currentPosition = 'r'
        var distanceTravelled = 0
        while (programFreq.isNotEmpty()) {
            val (next, d) = programFreq
                .asSequence()
                .map { (wayPoint, _) -> wayPoint to distance(currentPosition, wayPoint) }
                .maxBy { it.second }

            programFreq.compute(next) { _, freq ->
                when (freq) {
                    null -> {
                        null
                    }

                    1 -> {
                        null
                    }

                    else -> {
                        freq - 1
                    }
                }
            }

            currentPosition = next
            distanceTravelled += d
        }
        return distanceTravelled
    }

    private fun distance(currentPosition: Char, waypoint: Char): Int {
        val startIdx = waypoints[currentPosition] ?: error("unknown waypoint $currentPosition")
        val endIdx = waypoints[waypoint] ?: error("unknown waypoint $waypoint")
        val d = if (waypoint != currentPosition) {
            ((endIdx + n) - startIdx) % n
        } else {
            n
        }
        return d
    }
}