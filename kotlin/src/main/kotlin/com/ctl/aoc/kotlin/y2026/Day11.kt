package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.includes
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

    fun solve2(input: Sequence<String>): Long {
        val instructions = input.map { parseInstruction(it) }.toList()

        val result = instructions.reversed().fold(listOf(2026L..2026L)) { acc, instruction ->
            combine(
                acc.asSequence()
                    .flatMap { instruction.reverseLookup(it) }
                    .toList())
        }
        println(result.size)
        return result.sumOf { it.last - it.first + 1 }
    }

    private fun Instruction.reverse(i: LongRange): LongRange = when (this) {
        is Instruction.Plus -> (i.first - a)..(i.last - a)
        is Instruction.Minus -> (a - i.last)..(a - i.first)
    }

    private fun Instruction.reverseLookup(i: LongRange): List<LongRange> {
        val instruction = this
        val ranges = mutableListOf<LongRange>()
        when (val condition = instruction.condition) {
            null -> {
                ranges.add(instruction.reverse(i))
            }

            is Condition.Gt -> {
                val b = condition.b
                val a = instruction.a
                if (b in i) {
                    ranges.add(i.first..b)
                } else if (i.last <= b) {
                    ranges.add(i)
                }
                when (instruction) {
                    is Instruction.Plus -> {
                        if ((a + b) in i) {
                            ranges.add(instruction.reverse((a + b + 1)..i.last))
                        } else if (i.first > a + b) {
                            ranges.add(instruction.reverse(i))
                        }
                    }

                    is Instruction.Minus -> {
                        if ((a - b) in i) {
                            ranges.add(instruction.reverse(i.first until (a - b)))
                        } else if (i.last < (a - b)) {
                            ranges.add(instruction.reverse(i))
                        }
                    }
                }
            }

            is Condition.Lt -> {
                val b = condition.b
                val a = instruction.a

                if (b in i) {
                    ranges.add(b..i.last)
                } else if (i.first >= b) {
                    ranges.add(i)
                }

                when (instruction) {
                    is Instruction.Plus -> {
                        if ((a + b) in i) {
                            ranges.add(instruction.reverse(i.first until a + b))
                        } else if (i.last < a + b) {
                            ranges.add(instruction.reverse(i))
                        }
                    }

                    is Instruction.Minus -> {
                        if ((a - b) in i) {
                            ranges.add(instruction.reverse((a - b + 1)..i.last))
                        } else if (i.first > a - b) {
                            ranges.add(instruction.reverse(i))
                        }
                    }
                }
            }
        }
        return ranges.filterNot { it.isEmpty() }
    }

    private fun combine(ranges: List<LongRange>): List<LongRange> = buildList {
        var current: LongRange? = null
        ranges.asSequence().sortedBy { it.first }.forEach { range ->
            if (current == null) {
                current = range
            } else {
                if(current.last + 1 == range.first){
                    current = current.first .. range.last
                }else if(!current.includes(range)){
                    add(current)
                    current = range
                }
            }
        }
        current?.let { add(it) }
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
