package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil

class Adv2026Day3 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 2
            println(part1("2026/2026-12-03-sample1-1.txt"))
            // 30
            println(part1("2026/2026-12-03-sample1-2.txt"))
            // 402
            println(part1("2026/2026-12-03.txt"))

            // 1
            println(part2("2026/2026-12-03-sample2-1.txt"))
            // 196
            println(part2("2026/2026-12-03-sample2-2.txt"))
            // 1929
            println(part2("2026/2026-12-03.txt"))
        }

        fun part1(inputFile: String) : Int {
            val lines = FileUtil.readLines(inputFile).map { it.toCharArray() }
            var res = 0
            for (i in lines.indices) {
                for (j in lines[i].indices) {
                    if (lines[i][j] == '#') {
                        for (jj in j + 1 until lines[i].size) {
                            if (lines[i][jj] == '#') {
                                val size = jj - j
                                if (i + size < lines.size && lines[i + size][j] == '#' && lines[i + size][j + size] == '#') {
                                    res++
                                }
                            }
                        }
                    }
                }
            }
            return res
        }

        fun part2(inputFile: String) : Int {
            val lines = FileUtil.readLines(inputFile).map { it.toCharArray() }
            var res = 0
            for (i in lines.indices) {
                for (j in lines[i].indices) {
                    if (lines[i][j] == '#') {
                        for (jj in j + 1 until lines[i].size) {
                            for (ii in i until lines.size) {
                                if (lines[ii][jj] == '#') {
                                    val jSize = jj - j
                                    val iSize = ii - i
                                    val p1i = i + jSize
                                    val p1j = j - iSize
                                    val p2i = p1i + iSize
                                    val p2j = p1j + jSize
                                    if (p1i < lines.size && p1j >= 0 && lines[p1i][p1j] == '#' &&
                                        p2i < lines.size && p2j < lines[i].size && lines[p2i][p2j] == '#') {
                                        res++
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return res
        }
    }
}