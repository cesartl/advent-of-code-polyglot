package com.ctl.aoc.kotlin.y2026

object Day11 {

    sealed class Condition {
        abstract val n: Long

        data class Gt(override val n: Long) : Condition()
        data class Lt(override val n: Long) : Condition()
    }

    private fun Condition.check(x: Long): Boolean = when (this) {
        is Condition.Gt -> x > n
        is Condition.Lt -> x < n
    }

    sealed class Instruction {
        abstract val n: Long
        abstract val condition: Condition?

        data class Plus(override val n: Long, override val condition: Condition?) : Instruction()
        data class Minus(override val n: Long, override val condition: Condition?) : Instruction()
    }

    fun Instruction.update(acc: Long): Long {
        return if (!(condition?.check(acc) ?: true)) {
            acc
        } else {
            when (this) {
                is Instruction.Plus -> acc + n
                is Instruction.Minus -> n - acc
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

    fun solve1(input: Sequence<String>): Long {
        return input.map { parseInstruction(it) }
            .fold(2026L) { acc, instruction -> instruction.update(acc) }
    }

    fun solve2(input: Sequence<String>): Int {
        val instructions = input.map { parseInstruction(it) }.toList()
        val f: (Long) -> Long = { instructions.fold(it) { acc, instruction -> instruction.update(acc) } }

        TODO()
    }
}