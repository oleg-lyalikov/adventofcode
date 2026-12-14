package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil

class Adv2026Day2 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 16
            println(part1("2026/2026-12-02-sample1.txt"))
            // 11
            println(part1("2026/2026-12-02-sample2.txt"))
            // 30
            println(part1("2026/2026-12-02-sample3.txt"))
            // 35
            println(part1("2026/2026-12-02-sample4.txt"))
            // 3958
            println(part1("2026/2026-12-02.txt"))

            // 32
            println(part2("2026/2026-12-02-sample5.txt"))
            // 33
            println(part2("2026/2026-12-02-sample6.txt"))
            // 55
            println(part2("2026/2026-12-02-sample7.txt"))
            // 103
            println(part2("2026/2026-12-02-sample8.txt"))
            // 6511
            println(part2("2026/2026-12-02.txt"))
        }

        val dist = mapOf(
            'r' to mapOf(
                'r' to 6, 'o' to 1, 'y' to 2, 'g' to 3, 'b' to 4, 'v' to 5
            ),
            'o' to mapOf(
                'r' to 5, 'o' to 6, 'y' to 1, 'g' to 2, 'b' to 3, 'v' to 4
            ),
            'y' to mapOf(
                'r' to 4, 'o' to 5, 'y' to 6, 'g' to 1, 'b' to 2, 'v' to 3
            ),
            'g' to mapOf(
                'r' to 3, 'o' to 4, 'y' to 5, 'g' to 6, 'b' to 1, 'v' to 2
            ),
            'b' to mapOf(
                'r' to 2, 'o' to 3, 'y' to 4, 'g' to 5, 'b' to 6, 'v' to 1
            ),
            'v' to mapOf(
                'r' to 1, 'o' to 2, 'y' to 3, 'g' to 4, 'b' to 5, 'v' to 6
            )
        )

        fun part1(inputFile: String) : Int {
            val lines = FileUtil.readLines(inputFile)
            if (lines.size != 1) {
                throw IllegalStateException("1 line input file expected")
            }
            val input = lines[0]
            var prev = 'r'
            var res = 0
            for (i in input.indices) {
                val current = input[i]
                res += dist[prev]?.get(current)!!
                prev = current
            }
            return res
        }

        fun part2(inputFile: String) : Int {
            val waypoints = "roygbv"
            val length = waypoints.length

            val lines = FileUtil.readLines(inputFile)
            if (lines.size != 1) {
                throw IllegalStateException("1 line input file expected")
            }
            val input = lines[0]
            var prev = 'r'
            var res = 0
            val occurrences = mutableMapOf<Char, Int>()
            for (ch in waypoints) {
                occurrences[ch] = 0
            }
            for (ch in input) {
                occurrences[ch] = occurrences[ch]!! + 1
            }
            var exit = false
            while (!exit) {
                res += occurrences[prev]!! * length
                occurrences[prev] = 0
                exit = true
                for (i in (5 downTo 1)) {
                    var next = prev
                    for ((key, value) in dist[prev]!!) {
                        if (value == i && occurrences[key]!! > 0) {
                            next = key
                            break
                        }
                    }
                    if (next != prev) {
                        res += dist[prev]?.get(next)!!
                        occurrences[next] = occurrences[next]!! - 1
                        prev = next
                        exit = false
                        break
                    }
                }
            }
            return res
        }
    }
}