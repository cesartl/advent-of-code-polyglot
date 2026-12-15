package com.ctl.aoc.kotlin.y2026

import kotlin.math.PI

object Day11 {

    sealed class Condition {
        abstract val b: Long

        data class Gt(override val b: Long) : Condition()
        data class Lt(override val b: Long) : Condition()
    }

    private fun Condition.check(x: Long): Boolean = when (this) {
        is Condition.Gt -> x > b
        is Condition.Lt -> x < b
    }

    sealed class Instruction {
        abstract val a: Long
        abstract val condition: Condition?

        data class Plus(override val a: Long, override val condition: Condition?) : Instruction()
        data class Minus(override val a: Long, override val condition: Condition?) : Instruction()
    }

    fun solve1(input: Sequence<String>): Long {
        return input.map { parseInstruction(it) }
            .fold(2026L) { acc, instruction -> instruction.update(acc) }
    }

    private fun Instruction.update(acc: Long): Long {
        return if (!(condition?.check(acc) ?: true)) {
            acc
        } else {
            when (this) {
                is Instruction.Plus -> acc + a
                is Instruction.Minus -> a - acc
            }
        }
    }

    fun solve2(input: Sequence<String>): Int {
        val instructions = input.map { parseInstruction(it) }.toList()

        val result = instructions.reversed().fold(setOf(2026L)) { acc, instruction ->
            val s = acc.asSequence()
                .flatMap { instruction.reverseLookup(it) }
                .toSet()
            println(s)
            s
        }
        println(result)
        TODO()
    }

    private fun Instruction.reverseLookup(y: Long): Sequence<Long> {
        val instruction = this
        return sequence {
            when (val condition = instruction.condition) {
                null -> when (instruction) {
                    is Instruction.Plus -> yield(y - instruction.a)
                    is Instruction.Minus -> yield(instruction.a - y)
                }


                is Condition.Gt -> {
                    val b = condition.b
                    val a = instruction.a
                    when (instruction) {
                        is Instruction.Plus -> {
                            if (y <= b) {
                                check(instruction.update(y) == y)
                                yield(y)
                            }
                            if (y > a + b) {
                                check(instruction.update(y - a) == y)
                                yield(y - a)
                            }
                        }

                        is Instruction.Minus -> {
                            if (y <= b) {
                                check(instruction.update(y) == y)
                                yield(y)
                            }
                            if (y > a - b) {
                                check(instruction.update(a - y) == y)
                                yield(a - y)
                            }
                        }
                    }
                }

                is Condition.Lt -> {
                    val b = condition.b
                    val a = instruction.a
                    when (instruction) {
                        is Instruction.Plus -> {
                            if (y >= b) {
                                check(instruction.update(y) == y)
                                yield(y)
                            }
                            if (y < a + b) {
                                check(instruction.update(y - a) == y)
                                yield(y - a)
                            }
                        }

                        is Instruction.Minus -> {
                            if (y >= b) {
                                check(instruction.update(y) == y)
                                yield(y)
                            }
                            if (y > a - b) {
                                check(instruction.update(a - y) == y) {
                                    "${instruction.update(a - y)} vs $y"
                                }
                                yield(a - y)
                            }
                        }
                    }
                }
            }
        }
    }

    private val plusRegex = """acc = acc [+] ([-\d]+)( if acc ([><]) ([-\d]+))?""".toRegex()
    private val minusRegex = """acc = ([-\d]+) [-] acc( if acc ([><]) ([-\d]+))?""".toRegex()

    private fun parseInstruction(instruction: String): Instruction {
        val plusMatch = plusRegex.matchEntire(instruction)
        val minusMatch = minusRegex.matchEntire(instruction)
        return if (plusMatch != null) {
            val condition = plusMatch.groups[3]?.let { operator ->
                when (operator.value) {
                    ">" -> Condition.Gt(plusMatch.groups[4]!!.value.toLong())
                    "<" -> Condition.Lt(plusMatch.groups[4]!!.value.toLong())
                    else -> error(operator.value)
                }
            }
            Instruction.Plus(plusMatch.groups[1]!!.value.toLong(), condition)
        } else if (minusMatch != null) {
            val condition = minusMatch.groups[3]?.let { operator ->
                when (operator.value) {
                    ">" -> Condition.Gt(minusMatch.groups[4]!!.value.toLong())
                    "<" -> Condition.Lt(minusMatch.groups[4]!!.value.toLong())
                    else -> error(operator.value)
                }
            }
            Instruction.Minus(minusMatch.groups[1]!!.value.toLong(), condition)
        } else {
            error(instruction)
        }
    }
}
