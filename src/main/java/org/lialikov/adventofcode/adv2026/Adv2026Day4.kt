package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil

class Adv2026Day4 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 16
            //println(part1("2026/2026-12-04-sample1-1.txt"))
            // 7947
            //println(part1("2026/2026-12-04.txt"))

            // 16
            println(part2("2026/2026-12-04-sample2-1.txt"))
            // 1759
            println(part2("2026/2026-12-04.txt"))
        }

        fun part1(inputFile: String) : Int {
            val lines = FileUtil.readLines(inputFile).map { it.toCharArray() }
            var res = 0
            for (line in lines) {
                res += solveLine(line)
            }
            return res
        }

        fun solveLine(line: CharArray): Int {
            var lineRes = line.size
            for (i in line.indices) {
                val instLength = i + 1
                val lineCopy = line.clone()
                var failed = false
                for (j in lineCopy.indices) {
                    val ch = lineCopy[j]
                    if (ch == '?') {
                        continue
                    }

                    var k = j - instLength
                    while (k >= 0) {
                        if (lineCopy[k] == '?') {
                            lineCopy[k] = ch
                        } else if (lineCopy[k] != ch) {
                            failed = true
                            break
                        }
                        k -= instLength
                    }
                    if (!failed) {
                        k = j + instLength
                        while (k < lineCopy.size) {
                            if (lineCopy[k] == '?') {
                                lineCopy[k] = ch
                            } else if (lineCopy[k] != ch) {
                                failed = true
                                break
                            }
                            k += instLength
                        }
                    }
                }
                if (!failed) {
                    lineRes = instLength
                    break
                }
            }
            return lineRes
        }

        fun part2(inputFile: String) : Int {
            val lines = FileUtil.readLines(inputFile).map { it.toCharArray() }
            return solveLine(lines.joinToString(separator = "") { it.concatToString() }.toCharArray())
        }
    }
}