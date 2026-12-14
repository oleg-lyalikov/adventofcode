package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.model.Direction
import org.lialikov.adventofcode.model.Position
import org.lialikov.adventofcode.util.FileUtil
import kotlin.math.sqrt

class Adv2026Day6 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 6
            println(part1("2026/2026-12-06-sample1-1.txt"))
            // 1552
            println(part1("2026/2026-12-06.txt"))

            // 12,22
            println(part2("2026/2026-12-06-sample1-1.txt",
                Position(11, 20),
                Position(10, 22),
                Position(12, 20),
                7
            ))
            // 28,53
            println(part2("2026/2026-12-06.txt",
                Position(47, 30),
                Position(29, 59),
                Position(56, 35),
                2026
            ))
        }

        fun part1(inputFile: String) : Int {
            val connections = parse(inputFile)
            val depth = depth(connections)
            var withMaxDepth: Int? = null
            var maxDepth = 1
            for ((key, value) in depth) {
                if (value > maxDepth) {
                    maxDepth = value
                    withMaxDepth = key
                }
            }
            return withMaxDepth!!
        }

        fun depth(connections: Map<Int, HashSet<Int>>) : HashMap<Int, Int> {
            val toVisit = connections.filter { it.value.size < 4 }.map { it.key }.toMutableSet()
            val visited = HashSet<Int>()
            visited.addAll(toVisit)
            val depth = HashMap<Int, Int>()
            while (toVisit.isNotEmpty()) {
                val it = toVisit.iterator()
                val lightNumber = it.next()
                it.remove()
                if (!depth.containsKey(lightNumber)) {
                    depth[lightNumber] = 1
                }
                var found = false
                for (conn in connections[lightNumber]!!) {
                    if (!visited.contains(conn)) {
                        if (found) {
                            throw IllegalStateException("There was already found unvisited connection")
                        }
                        toVisit.add(conn)
                        visited.add(conn)
                        depth[conn] = depth[lightNumber]!! + 1
                        found = true
                    }
                }
            }
            return depth
        }

        fun parse(inputFile: String): Map<Int, HashSet<Int>> {
            val lines = FileUtil.readLines(inputFile)
            val res = HashMap<Int, HashSet<Int>>()
            for (line in lines) {
                val parts = line.split("-")
                val lightNumber = parts[0].toInt()
                val connected = parts[1].split(",").map { it.toInt() }.toMutableSet()
                res.computeIfAbsent(lightNumber) { HashSet() }
                for (conn in connected) {
                    res.computeIfAbsent(lightNumber) { HashSet() }.add(conn)
                    res.computeIfAbsent(conn) { HashSet() }.add(lightNumber)
                }
            }
            return res
        }

        fun part2(inputFile: String, pos1: Position, pos2: Position, pos3: Position, resId: Int) : Position {
            val connections = parse(inputFile)
            val depth = depth(connections)
            val corners = connections.filter { it.value.size == 2 }.map { it.key }
            if (corners.size != 4) {
                throw IllegalStateException("Must be 4 corners: $corners")
            }
            for (corner in corners) {
                val positions1 = positions2(connections, depth, corner, true)
                if (validPositions(positions1, pos1, pos2, pos3)) {
                    return findPosition(positions1, pos1, resId)
                }
                val positions2 = positions2(connections, depth, corner, false)
                if (validPositions(positions2, pos1, pos2, pos3)) {
                    return findPosition(positions2, pos1, resId)
                }
            }
            throw IllegalStateException("Not found")
        }

        fun validPositions(positions: Map<Int, Position>, pos1: Position, pos2: Position, pos3: Position): Boolean {
            val pos11 = positions[1]!!
            val pos21 = positions[2]!!
            val pos31 = positions[3]!!
            val deltaX = pos1.x - pos11.x
            val deltaY = pos1.y - pos11.y
            if ((pos2.x - pos21.x) != deltaX || (pos2.y - pos21.y) != deltaY) {
                return false
            }
            if ((pos3.x - pos31.x) != deltaX || (pos3.y - pos31.y) != deltaY) {
                return false
            }
            return true
        }

        fun findPosition(positions: Map<Int, Position>, pos1: Position, resId: Int): Position {
            val pos11 = positions[1]!!
            val deltaX = pos1.x - pos11.x
            val deltaY = pos1.y - pos11.y
            val position = positions[resId]!!
            return Position(position.x + deltaX, position.y + deltaY)
        }

        fun positions2(connections: Map<Int, HashSet<Int>>, depth: HashMap<Int, Int>, corner: Int, smallestToWest: Boolean): Map<Int, Position> {
            val res = HashMap<Int, Position>()
            val cornerPosition = Position(0, 0)
            res[corner] = cornerPosition
            val conns = connections[corner]!!.toList()
            if (conns.size != 2) {
                throw IllegalStateException("Must be 2 connection for corner: $conns")
            }
            val smallest = if (conns[0] < conns[1]) conns[0] else conns[1]
            val biggest = if (conns[0] < conns[1]) conns[1] else conns[0]
            val toWest = Position(1, 0)
            val toSouth = Position(0, 1)
            res[smallest] = if (smallestToWest) toWest else toSouth
            res[biggest] = if (smallestToWest) toSouth else toWest

            val toProcess = HashSet<Int>()
            toProcess.add(if (smallestToWest) smallest else biggest)

            val size = sqrt(connections.size.toDouble()).toInt()
            var dpth = 0
            while (true) {
                dpth++
                var direction = Direction.W
                if (dpth > 1) {
                    val p1 = Position(dpth - 1, dpth - 2)
                    val p2 = Position(dpth, dpth - 2)
                    val p1Conn = connections.filter { res[it.key] == p1 }.map { it.key }[0]
                    val p2Conn = connections.filter { res[it.key] == p2 }.map { it.key }[0]
                    val newCorner = connections[p1Conn]!!.filter { !res.containsKey(it) }
                    if (newCorner.size != 1) {
                        throw IllegalStateException("Must be 1 corners: $newCorner")
                    }
                    res[newCorner[0]] = Position(dpth - 1, dpth - 1)
                    val unprocessed = connections[p2Conn]!!.filter { !res.containsKey(it) }
                    if (unprocessed.isEmpty()) {
                        break
                    }
                    if (unprocessed.size != 1) {
                        throw IllegalStateException("Must be 1 unprocessed: $unprocessed")
                    }
                    res[unprocessed[0]] = Position(dpth, dpth - 1)
                    toProcess.add(unprocessed[0])
                }
                while (toProcess.isNotEmpty()) {
                    val it = toProcess.iterator()
                    val current = it.next()
                    it.remove()
                    val currentConns = connections[current]!!
                    val toUpdate = currentConns.filter { depth[it]!! == dpth && !res.containsKey(it) }
                    if (toUpdate.isEmpty()) {
                        break
                    }
                    if (toUpdate.size != 1) {
                        throw IllegalStateException("Must be 1 connection for next $currentConns")
                    }
                    val currentPos = res[current]!!
                    if (needTurn(dpth, currentPos, direction, size)) {
                        direction = direction.turnClockwise()
                    }
                    res[toUpdate[0]] = direction.nextPos(currentPos)
                    toProcess.add(toUpdate[0])
                }
            }

            return res
        }

        fun needTurn(depth: Int, pos: Position, direction: Direction, size: Int) : Boolean {
            return when(direction) {
                Direction.E -> pos.x == depth - 1
                Direction.S -> pos.y == (size - 1 - (depth - 1))
                Direction.W -> pos.x == (size - 1 - (depth - 1))
                Direction.N -> pos.y == depth - 1
            }
        }
    }
}