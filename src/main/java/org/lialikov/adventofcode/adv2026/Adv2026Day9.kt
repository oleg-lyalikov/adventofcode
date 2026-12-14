package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.model.Position
import org.lialikov.adventofcode.util.FileUtil
import java.util.*

class Adv2026Day9 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 290521
            //println(part1("2026/2026-12-09-sample1-1.txt"))
            // 50104
            //println(part1("2026/2026-12-09-sample1-2.txt"))
            // 1853455
            //println(part1("2026/2026-12-09-sample1-3.txt"))
            // 8019015902
            //println(part1("2026/2026-12-09.txt"))

            // 662985
            //println(part2("2026/2026-12-09-sample1-1.txt"))
            // 2663193
            //println(part2("2026/2026-12-09-sample1-3.txt"))
            // 8743563871 That's not the right answer; your answer is too high.
            // 8736912679
            println(part2("2026/2026-12-09.txt"))
        }

        fun part1(inputFile: String): Long {
            val input = FileUtil.readLines(inputFile).map { it.toCharArray() }
            while (process(input)) {

            }
            return printTime(input)
        }

        fun printTime(input: List<CharArray>): Long {
            val ySize = input.size
            val xSize = input[0].size
            var res = 0L
            for (i in (0..<ySize)) {
                for (j in (0..<xSize)) {
                    if (input[i][j] == '#' || input[i][j] == '.') {
                        continue
                    }
                    val base = when (input[i][j]) {
                        '|' -> 2
                        '-' -> 3
                        'F' -> 5
                        '7' -> 7
                        'L' -> 11
                        'J' -> 13
                        else -> throw IllegalStateException()
                    }
                    res += (1 + i + (j * 1000)) * base
                }
            }
            println("Print time: $res")
            return res
        }

        fun process(input: List<CharArray>): Boolean {
            val ySize = input.size
            val xSize = input[0].size
            var changed = false
            for (i in (0..<ySize)) {
                for (j in (0..<xSize)) {
                    if (input[i][j] == '.') {
                        val possibleShapes = possibleShapes(Position(j, i), input, emptyMap())
                        if (possibleShapes.size == 1) {
                            input[i][j] = possibleShapes.first()
                            changed = true
                        }
                    }
                }
            }
            return changed
        }

        fun print(input: List<CharArray>) {
            println("")
            println("!!! --------------------------------------------------------------------- !!!")
            println("")
            for (line in input) {
                println(line)
            }
        }

        fun part2(inputFile: String): Long {
            val input = FileUtil.readLines(inputFile).map { it.toCharArray() }
            while (process(input)) {

            }
            print(input)
            val inputData = Input(input, input.flatMap { it.toList() }.count { it != '#' })

            val allBlocks = findAllFreeBlocks(input).sortedBy { it.size }
            var unprocessed = ArrayList<Set<Position>>(allBlocks)
            var stuck = false
            val blocksMaps = mutableMapOf<Set<Position>, ArrayList<Map<Position, Char>>>()
            while (unprocessed.isNotEmpty()) {
                val nextUnprocessed = ArrayList<Set<Position>>()
                val currentUnprocessed = unprocessed.size
                for (block in unprocessed) {
                    val shapesPerPosition = mutableMapOf<Position, Int>()
                    for (p in block) {
                        shapesPerPosition[p] = possibleShapes(p, input, emptyMap()).size
                    }

                    val blockList = block.toList()
                        .sortedWith { p1, p2 ->
                            val c1 = p1.y.compareTo(p2.y)
                            if (c1 != 0) {
                                c1
                            } else {
                                p1.x.compareTo(p2.x)
                            }
                            //val c1 = shapesPerPosition[p1]!!.compareTo(shapesPerPosition[p2]!!)
                            //c1
                        }

                    val toVisit = LinkedList<Key>()
                    toVisit.add(Key(blockList, 0, mutableMapOf()))
                    val visited = mutableSetOf<Key>()
                    val validMaps = mutableListOf<Map<Position, Char>>()
                    while (toVisit.isNotEmpty()) {
                        val current = toVisit.remove()
                        visited.add(current)
                        val p = current.list[current.index]
                        val shapes = possibleShapes(p, input, current.map)
                        for (shape in shapes) {
                            val nextMap = mutableMapOf<Position, Char>()
                            nextMap.putAll(current.map)
                            nextMap[p] = shape
                            if (current.index < current.list.size - 1) {
                                val nextKey = Key(current.list, current.index + 1, nextMap)
                                if (!visited.contains(nextKey)) {
                                    toVisit.add(nextKey)
                                }
                            } else {
                                if (isValid(inputData, nextMap).first) {
                                    validMaps.add(nextMap)
                                } else if (stuck) {
                                    blocksMaps.computeIfAbsent(block) { ArrayList() }
                                    blocksMaps[block]!!.add(nextMap)
                                }
                            }
                        }
                    }
                    if (validMaps.size == 1) {
                        applyMap(input, validMaps[0])
                    } else if (validMaps.isEmpty()) {
                        //throw IllegalStateException("No valid maps")
                        nextUnprocessed.add(block)
                        println("\nNo valid maps\n")
                    } else {
                        println("\nMultiple maps\n")
                        validMaps.forEach {
                            printMap(it, input)
                        }
                        //throw IllegalStateException("Multiple maps")
                        nextUnprocessed.add(block)
                    }
                }
                unprocessed = nextUnprocessed
                stuck = unprocessed.size == currentUnprocessed
                if (stuck && blocksMaps.isNotEmpty()) {
                    processStuck3(inputData, unprocessed, blocksMaps)
                    break
                }
            }

            print(input)
            return printTime(input)
        }

        fun processStuck(inputData: Input, unprocessedBlocks: List<Set<Position>>, blocksMaps: MutableMap<Set<Position>, ArrayList<Map<Position, Char>>>) {
            val input = inputData.input
            val toVisit = LinkedList<Pair<Int, List<Int>>>()
            val unprocessedBlocksReversed = unprocessedBlocks.reversed()
            val blocks = unprocessedBlocks
            val start = ArrayList<Int>(blocks.size)
            for (i in blocks.indices) {
                start.add(-1)
            }
            toVisit.add(Pair(0, start))
            while (toVisit.isNotEmpty()) {
                (val index = first, val indexes = second) = toVisit.remove()
                if (index == blocks.size) {
                    if (isValid(inputData, blocks, indexes, blocksMaps).first) {
                        println("\n!Eureka!\n")
                        printTime(input)
                        return
                    }
                    continue
                } else if (index > 0) {
                    if (isValid(inputData, blocks, indexes, blocksMaps).first) {
                        applyMap(input, merge(blocks, indexes, blocksMaps))
                        return
                    }
                }
                val positionSet = blocks[index]
                val solutions = blocksMaps[positionSet]!!
                for (j in solutions.indices) {
                    val indexesCopy = ArrayList(indexes)
                    indexesCopy[index] = j
                    toVisit.add(Pair(index + 1, indexesCopy))
                }
            }
        }

        fun processStuck2(inputData: Input, unprocessedBlocks: List<Set<Position>>, blocksMaps: MutableMap<Set<Position>, ArrayList<Map<Position, Char>>>) {
            val input = inputData.input
            val blocks = unprocessedBlocks
            val start = ArrayList<Int>(blocks.size)
            for (i in blocks.indices) {
                start.add(0)
            }
            var i = 19999
            while (true) {
                var iCopy = i
                for (j in start.indices) {
                    val positionSet = blocks[j]
                    val solutions = blocksMaps[positionSet]!!
                    start[j] = iCopy % solutions.size
                    iCopy /= solutions.size
                }
                if (isValid(inputData, blocks, start, blocksMaps).first) {
                    println("\n!Eureka!\n")
                    printTime(input)
                    return
                }
                i++
                if (i % 20_000 == 0) {
                    // Processed i: 200000
                    println("Processed i: $i")
                }
            }
        }

        fun processStuck3(inputData: Input, unprocessedBlocks: List<Set<Position>>, blocksMaps: MutableMap<Set<Position>, ArrayList<Map<Position, Char>>>) {
            val input = inputData.input
            val blocks = unprocessedBlocks
            val start = ArrayList<Int>(blocks.size)
            for (i in blocks.indices) {
                start.add(0)
            }
            for (block in blocks) {
                val solutions = blocksMaps[block]!!
                var maxVisited = 0
                var s: Map<Position, Char>? = null
                for (solution in solutions) {
                    val res = isValid(inputData, solution, countVisited = true)
                    if (res.first && res.second > maxVisited) {
                        maxVisited = res.second
                        s = solution
                    }
                }
                applyMap(input, s!!)
            }
            val someP = unprocessedBlocks[0].first()
            val someMap = mapOf(someP to inputData.input[someP.y][someP.x])
            val res = isValid(inputData, someMap)
            if (res.first) {
                printTime(input)
            }
        }

        fun applyMap(input: List<CharArray>, map: Map<Position, Char>) {
            map.entries.forEach {
                input[it.key.y][it.key.x] = it.value
            }
            print(input)
        }

        fun printMap(map: Map<Position, Char>, input: List<CharArray>) {
            val minI: Int = map.keys.minOf { it.y }
            val maxI: Int = map.keys.maxOf { it.y }
            println("\n------\n")
            for (i in (minI .. maxI)) {
                for (j in input[i].indices) {
                    val p = Position(j, i)
                    if (map.containsKey(p)) {
                        print(map[p])
                    } else {
                        print(' ')
                    }
                }
                println()
            }
        }

        fun merge(unprocessed: List<Set<Position>>, indexes: List<Int>, blocksMaps: MutableMap<Set<Position>, ArrayList<Map<Position, Char>>>): Map<Position, Char> {
            val resMap = mutableMapOf<Position, Char>()
            for (i in indexes.indices) {
                val j = indexes[i]
                if (j == -1) {
                    break
                }
                resMap.putAll(blocksMaps[unprocessed[i]]!![j])
            }
            return resMap
        }

        fun isValid(inputData: Input, unprocessed: List<Set<Position>>, indexes: List<Int>, blocksMaps: MutableMap<Set<Position>, ArrayList<Map<Position, Char>>>): Pair<Boolean, Int> {
            return isValid(inputData, merge(unprocessed, indexes, blocksMaps))
        }

        fun isValid(inputData: Input, map: Map<Position, Char>, countVisited: Boolean = false): Pair<Boolean, Int> {
            var minVisited: Int = Int.MAX_VALUE
            val input = inputData.input
            val allVisited = mutableSetOf<Position>()
            for (positionToCheck in map.keys) {
                if (allVisited.contains(positionToCheck)) {
                    continue
                }
                val visited = mutableSetOf<Pair<Position, Position>>()
                val visitedP = mutableSetOf<Position>()
                val toVisit = LinkedList<Pair<Position, Position>>()
                toVisit.add(Pair(positionToCheck, positionToCheck))
                while (toVisit.isNotEmpty()) {
                    val currentPair = toVisit.remove()
                    if (visited.contains(currentPair)) {
                        return Pair(visitedP.size == inputData.shapes, visitedP.size)
                    }
                    visited.add(currentPair)
                    val current = currentPair.second
                    visitedP.add(current)
                    allVisited.add(current)
                    val char = charAt(current, input, map)
                    val nextP: Set<Position> = when(char) {
                        '|' -> listOf(Position(current.x, current.y + 1), Position(current.x, current.y - 1))
                        '-' -> listOf(Position(current.x - 1, current.y), Position(current.x + 1, current.y))
                        'F' -> listOf(Position(current.x + 1, current.y), Position(current.x, current.y + 1))
                        'J' -> listOf(Position(current.x, current.y - 1), Position(current.x - 1, current.y))
                        '7' -> listOf(Position(current.x - 1, current.y), Position(current.x, current.y + 1))
                        'L' -> listOf(Position(current.x, current.y - 1), Position(current.x + 1, current.y))
                        else -> emptyList()
                    }.filter { withinBorders(it, input) }
                        .filter {
                            val charAt = charAt(it, input, map)
                            charAt != '#' && charAt != '.'
                        }
                        .toSet()
                    nextP.filter { it != currentPair.first }.forEach { toVisit.add(Pair(current, it)) }
                }
                if (visitedP.size == inputData.shapes) {
                    return Pair(true, visitedP.size)
                }
                if (visitedP.size < minVisited) {
                    minVisited = visitedP.size
                }
            }
            return Pair(true, minVisited)
        }

        fun charAt(y: Int, x:Int, input: List<CharArray>, map: Map<Position, Char>): Char =
            charAt(Position(x, y), input, map)
        fun charAt(p: Position, input: List<CharArray>, map: Map<Position, Char>): Char =
            map.getOrDefault(p, if (withinBorders(p, input)) input[p.y][p.x] else '#')

        fun possibleShapes(p: Position, input: List<CharArray>, map: Map<Position, Char>): Set<Char> {
            val i = p.y
            val j = p.x
            val leftChar = charAt(i, j - 1, input, map)
            val leftBlocked = leftChar == '#' || leftChar == '|' || leftChar == '7' || leftChar == 'J'
            val leftHor = !leftBlocked && (leftChar == 'F' || leftChar == 'L' || leftChar == '-')
            val topChar = charAt(i - 1, j, input, map)
            val topBlocked = topChar == '#' || topChar == '-' || topChar == 'L' || topChar == 'J'
            val topVert = !topBlocked && (topChar == 'F' || topChar == '7' || topChar == '|')
            val rightChar = charAt(i, j + 1, input, map)
            val rightBlocked = rightChar == '#' || rightChar == '|' || rightChar == 'F' || rightChar == 'L'
            val rightHor = !rightBlocked && (rightChar == '7' || rightChar == 'J' || rightChar == '-')
            val bottomChar = charAt(i + 1, j, input, map)
            val bottomBlocked = bottomChar == '#' || bottomChar == '-' || bottomChar == 'F' || bottomChar == '7'
            val bottomVert = !bottomBlocked && (bottomChar == 'L' || bottomChar == 'J' || bottomChar == '|')
            if ((leftBlocked && topBlocked) || (rightHor && bottomVert)) {
                if (rightBlocked || bottomBlocked || topVert || leftHor) {
                    return emptySet()
                }
                return setOf('F')
            } else if ((rightBlocked && topBlocked) || (leftHor && bottomVert)) {
                if (leftBlocked || bottomBlocked || topVert || rightHor) {
                    return emptySet()
                }
                return setOf('7')
            } else if ((leftBlocked && bottomBlocked) || (rightHor && topVert)) {
                if (rightBlocked || topBlocked || leftHor || bottomVert) {
                    return emptySet()
                }
                return setOf('L')
            } else if ((rightBlocked && bottomBlocked) || (leftHor && topVert)) {
                if (topBlocked || leftBlocked || rightHor || bottomVert) {
                    return emptySet()
                }
                return setOf('J')
            }
            if (!leftBlocked && !rightBlocked && (leftChar == 'F' || leftChar == 'L' || leftChar == '-') &&
                (rightChar == '7' || rightChar == 'J' || rightChar == '-')
            ) {
                if (leftBlocked || rightBlocked || topVert || bottomVert) {
                    return emptySet()
                }
                return setOf('-')
            }
            if (topBlocked && bottomBlocked) {
                if (leftBlocked || rightBlocked || topVert || bottomVert) {
                    return emptySet()
                }
                return setOf('-')
            }
            if (!topBlocked && !bottomBlocked && (topChar == 'F' || topChar == '7' || topChar == '|') &&
                (bottomChar == 'L' || bottomChar == 'J' || bottomChar == '|')
            ) {
                if (topBlocked || bottomBlocked || leftHor || rightHor) {
                    return emptySet()
                }
                return setOf('|')
            }
            if (leftBlocked && rightBlocked) {
                if (topBlocked || bottomBlocked || leftHor || rightHor) {
                    return emptySet()
                }
                return setOf('|')
            }

            val res = mutableSetOf<Char>()
            if ((topVert || topChar == '.') && (bottomVert || bottomChar == '.')
                && (leftBlocked || leftChar == '.') && (rightBlocked || rightChar == '.')) {
                res.add('|')
            }
            if ((leftHor || leftChar == '.') && (rightHor || rightChar == '.')
                && (topBlocked || topChar == '.') && (bottomBlocked || bottomChar == '.')) {
                res.add('-')
            }
            if ((rightHor || rightChar == '.') && (bottomVert || bottomChar == '.')
                && (leftBlocked || leftChar == '.') && (topBlocked || topChar == '.')) {
                res.add('F')
            }
            if ((topVert || topChar == '.') && (rightHor || rightChar == '.')
                && (leftBlocked || leftChar == '.') && (bottomBlocked || bottomChar == '.')) {
                res.add('L')
            }
            if ((leftHor || leftChar == '.') && (bottomVert || bottomChar == '.')
                && (topBlocked || topChar == '.') && (rightBlocked || rightChar == '.')) {
                res.add('7')
            }
            if ((topVert || topChar == '.') && (leftHor || leftChar == '.')
                && (rightBlocked || rightChar == '.') && (bottomBlocked || bottomChar == '.')) {
                res.add('J')
            }
            return res
        }

        fun findAllFreeBlocks(input: List<CharArray>): Set<Set<Position>> {
            val res = HashSet<Set<Position>>()
            while (true) {
                val block = findFreeBlock(input, res)
                if (block.isEmpty()) {
                    break
                }
                res.add(block)
            }
            return res
        }

        fun findFreeBlock(input: List<CharArray>, occupied: Set<Set<Position>>): Set<Position> {
            var next: Position? = null
            for (i in input.indices) {
                var stop = false
                for (j in input[0].indices) {
                    if (input[i][j] == '.') {
                        val p = Position(j, i)
                        var alreadyOccupied = false
                        for (block in occupied) {
                            if (block.contains(p)) {
                                alreadyOccupied = true
                                break
                            }
                        }
                        if (alreadyOccupied) {
                            continue
                        }
                        next = p
                        stop = true
                        break
                    }
                }
                if (stop) {
                    break
                }
            }
            if (next == null) {
                return Collections.emptySet()
            }
            val toVisit = LinkedList<Position>()
            toVisit.add(next)
            val visited = HashSet<Position>()
            while (toVisit.isNotEmpty()) {
                val current = toVisit.remove()
                if (visited.contains(current)) {
                    continue
                }
                visited.add(current)
                listOf(
                    Position(current.x - 1, current.y),
                    Position(current.x + 1, current.y),
                    Position(current.x, current.y - 1),
                    Position(current.x, current.y + 1)
                ).filter { isDot(it, input) }
                    .filter { !visited.contains(it) }
                    .forEach { toVisit.add(it) }
            }
            return visited
        }

        fun isDot(position: Position, input: List<CharArray>): Boolean {
            return withinBorders(position, input) && input[position.y][position.x] == '.'
        }

        fun withinBorders(position: Position, input: List<CharArray>): Boolean {
            return position.x >= 0 && position.x < input[0].size && position.y >= 0 && position.y < input.size
        }

        data class Input(
            val input: List<CharArray>,
            val shapes: Int
        )
        data class Key(
            val list: List<Position>,
            val index: Int,
            val map: Map<Position, Char>
        )
    }
}