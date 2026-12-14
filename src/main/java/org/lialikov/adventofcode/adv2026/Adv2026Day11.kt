package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil
import java.util.*
import java.util.Comparator
import java.util.regex.Matcher
import java.util.regex.Pattern

class Adv2026Day11 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 3545
            println(part1("2026/2026-12-11-sample1-1.txt"))
            // 15206733
            println(part1("2026/2026-12-11.txt"))

            // 40
            println(part2("2026/2026-12-11-sample1-1.txt"))
            // 134650287810228
            println(part2("2026/2026-12-11.txt"))
        }

        fun part1(inputFile: String): Long {
            val input = readInput(inputFile)
            var res = 2026L
            for ((val plus, val num, val condition) in input.expr) {
                if (condition != null) {
                    if ((condition.greater && res <= condition.num) ||
                        (!condition.greater && res >= condition.num)) {
                        continue
                    }
                }
                res = if (plus) {
                    res + num
                } else {
                    num - res
                }
            }
            return res
        }

        fun part2Calc(plus: Boolean, target: Long, num: Long): Long {
            val res = if (plus) {
                target - num
            } else {
                num - target
            }
            return res
        }

        fun part2(inputFile: String): Long {
            val input = readInput(inputFile)
            val target = 2026L
            var i = 1
            var ranges = ArrayList<Range>()
            ranges.add(Range(target, target))
            for ((val plus, val num, val condition) in input.expr.reversed()) {
                println("Processing ${i++} expr")
                var nextRanges = ArrayList<Range>()
                for ((val min, val max) in ranges) {
                    var minV = part2Calc(plus, min, num)
                    var maxV = part2Calc(plus, max, num)
                    if (maxV < minV) {
                        val temp = minV
                        minV = maxV
                        maxV = temp
                    }
                    var fail = false
                    if (condition != null) {
                        var min2: Long? = null
                        var max2: Long? = null
                        if (condition.greater) {
                            minV = minV.coerceAtLeast(condition.num + 1)
                            if (minV > maxV) {
                                fail = true
                            }
                            if (min <= condition.num) {
                                min2 = min
                                max2 = max.coerceAtMost(condition.num)
                            }
                        } else {
                            maxV = maxV.coerceAtMost(condition.num - 1)
                            if (maxV < minV) {
                                fail = true
                            }
                            if (max >= condition.num) {
                                max2 = max
                                min2 = min.coerceAtLeast(condition.num)
                            }
                        }
                        if (min2 != null && max2 != null) {
                            nextRanges.add(Range(min2, max2))
                        }
                    }
                    if (!fail) {
                        nextRanges.add(Range(minV, maxV))
                    }
                    nextRanges = collapseRanges(nextRanges)
                }
                ranges = nextRanges
            }
            return ranges.map { (val min, val max) -> max - min + 1 }.reduce(Long::plus)
        }

        private fun collapseRanges(nextRanges: ArrayList<Range>): ArrayList<Range> {
            if (nextRanges.size == 1) {
                return nextRanges
            }
            nextRanges.sortWith(Comparator { range, range2 -> range.min.compareTo(range2.min) })
            var res = nextRanges
            var changed = true
            while (changed) {
                var firstI: Int? = null
                var secondI: Int? = null
                for (i in res.indices) {
                    (val min, val max) = res[i]
                    if (i == res.size - 1) {
                        break
                    }
                    val j = i + 1
                    (val min1 = min, val max1 = max) = res[j]
                    if ((min1 - 1 in min..max) ||
                        (min - 1 in min1..max1)) {
                        firstI = i
                        secondI = j
                        break
                    }
                }
                if (firstI != null && secondI != null) {
                    changed = true
                    val newRes = ArrayList<Range>()
                    for (i in res.indices) {
                        if (i != firstI && i != secondI) {
                            newRes.add(res[i])
                        }
                    }
                    newRes.add(Range(
                        res[firstI].min.coerceAtMost(res[secondI].min),
                        res[firstI].max.coerceAtLeast(res[secondI].max)
                    ))
                    res = newRes
                } else {
                    changed = false
                }
            }
            return res
        }

        fun readInput(inputFile: String): Input {
            val lines = FileUtil.readLines(inputFile)
            val plusPattern = Pattern.compile("acc = acc \\+ (-?\\d+)( if acc ([<>]) (-?\\d+))?")
            val minusPattern = Pattern.compile("acc = (-?\\d+) - acc( if acc ([<>]) (-?\\d+))?")
            val expr = ArrayList<Expression>()
            for (line in lines) {
                val plusMatcher = plusPattern.matcher(line)
                val minusMatcher = minusPattern.matcher(line)
                var matcher: Matcher
                var plus = true
                if (plusMatcher.matches()) {
                    matcher = plusMatcher
                } else if (minusMatcher.matches()) {
                    matcher = minusMatcher
                    plus = false
                } else {
                    throw IllegalStateException("$line does not match")
                }
                val num = matcher.group(1).toLong()
                var condition: Condition? = null
                val greaterLess = matcher.group(3)
                if (greaterLess != null) {
                    var greater = true
                    if (greaterLess == "<") {
                        greater = false
                    } else if (greaterLess != ">") {
                        throw IllegalStateException("$line does not match")
                    }
                    condition = Condition(greater, matcher.group(4).toLong())
                }

                expr.add(Expression(plus, num, condition))
            }
            return Input(expr)
        }

        data class Range(
            val min: Long,
            val max: Long
        )
        data class Input(
            val expr: List<Expression>
        )
        data class Expression(
            val plus: Boolean,
            val num: Long,
            val condition: Condition?
        )
        data class Condition(
            val greater: Boolean,
            val num: Long
        )
    }
}