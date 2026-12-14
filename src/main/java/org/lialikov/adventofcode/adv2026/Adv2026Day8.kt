package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil

class Adv2026Day8 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // dceacbed
            println(part1("2026/2026-12-08-sample1-1.txt"))
            // kpthpshfkpscgfkp
            println(part1("2026/2026-12-08.txt"))

            // edebcaac
            println(part2("2026/2026-12-08-sample1-1.txt"))
            // cgfkspthcgffhscg
            println(part2("2026/2026-12-08.txt"))
        }

        fun part1(inputFile: String) : String {
            val input = read(inputFile)
            var i = 0
            var pass = input.seed
            while (pass.length < (input.start + input.length)) {
                val substr = pass.substring(i, i + i + 1)
                pass += substr.reversed()
                i++
            }
            return pass.substring(input.start - 1, input.start - 1 + input.length)
        }

        fun part2(inputFile: String) : String {
            val input = read(inputFile)
            val start = 100000000000000L + input.start
            var i = 0
            var pass = input.seed
            var length: Long = pass.length.toLong()
            while (length < (start + input.length)) {
                i++
                length += i
            }

            val iMax = i
            val iPrev = iMax - 1
            val lengthPrev = length - iMax
            println("i: $i, length: $length, iPrev: $iPrev, lengthPrev: $lengthPrev")
            i = 0
            while (pass.length < iMax * 2) {
                val substr = pass.substring(i, i + i + 1)
                pass += substr.reversed()
                i++
            }
            val substr = pass.substring(iPrev, iPrev + iPrev + 1).reversed()
            val startI = start - lengthPrev - 1
            val startIInt = startI.toInt()
            return substr.substring(startIInt, startIInt + input.length)
        }

        fun read(inputFile: String) : Input {
            val lines = FileUtil.readLines(inputFile)
            return Input(
                lines[0].substring("Seed: ".length),
                lines[1].substring("Password start: ".length).toInt(),
                lines[2].substring("Password length: ".length).toInt()
            )
        }

        data class Input(
            val seed: String,
            val start: Int,
            val length: Int
        )
    }
}