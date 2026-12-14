package org.lialikov.adventofcode.util.kotlin

import org.lialikov.adventofcode.model.Position
import java.util.function.Predicate
import java.util.stream.Stream

class MapUtil {

    companion object {
        fun find(map: List<CharArray>, ch: Char): Position {
            for (i in map.indices) {
                for (j in map[i].indices) {
                    if (map[i][j] == ch) {
                        return Position(j, i)
                    }
                }
            }
            throw IllegalStateException("$ch cannot be found")
        }

        fun print(map: List<CharArray>) {
            print(map, 0, map[0].size - 1)
        }

        fun print(map: List<CharArray>, startJ: Int, endJ: Int) {
            for (line in map) {
                for (j in startJ..endJ) {
                    kotlin.io.print(line[j])
                }
                println()
            }
            println()
        }

        fun withinBorders(map: List<CharArray>, p: Position): Boolean {
            return p.x >= 0 && p.x < map[0].size && p.y >= 0 && p.y < map.size
        }

        fun neighbours(map: List<CharArray>, p: Position, filter: Predicate<Pair<Position, Position>>): List<Position> = Stream.of(
            Position(p.x - 1, p.y),
            Position(p.x + 1, p.y),
            Position(p.x, p.y - 1),
            Position(p.x, p.y + 1)
        )
            .filter { withinBorders(map, it) && filter.test(Pair(p, it)) }
            .toList()

        fun dijkstraFindNext(map: List<CharArray>, visited: Set<Position>, start: Position, distances: Map<Position, Long>, filter: Predicate<Pair<Position, Position>>): Position? {
            if (!visited.contains(start)) {
                return start
            }
            val unvisited = visited.flatMap { p ->
                neighbours(map, p, filter)
            }
                .filter { !visited.contains(it) }
            var minD = Long.MAX_VALUE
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

        fun dijkstra(map: List<CharArray>, start: Position, filter: Predicate<Pair<Position, Position>>): Map<Position, Long> {
            val distances = mutableMapOf<Position, Long>()
            distances[start] = 0
            val visited = mutableSetOf<Position>()
            var next = dijkstraFindNext(map, visited, start, distances, filter)
            while (next != null) {
                val nextD = distances[Position(next.x, next.y)]!!
                val neighbours = neighbours(map, next, filter)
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

                next = dijkstraFindNext(map, visited, start, distances, filter)
            }
            return distances
        }
    }

}