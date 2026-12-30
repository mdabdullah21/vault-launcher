package com.personal.vaultlauncher.utils

import kotlin.math.roundToLong

/**
 * Lightweight, safe arithmetic evaluator for Spotlight quick math (e.g., "25*4", "(120+80)/2").
 * Returns null if the input is not a valid arithmetic expression.
 */
object MathEvaluator {

    fun evaluateOrNull(raw: String): String? {
        val expr = raw.replace("\\s+".toRegex(), "")
        if (expr.isEmpty() || expr.none { it in "+-*/%" }) return null
        if (!expr.all { it.isDigit() || it in "+-*/%.()" }) return null

        return try {
            val parser = Parser(expr)
            val result = parser.parseExpression()
            if (parser.pos != expr.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                val rounded = result.roundToLong()
                if (kotlin.math.abs(result - rounded.toDouble()) < 1e-9) {
                    rounded.toString()
                } else {
                    String.format(java.util.Locale.US, "%.4f", result)
                        .trimEnd('0')
                        .trimEnd('.')
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    private class Parser(private val s: String) {
        var pos = 0

        fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        x /= d
                    }
                    '%' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= d
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseFactor() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseFactor() }
            if (pos < s.length && s[pos] == '(') {
                pos++
                val x = parseExpression()
                if (pos >= s.length || s[pos] != ')') throw IllegalArgumentException("Missing )")
                pos++
                return x
            }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            if (start == pos) throw IllegalArgumentException("Unexpected char")
            return s.substring(start, pos).toDouble()
        }
    }
}
