package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.model.Direction
import org.lialikov.adventofcode.model.Position
import org.lialikov.adventofcode.util.FileUtil
import org.lialikov.adventofcode.util.kotlin.MapUtil
import org.lialikov.adventofcode.util.kotlin.MapUtil.Companion.withinBorders
import java.util.function.Predicate
import java.util.regex.Pattern
import java.util.stream.Stream

class Adv2026Day12 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 19472200
            println(part1("2026/2026-12-12-sample1-1.txt"))
            // 1795225472 That's not the right answer; your answer is too low.
            // 885409303295872. 885 409 303 295 872
            println(part1("2026/2026-12-12.txt"))
        }

        fun part1(inputFile: String): Long {
            val input = readInput(inputFile)
            val straightPath = Pair(Direction.W, Direction.E)
            val straight = input.rooms.filter { it.paths[0]!!.containsKey(straightPath) }
            val noPaths = input.rooms.filter { it.paths[0]!!.isEmpty() }
            val noEast = input.rooms.filter {
                !it.paths[0]!!.containsKey(straightPath) &&
                        !it.paths[0]!!.containsKey(Pair(Direction.N, Direction.E)) &&
                        !it.paths[0]!!.containsKey(Pair(Direction.S, Direction.E))
            }
//            straight.forEach { println("Straight: ${it.name}") }
//            noPaths.forEach { println("No paths: ${it.name}") }
//            noEast.forEach { println("No east paths: ${it.name}") }

            val roomToPaths = HashMap<Char, Map<Pair<Direction, Direction>, Long>>()
            input.rooms.forEach { (val name, val paths) ->
                roomToPaths[name] = paths[0]!!
            }

            for (level in (1 .. 9)) {
                for (room in input.rooms) {
                    calcExpansionPaths(input, room, level)
                }
            }

            val tRoom = input.rooms.first { it.name == 'T' }
            return tRoom.paths[9]!![Pair(Direction.W, Direction.E)]!!
        }

        fun readInput(inputFile: String): Input {
            val lines = FileUtil.readLines(inputFile)
            val rooms = ArrayList<Room>()
            val namePattern = Pattern.compile("Room \"(\\w)\":")
            var name: Char? = null
            var isRecursive: Boolean = true
            var recursive: MutableList<CharArray>? = null
            var mundane: MutableList<CharArray>? = null
            for (line in lines) {
                val nameMatcher = namePattern.matcher(line)
                if (nameMatcher.matches()) {
                    if (name != null) {
                        val paths = mutableMapOf<Int, MutableMap<Pair<Direction, Direction>, Long>>()
                        paths[0] = calcPaths(mundane!!)
                        rooms.add(
                            Room(
                                name,
                                recursive!!,
                                recursive[0].size,
                                recursive.size,
                                mundane,
                                mundane[0].size,
                                mundane.size,
                                paths
                            )
                        )
                    }
                    val nameStr = nameMatcher.group(1)
                    if (nameStr.length != 1) {
                        throw IllegalStateException("Invalid room name: $nameStr")
                    }
                    name = nameStr[0]
                    recursive = ArrayList()
                    mundane = ArrayList()
                    isRecursive = true
                    continue
                } else if (line.isEmpty()) {
                    isRecursive = recursive!!.isEmpty()
                    continue
                }
                if (isRecursive) {
                    recursive!!.add(line.toCharArray())
                } else {
                    mundane!!.add(line.toCharArray())
                }
            }
            val paths = mutableMapOf<Int, MutableMap<Pair<Direction, Direction>, Long>>()
            paths[0] = calcPaths(mundane!!)
            rooms.add(
                Room(
                    name!!,
                    recursive!!,
                    recursive[0].size,
                    recursive.size,
                    mundane,
                    mundane[0].size,
                    mundane.size,
                    paths
                )
            )

            return Input(rooms,  rooms.associateBy { it.name })
        }

        fun calcPaths(mundane: List<CharArray>): MutableMap<Pair<Direction, Direction>, Long> {
            val res = mutableMapOf<Pair<Direction, Direction>, Long>()
            val left = Pair(Position(0, mundane.size / 2), Direction.W)
            val top = Pair(Position(mundane[0].size / 2, 0), Direction.N)
            val bottom = Pair(Position(mundane[0].size / 2, mundane.size - 1), Direction.S)
            val right = Pair(Position(mundane[0].size - 1, mundane.size / 2), Direction.E)
            val starts = listOf(left, top, bottom, right)
            for (start in starts) {
                if (mundane[start.first.y][start.first.x] != '.') {
                    throw IllegalStateException("Invalid room start: $start")
                }
                val distances = MapUtil.dijkstra(mundane, start.first, { mundane[it.second.y][it.second.x] == '.' })
                var d = distances[right.first]
                if (start.first != right.first && d != null) {
                    res[Pair(start.second, right.second)] = d
                }
                d = distances[top.first]
                if (start.first != top.first && d != null) {
                    res[Pair(start.second, top.second)] = d
                }
                d = distances[bottom.first]
                if (start.first != bottom.first && d != null) {
                    res[Pair(start.second, bottom.second)] = d
                }
                d = distances[left.first]
                if (start.first != left.first && d != null) {
                    res[Pair(start.second, left.second)] = d
                }
            }
            return res
        }

        fun paths(input: Input, sourceRoom: Room, position: Position, level: Int): Map<Pair<Direction, Direction>, Long> =
            paths(input.byChar[sourceRoom.recursive[position.y][position.x]]!!, level)
        fun paths(targetRoom: Room, level: Int): Map<Pair<Direction, Direction>, Long> =
            targetRoom.paths[level]!!

        fun calcExpansionPaths(input: Input, room: Room, level: Int) {
            val res = mutableMapOf<Pair<Direction, Direction>, Int>()
            val left = ExtPosition(Position(0, room.recursiveY / 2), Direction.W)
            val top = ExtPosition(Position(room.recursiveX / 2, 0), Direction.N)
            val bottom = ExtPosition(Position(room.recursiveX / 2, room.recursiveY - 1), Direction.S)
            val right = ExtPosition(Position(room.recursiveX - 1, room.recursiveY / 2), Direction.E)
            val starts = listOf(left, top, bottom, right)
            val targetDirections = listOf(Direction.E, Direction.N, Direction.S, Direction.W)
            room.paths.computeIfAbsent(level) { mutableMapOf() }
            for (start in starts) {
                val p = start.p
                val targetRoom = input.byChar[room.recursive[p.y][p.x]]!!
                val paths = paths(targetRoom, level - 1)
                val startPaths = paths.filter { it.key.first == start.source }
                if (startPaths.isEmpty()) {
                    continue
                }
                val distances = dijkstra(input, room, start, level)

                for (targetDirection in targetDirections) {
                    val distPath = distPath(input, room, distances, targetDirection, level)
                    if (distPath != null) {
                        room.paths[level]!![Pair(start.source, targetDirection)] = distPath
                    }
                }
            }
        }

        fun distPath(input:Input, room: Room, distances: Map<ExtPosition, Long>, direction: Direction, level: Int): Long? {
            val p = when (direction) {
                Direction.E -> Position(room.recursiveX - 1, room.recursiveY / 2)
                Direction.N -> Position(room.recursiveX / 2, 0)
                Direction.S -> Position(room.recursiveX / 2, room.recursiveY - 1)
                Direction.W -> Position(0, room.recursiveY / 2)
            }
            for ((key, value) in distances) {
                if (key.p == p) {
                    val paths = paths(input, room, key.p, level - 1)
                    val path = paths[Pair(key.source, direction)]
                    if (path != null) {
                        return value + path
                    }
                }
            }
            return null
        }

        fun dijkstra(input: Input, room: Room, start: ExtPosition, level: Int): Map<ExtPosition, Long> {
            val map = room.recursive
            val distances = mutableMapOf<ExtPosition, Long>()
            distances[start] = 0
            val visited = mutableSetOf<ExtPosition>()
            val filter: Predicate<Pair<Position, ExtPosition>> = { (val source = first, val extTarget = second) ->
                if (extTarget.source == Direction.E) {
                    false
                }
                val targetPaths = paths(input, room, extTarget.p, level - 1)
                targetPaths.any { it.key.first == extTarget.source }
            }
            var next = dijkstraFindNext2(map, visited, start, distances, filter)
            while (next != null) {
                val nextD = distances[next]!!
                val neighbours = neighbours2(map, next.p, filter)
                for (neighbour in neighbours) {
                    if (visited.contains(neighbour)) {
                        continue
                    }
                    val neighbourDistance = distances[neighbour]

                    //val sourceRoom = input.byChar[room.recursive[next.p.y][next.p.x]]!!
                    //val targetRoom = input.byChar[room.recursive[neighbour.p.y][neighbour.p.x]]!!
                    val paths = paths(input, room, next.p, level - 1)
                    val path = paths[Pair(next.source, neighbour.source.opposite())] ?: continue

                    val newDistance = nextD + path + 1

                    if (neighbourDistance == null || neighbourDistance > newDistance) {
                        distances[neighbour] = newDistance
                    }
                }
                visited.add(next)

                next = dijkstraFindNext2(map, visited, start, distances, filter)
            }
            return distances
        }

        fun neighbours2(map: List<CharArray>, p: Position, filter: Predicate<Pair<Position, ExtPosition>>): List<ExtPosition> = Stream.of(
            ExtPosition(Position(p.x - 1, p.y), Direction.E),
            ExtPosition(Position(p.x + 1, p.y), Direction.W),
            ExtPosition(Position(p.x, p.y - 1), Direction.S),
            ExtPosition(Position(p.x, p.y + 1), Direction.N)
        )
            .filter { withinBorders(map, it.p) && filter.test(Pair(p, it)) }
            .toList()

        fun dijkstraFindNext2(map: List<CharArray>, visited: Set<ExtPosition>, start: ExtPosition, distances: Map<ExtPosition, Long>, filter: Predicate<Pair<Position, ExtPosition>>): ExtPosition? {
            if (!visited.contains(start)) {
                return start
            }
            val unvisited = visited.flatMap { p ->
                neighbours2(map, p.p, filter)
            }
                .filter { !visited.contains(it) }
            var minD = Long.MAX_VALUE
            var res: ExtPosition? = null
            for (p in unvisited) {
                val d = distances[p]
                if (d != null && d < minD) {
                    minD = d
                    res = p
                }
            }
            return res
        }

        data class ExtPosition(
            val p: Position,
            val source: Direction
        )

        data class Input(
            val rooms: List<Room>,
            val byChar: Map<Char, Room>
        )

        data class Room(
            val name: Char,
            val recursive: List<CharArray>,
            val recursiveX: Int,
            val recursiveY: Int,
            val mundane: List<CharArray>,
            val mundaneX: Int,
            val mundaneY: Int,
            // by recursion level, start with 0
            val paths: MutableMap<Int, MutableMap<Pair<Direction, Direction>, Long>>,
        )

        data class Expansion(
            val map: List<List<ExpansionRoom>>
        )
        data class ExpansionRoom(
            val paths: Map<Pair<Direction, Direction>, Long>
        )
    }
}