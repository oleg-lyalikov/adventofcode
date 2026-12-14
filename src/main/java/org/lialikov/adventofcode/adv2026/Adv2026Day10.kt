package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.model.Direction
import org.lialikov.adventofcode.model.Position
import org.lialikov.adventofcode.util.FileUtil
import java.util.stream.Stream
import kotlin.collections.indices

class Adv2026Day10 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 48384
            //println(part1("2026/2026-12-10-sample1-1.txt"))
            // 950902784 That's not the right answer; your answer is too low.
            // 69670379520
            //println(part1("2026/2026-12-10.txt"))

            // 11424
            //println(part2("2026/2026-12-10-sample1-1.txt"))
            // 34
            //println(part2("2026/2026-12-10-sample1-2.txt"))
            // Input 1: 40
            // Input 2: 25
            // Input 3: 29
            // Input 4: 82
            // Input 5: 576
            // 1639038240 That's not the right answer; your answer is too high.
            // 1479306240 That's not the right answer; your answer is too high.
            // 1369728000
            println(part2("2026/2026-12-10.txt", 1, mapOf(
                1 to 40,
                2 to 27,
                3 to 29,
                4 to 82,
                5 to 576
            )))
        }

        const val MAX_DISTANCE = Int.MAX_VALUE / 100

        fun part1(inputFile: String): Long {
            val inputs = readInput(inputFile)
            var res = 1L
            for (input in inputs) {
                val distances = calcMinDistances(input, input.robots)
                var currentRes = 0L
                for (s in input.shelters) {
                    val sd = distances[s]!!
                    currentRes += sd
                }
                res *= currentRes
            }
            return res
        }

        private fun free(input: Input, p: Position) =
            p.x >= 0 && p.x < input.map[0].size && p.y >= 0 && p.y < input.map.size &&
                    (input.map[p.y][p.x] == '.' || input.map[p.y][p.x] == 'S' || input.map[p.y][p.x] == '@')

        private fun neighbours(input: Input, next: Position): List<Position> = Stream.of(
                Position(next.x - 1, next.y),
                Position(next.x + 1, next.y),
                Position(next.x, next.y - 1),
                Position(next.x, next.y + 1)
            ).filter { free(input, it) }.toList()

        private fun findNext(
            input: Input,
            start: Position,
            distances: HashMap<Position, Int>,
            visited: Set<Position>
        ): Position? {
            if (!visited.contains(start)) {
                return start
            }
            val unvisited = visited.flatMap { neighbours(input, it) }.filter { !visited.contains(it) }
            var minD = Int.MAX_VALUE
            var res: Position? = null
            for (p in unvisited) {
                val d = distances[p]
                if (d != null && d < minD) {
                    minD = d
                    res = p
                }
            }
            return res
        }

        fun readInput(inputFile: String): List<Input> {
            val input = FileUtil.readLines(inputFile).map { it.toCharArray() }
            val inputs = ArrayList<Input>()
            var prevI = 0
            for (i in input.indices) {
                if (input[i].isEmpty()) {
                    inputs.add(readInput(input.subList(prevI, i)))
                    prevI = i + 1
                }
            }
            inputs.add(readInput(input.subList(prevI, input.size)))
            return inputs
        }

        fun readInput(input: List<CharArray>): Input {
            val robots = HashSet<Position>()
            val shelters = HashSet<Position>()
            for (i in input.indices) {
                for (j in input[i].indices) {
                    if (input[i][j] == '@') {
                        robots.add(Position(j, i))
                    } else if (input[i][j] == 'S') {
                        shelters.add(Position(j, i))
                    }
                }
            }
            return Input(input, robots, shelters)
        }

        fun calcMinDistances(input: Input, startPositions: Set<Position>): Map<Position, Int> {
            val distances = HashMap<Position, Int>()
            for (start in startPositions) {
                distances[start] = 0
                val visited = HashSet<Position>()
                var next = findNext(input, start, distances, visited)
                while (next != null) {
                    if (next != start && startPositions.contains(next)) {
                        throw IllegalStateException("Start positions intersecting")
                    }
                    val nextD = distances[Position(next.x, next.y)]!!
                    val neighbours = neighbours(input, next)
                    for (neighbour in neighbours) {
                        if (visited.contains(neighbour)) {
                            continue
                        }
                        val nD = distances[neighbour]
                        if (nD == null || nD > (nextD + 1)) {
                            distances[neighbour] = nextD + 1
                        }
                    }
                    visited.add(next)

                    next = findNext(input, start, distances, visited)
                }
            }
            return distances
        }

        fun part2(inputFile: String): Long {
            return part2(inputFile, 1, emptyMap<Int, Int>())
        }

        fun part2(inputFile: String, startIndex: Int, limits: Map<Int, Int>): Long {
            val inputs = readInput(inputFile)
            var res = 1L
            val fff = fromTaskDirections("RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD")
            val test1 = fromTaskDirections("RRRLDLLDDDDRRDDRRRRUU")
            for (i in (startIndex .. inputs.size)) {
                val input = inputs[i - 1]
                val singleLimit: Int = limits.getOrDefault(i, Int.MAX_VALUE)
                val distances = calcMinDistances(input, input.shelters)
                val state = HashMap<StateKey, StateValue>()
                val visited = HashSet<StateKey>()
                val toVisit = LinkedHashSet<StateKey>()
                //val toVisit = HashSet<StateKey>()
                val start = StateKey(input.robots)
                toVisit.add(start)
                val startDistance = distance(distances, start.robots)
                //val maxDiff = start.robots.size * start.robots.size - 1
                //val maxDiff = input.map[0].size / input.robots.size - 1
                //val maxDiff = (input.map[0].size / input.robots.size) * (input.map[0].size / input.robots.size)
                val maxDiff = Int.MAX_VALUE / 100
                //val maxDiff = 6
                val maxDistance = startDistance + maxDiff
                state[start] = StateValue(ArrayList(), startDistance)
                var resValue: StateValue? = null
                while (toVisit.isNotEmpty()) {
                    val iterator = toVisit.iterator()
                    val currentKey = iterator.next()
                    iterator.remove()
                    visited.add(currentKey)
                    (val path, val distance) = state[currentKey]!!
                    for (direction in Direction.entries) {
                        var atLeastOneGood = false
                        val nextPositions = HashSet<Position>()
                        var noDistance = false
                        var newDistance = 0
                        var maxSingleDistance = -1
                        for (currentRobot in currentKey.robots) {
                            val currentDistance = distances[currentRobot]!!
                            val nextPosition = nextPosition(input, currentRobot, direction)
                            val nextDistance = distances[nextPosition]
                            if (nextDistance == null) {
                                noDistance = true
                                break
                            }
                            if (nextDistance > maxSingleDistance) {
                                maxSingleDistance = nextDistance
                            }
                            newDistance += nextDistance
                            if (nextDistance <= currentDistance) {
                                atLeastOneGood = true
                            }
                            nextPositions.add(nextPosition)
                        }
                        //if (noDistance) {
                        //if (noDistance || !atLeastOneGood) {
                        if (noDistance || !atLeastOneGood || ((maxSingleDistance + path.size) > singleLimit)) {
                            continue
                        }

                        //val nextPositions = nextPositions(input, currentKey.robots, direction)
                        val nextStateKey = StateKey(nextPositions)
                        val visitedValue = state[nextStateKey]
                        //if (visitedValue != null && visitedValue.path.size <= path.size) {
                        if (visitedValue != null && visitedValue.path.size <= path.size) {
                            continue
                        }
                        //val newDistance = distance(distances, nextPositions)

                        if (newDistance <= (distance + 100) && ((newDistance + path.size) < maxDistance)) {
                        //if (newDistance <= (distance + 1) || (distance >= startDistance && newDistance <= maxDistance)) {
                        //if (newDistance <= distance || (distance >= startDistance && newDistance <= maxDistance)) {
                            val newPathSize = path.size + 1
                            val newPath = ArrayList<Direction>(newPathSize)
                            newPath.addAll(path)
                            newPath.add(direction)
                            val newValue = StateValue(newPath, newDistance)
                            toVisit.add(nextStateKey)
                            state[nextStateKey] = newValue

                            if (newValue.distance == 0) {
                                if (resValue == null || resValue.path.size > newPath.size) {
                                    resValue = newValue
                                }
                            }
                        }
                    }
                }
                val pathSize = resValue!!.path.size
                println("Input $i: $pathSize")
                // StateValue(path=[S, W, W, W, W, S, S, W, W, E, S, E, S, W, W, S, W, W, S, S], distance=0) !!! DDRRRRDDLLDRDR RR
                res *= pathSize
            }
            return res
        }

        fun fromTaskDirections(directions: String): List<Direction> {
            return directions.toCharArray().map { Direction.fromUpDownNotation(it) }
        }

        fun nextPositions(input: Input, positions: Collection<Position>, direction: Direction): Set<Position> {
            return positions.map { nextPosition(input, it, direction) }.toSet()
        }

        fun nextPosition(input: Input, position: Position, direction: Direction): Position {
            val next = direction.nextPos(position)
            return if (input.map[next.y][next.x] == '#') {
                position
            } else {
                next
            }
        }

        fun distance(distances: Map<Position, Int>, positions: Collection<Position>): Int {
            return positions.map { distances.getOrDefault(it, MAX_DISTANCE) }.reduce(Int::plus)
        }

        fun distances(distances: Map<Position, Int>, positions: Collection<Position>): Map<Position, Int> {
            return positions.associateWith { distances.getOrDefault(it, MAX_DISTANCE) }
        }

        data class StateKey(
            val robots: Set<Position>
        )

        data class StateValue(
            val path: ArrayList<Direction>,
            val distance: Int,
            //val distances: Map<Position, Int>?
        )

        data class Input(
            val map: List<CharArray>,
            val robots: Set<Position>,
            val shelters: Set<Position>
        )
    }
}