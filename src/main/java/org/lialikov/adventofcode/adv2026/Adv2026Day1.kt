package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.util.FileUtil
import java.util.Comparator

class Adv2026Day1 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 186276
            println(part1("2026/2026-12-01-sample.txt"))
            // 147517440
            println(part1("2026/2026-12-01.txt"))

            // 193050
            println(part2("2026/2026-12-01-sample.txt"))
            // 333520242
            println(part2("2026/2026-12-01.txt"))
        }

        fun part1(inputFile: String) : Int {
            return solve(inputFile, true)
        }

        fun solve(inputFile: String, mostCommon: Boolean) : Int {
            val ints = FileUtil.readLines(inputFile).map { Integer.parseInt(it.trim()) }
            val counts = HashMap<Int, Int>()
            ints.forEach {
                counts[it] = counts.computeIfAbsent(it) { 0 } + 1
            }
            val entries = ArrayList(counts.entries)
            entries.sortWith(Comparator { e1, e2 ->
                e1.value.compareTo(e2.value)
            })
            return if (mostCommon) {
                entries[entries.size - 1].key * entries[entries.size - 2].key * entries[entries.size - 3].key
            } else {
                entries[0].key * entries[1].key * entries[2].key
            }
        }

        fun part2(inputFile: String) : Int {
            return solve(inputFile, false)
        }
    }
}