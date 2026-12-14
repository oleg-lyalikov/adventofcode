package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil

class Adv2026Day5 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 4268
            println(part1("2026/2026-12-05-sample1-1.txt"))
            // 21813
            println(part1("2026/2026-12-05.txt"))

            // 35332647
            println(part2("2026/2026-12-05-sample1-1.txt"))
            // 41811222
            println(part2("2026/2026-12-05.txt"))
        }

        fun part1(inputFile: String) : Int {
            val buttons = parse(inputFile)
            val rounds = 3
            val numbers = HashSet<Int>()
            numbers.add(0)
            for (_ in 0 until rounds) {
                val nextNumbers = HashSet<Int>()
                for (number in numbers) {
                    for (button in buttons) {
                        nextNumbers.add(button.press(number))
                    }
                }
                numbers.addAll(nextNumbers)
            }
            return numbers.sum()
        }

        fun parse(inputFile: String): List<Button> {
            val lines = FileUtil.readLines(inputFile).map { it.toCharArray() }
            if (lines.size != 1) {
                throw IllegalStateException("There must be exactly one line in input")
            }
            val parts = String(lines[0]).split(" ")
            val res = ArrayList<Button>()
            for (part in parts) {
                if (part[0] != '[' || part[part.length - 1] != ']') {
                    throw IllegalStateException("Wrong part $part")
                }
                val substr = part.substring(1, part.length - 1)
                if (substr == "bksp") {
                    res.add(Button(Op.BKSP, null, null))
                } else if (substr == "oct") {
                    res.add(Button(Op.OCT, null, null))
                } else if (substr.startsWith("*")) {
                    res.add(Button(Op.MULT, Integer.parseInt(substr.substring(1)), null))
                } else if (substr.startsWith("/")) {
                    res.add(Button(Op.DIV, Integer.parseInt(substr.substring(1)), null))
                } else if (substr.contains("->")) {
                    val numbers = substr.split("->")
                    if (numbers.size != 2) {
                        throw IllegalStateException("Wrong number $substr")
                    }
                    res.add(Button(Op.REPLACE, Integer.parseInt(numbers[0]), Integer.parseInt(numbers[1])))
                } else {
                    res.add(Button(Op.NO, Integer.parseInt(substr), null))
                }
            }
            return res
        }

        fun part2(inputFile: String) : Int {
            val buttons = parse(inputFile)
            val numbers = HashSet<Int>()
            numbers.add(0)
            while (true) {
                val nextNumbers = HashSet<Int>()
                for (number in numbers) {
                    for (button in buttons) {
                        val nextNumber = button.press(number)
                        if (nextNumber / 10000 > 0) {
                            continue
                        }
                        nextNumbers.add(nextNumber)
                    }
                }
                if (numbers.containsAll(nextNumbers)) {
                    break
                }
                numbers.addAll(nextNumbers)
            }
            return numbers.sum()
        }

        data class Button (
            val op: Op,
            val value1: Int?,
            val value2: Int?
        ) {
            fun press(value: Int): Int {
                return when (op) {
                    Op.BKSP -> value / 10
                    Op.NO -> value * 10 + value1!!
                    Op.MULT -> value * value1!!
                    Op.DIV -> value / value1!!
                    Op.REPLACE -> value.toString().replace(value1!!.toString(), value2!!.toString()).toInt()
                    Op.OCT -> value.toString(8).toInt()
                }
            }
        }

        enum class Op {
            NO,
            MULT,
            DIV,
            REPLACE,
            OCT,
            BKSP
        }
    }
}