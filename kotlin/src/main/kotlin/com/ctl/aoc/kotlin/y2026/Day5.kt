package com.ctl.aoc.kotlin.y2026

import com.ctl.aoc.kotlin.utils.Dijkstra
import com.ctl.aoc.kotlin.utils.StepConstraintInt

object Day5 {

    fun solve1(input: String): Int {
        return parseButtons(input).reachableDisplayValues(3).sum()
    }

    fun solve2(input: String): Int {
        val buttons = parseButtons(input)
        val result = Dijkstra.traverseInt(
            start = 0,
            end = null,
            nodeGenerator = { display ->
                sequence {
                    for (button in buttons) {
                        yield(button.updateFourDigitDisplay(display))
                    }
                }
            },
            distance = { _, _ -> 1 },
        )
        return result.steps.keys.sum()
    }

    sealed class Button {
        class Append(val k: Int) : Button()
        class Multiply(val k: Int) : Button()
        class Divide(val k: Int) : Button()
        class Replace(val a: Char, val b: Char) : Button()
        object Octal : Button()
        object Delete : Button()
    }

    fun Button.updateDisplay(display: Int): Int = when (this) {
        is Button.Append -> (display.toString() + k.toString()).toInt()
        is Button.Multiply -> display * k
        is Button.Divide -> display / k
        is Button.Replace -> display.toString().replace(a, b).toInt()
        Button.Octal -> display.toString(8).toInt()
        Button.Delete -> display / 10
    }

    fun Button.updateFourDigitDisplay(display: Int): Int {
        val updated = updateDisplay(display)
        return if (updated > 9999) display else updated
    }

    private fun List<Button>.reachableDisplayValues(n: Int): Set<Int> {
        if (n == 0) return setOf(0)

        val buttons = this
        val result = Dijkstra.traverseInt(
            start = 0,
            end = null,
            nodeGenerator = { display ->
                sequence {
                    for (button in buttons) {
                        yield(button.updateDisplay(display))
                    }
                }
            },
            distance = { _, _ -> 1 },
            constraints = listOf(StepConstraintInt(n)),
        )
        // The traversal checks its step limit after expanding the current node.
        return result.steps.filterValues { it <= n }.keys
    }

    private val buttonToken = Regex("\\[([^\\]]+)]")

    private fun parseButton(token: String): Button = when {
        token == "oct" -> Button.Octal
        token == "bksp" -> Button.Delete
        token.startsWith('*') -> Button.Multiply(token.drop(1).toInt())
        token.startsWith('/') -> Button.Divide(token.drop(1).toInt())
        "->" in token -> Button.Replace(token.substringBefore("->").single(), token.substringAfter("->").single())
        else -> Button.Append(token.toInt())
    }

    private fun parseButtons(input: String): List<Button> =
        buttonToken.findAll(input)
            .map { parseButton(it.groupValues[1]) }
            .toList()

}
