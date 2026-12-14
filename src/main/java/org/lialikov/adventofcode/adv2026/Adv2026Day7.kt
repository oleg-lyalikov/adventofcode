package org.lialikov.adventofcode.adv2026

import org.lialikov.adventofcode.model.Position
import org.lialikov.adventofcode.util.FileUtil
import java.util.regex.Pattern
import java.util.stream.Stream
import kotlin.collections.mutableSetOf
import kotlin.collections.set

class Adv2026Day7 {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            // 10185,13797
            //println(part1("2026/2026-12-07-sample1-1.txt"))
            // 17123,16607
            //println(part1("2026/2026-12-07.txt"))

            // 4,4
            //println(part2("2026/2026-12-07-sample2-1.txt"))
            // 7,7
            //println(part2("2026/2026-12-07-sample2-2.txt"))
            // 10,10
            //println(part2("2026/2026-12-07-sample2-3.txt"))
            // 9121,10789 That's not the right answer.
            // 9123.375,10790.75 That's not the right answer.
            // 15118,10591
            println(part2("2026/2026-12-07.txt"))
        }

        val isBetweenPattern: Pattern = Pattern.compile("\\w+\\s+is\\s+between\\s+(\\w+)\\s+and\\s+(\\w+)")
        val isRelativePattern: Pattern = Pattern.compile("\\w+\\s+is\\s+([+-])(\\d+),([+-])(\\d+)\\s+from\\s+(\\w+)")

        fun part1(inputFile: String) : String {
            val solved = solve(inputFile)
            val name = "SHOVEL"
            return print(solved, name)
        }

        fun print(input: Input, name: String): String {
            val solution = input.solutions(name) ?: throw IllegalStateException("Solution is not found")
            return "${solution.x},${solution.y}"
        }

        fun solve(inputFile: String) : Input {
            val input = readInput(inputFile)
            return solve(input)
        }

        fun solve(input: Input) : Input {
            var changed = true
            while (changed) {
                changed = false
                val names = input.locations.keys
                for (key in names) {
                    if (input.solutions(key) != null) {
                        continue
                    }
                    val locations = input.locations(key) ?: continue
//                    for ([key, valueList] in input.locations) {
                        for ((val name, val position, val relative, val between, val betweenOpposite) in locations) {
                            if (position != null) {
                                addSolution(input, key, position)
                            } else if (between != null) {
                                val l1 = input.solutions(between.first)
                                val l2 = input.solutions(between.second)
                                if (l1 != null && l2 != null) {
                                    if ((l2.x - l1.x) % 2 != 0) {
                                        continue
                                        //throw IllegalStateException("double")
                                    }
                                    if ((l2.y - l1.y) % 2 != 0) {
                                        continue
                                        //throw IllegalStateException("double")
                                    }
                                    addSolution(input, key, Position(
                                        l1.x + (l2.x - l1.x) / 2,
                                        l1.y + (l2.y - l1.y) / 2
                                    ))
                                    changed = true
                                }
                            } else if (betweenOpposite != null) {
                                val l1 = input.solutions(betweenOpposite.first)
                                val l2 = input.solutions(betweenOpposite.second)
                                if (l1 != null && l2 != null) {
                                    addSolution(input, key, Position(
                                        l2.x - (l2.x - l1.x) * 2,
                                        l2.y - (l2.y - l1.y) * 2
                                    ))
                                    changed = true
                                }
                            } else if (relative != null) {
                                val l1 = input.solutions(relative.first)
                                if (l1 != null) {
                                    addSolution(input, key, Position(
                                        l1.x + relative.second.x,
                                        l1.y + relative.second.y,
                                    ))
                                    changed = true
                                }
                                val betweens = findBetween(input, key, relative.first)
                                if (betweens.isNotEmpty()) {
                                    if (betweens.size > 1) {
                                        throw IllegalStateException("To check")
                                    }
                                    val between = betweens.iterator().next()
                                    val allKeys = mutableSetOf(between.name, between.between!!.first, between.between.second)
                                    allKeys.remove(key)
                                    allKeys.remove(relative.first)
                                    val withSolution = allKeys.iterator().next()
                                    val solution = input.solutions(withSolution)!!
                                    if (between.name == key) {
                                        val p = Position(solution.x - (relative.second.x * 2), solution.y - (relative.second.y * 2))
                                        addSolution(input, relative.first, p)
                                    } else if (between.name == relative.first) {
                                        val p = Position(solution.x + (relative.second.x * 2), solution.y + (relative.second.y * 2))
                                        addSolution(input, key, p)
                                    } else {
                                        if (relative.second.x % 2 != 0 || relative.second.y % 2 != 0) {
                                            throw IllegalStateException("To double check")
                                        }
                                        val p = Position(solution.x - (relative.second.x / 2), solution.y - (relative.second.y / 2))
                                        addSolution(input, relative.first, p)
                                    }
                                }
                            }
                        }
                   // }
                }
            }
            return input
        }

        fun withSynonyms(input: Input, key: String): Set<String> {
            val keys = mutableSetOf(key)
            val synonyms = input.synonyms[key]
            if (synonyms != null) {
                keys.addAll(synonyms)
            }
            return keys
        }

        fun findBetween(input: Input, key1: String, key2: String): List<Location> {
            return betweenLocations(input)
                .filter { (val name, val between) ->
                    val allKeys = mutableSetOf(name, between!!.first, between.second)
                    var res = false
                    val key1WithSyn = withSynonyms(input, key1)
                    val key2WithSyn = withSynonyms(input, key2)
                    if (key1WithSyn.any { allKeys.contains(it) } && key2WithSyn.any { allKeys.contains(it) }) {
                        allKeys.remove(key1)
                        allKeys.remove(key2)
                        val remainingKey = allKeys.iterator().next()
                        if (input.solutions(remainingKey) != null) {
                            res = true
                        }
                    }
                    res
                }
        }

        fun addSolution(input: Input, startKey: String, solution: Position) {
//            val keys = mutableSetOf(startKey)
//            val synonyms = input.synonyms[startKey]
//            if (synonyms != null) {
//                keys.addAll(synonyms)
//            }
//            for (key in keys) {
//                if (input.solutions.containsKey(key)) {
//                    continue
//                }
//                var locations = input.locations[key]
//                if (locations == null) {
//                    locations = ArrayList()
//                }
//                locations.add(Location(key, solution, null, null, null))
//                input.solutions[key] = solution
//            }
            val key = startKey
            val existingSolution = input.solutions[key]
            if (existingSolution != null) {
                if (existingSolution != solution) {
                    throw IllegalStateException("Duplicate solution")
                }
                return
            }
            var locations = input.locations[key]
            if (locations == null) {
                locations = ArrayList()
            }
            locations.add(Location(key, solution, null, null, null))
            input.solutions[key] = solution
        }

        fun readInput(inputFile: String): Input {
            val lines = FileUtil.readLines(inputFile)
            val res = HashMap<String, ArrayList<Location>>()
            for (line in lines) {
                val locations = readLocations(line)
                locations.forEach {
                    res.computeIfAbsent(it.name) { ArrayList() }.add(it)
                }
            }
            val solutions = mutableMapOf<String, Position>()
            res.forEach { [_, locations] ->
                locations.forEach { (val name, val position) ->
                    if (position != null) {
                        solutions[name] = position
                    }
                }
            }
            return Input(res, HashMap(), solutions)
        }

        fun readLocations(line: String): List<Location> {
            val firstSpaceIndexOf = line.indexOf(" ")
            val name = line.substring(0, firstSpaceIndexOf)
            val isAtIndexOf = line.indexOf("is at")
            val isBetweenIndexOf = line.indexOf("is between")
            if (isAtIndexOf > 0) {
                val coords = line.substring(isAtIndexOf + 6)
                val coordsArray = coords.split(",")
                return listOf(Location(name, Position(coordsArray[0].toInt(), coordsArray[1].toInt()), null, null, null))
            } else if (isBetweenIndexOf > 0) {
                val matcher = isBetweenPattern.matcher(line)
                if (!matcher.matches()) {
                    throw IllegalArgumentException("Invalid line $line")
                }
                val l1 = matcher.group(1)
                val l2 = matcher.group(2)
                return listOf(
                    Location(name, null, null, Pair(l1, l2), null),
                    Location(l1, null, null, null, Pair(name, l2)),
                    Location(l2, null, null, null, Pair(name, l1))
                )
            } else {
                val matcher = isRelativePattern.matcher(line)
                if (!matcher.matches()) {
                    throw IllegalArgumentException("Invalid line $line")
                }
                var x = matcher.group(2).toInt()
                if (matcher.group(1) == "-") {
                    x = -x
                }
                var y = matcher.group(4).toInt()
                if (matcher.group(3) == "-") {
                    y = -y
                }
                val relativeName = matcher.group(5)
                val l1 = Location(name, null, Pair(relativeName, Position(x, y)), null, null)
                val l2 = Location(relativeName, null, Pair(name, Position(-x, -y)), null, null)
                return listOf(l1, l2)
            }
        }

        fun part2(inputFile: String) : String {
            var solved = solve(inputFile)
            var changed = true
            val processed = mutableSetOf<Pair<String, String>>()
            while (changed) {
                changed = false
                val outcome = processRelative(solved, processed)

                for (l in outcome.newLocations) {
                    if (!solved.locations[l.name]!!.contains(l)) {
                        solved.locations[l.name]!!.add(l)
                    }
                }

                var synonymsSet = outcome.synonyms
                recordSynonyms(synonymsSet, processed, solved)
                if (synonymsSet.isNotEmpty()) {
                    changed = true
                }
                synonymsSet = findBetweenSynonyms(solved, processed)
                recordSynonyms(synonymsSet, processed, solved)
                if (synonymsSet.isNotEmpty()) {
                    changed = true
                }
                solved = solve(solved)

                val x = solved.solutions("X")
                if (x != null) {
                    val adasdf = ""
                    //return print(solved, "X")
                }
            }

            return print(solved, "X")
        }

        fun recordSynonyms(synonymsSet: Set<Pair<String, String>>, processed: MutableSet<Pair<String, String>>, solved: Input) {
            for (synonyms in synonymsSet) {
                val firstSet = solved.synonyms[synonyms.first]
                val secondSet = solved.synonyms[synonyms.second]
                var set: HashSet<String>
                if (firstSet == null && secondSet == null) {
                    set = HashSet()
                } else if (firstSet == null && secondSet != null) {
                    set = secondSet
                } else if (firstSet != null && secondSet == null) {
                    set = firstSet
                } else if (firstSet != null && firstSet == secondSet) {
                    set = firstSet
                } else {
                    set = HashSet()
                    set.addAll(firstSet!!)
                    set.addAll(secondSet!!)
                }
                set.add(synonyms.first)
                set.add(synonyms.second)
                solved.synonyms[synonyms.first] = set
                solved.synonyms[synonyms.second] = set
                processed.add(synonyms)

                val solutionFirst = solved.solutions[synonyms.first]
                val solutionSecond = solved.solutions[synonyms.second]

                if (solutionFirst != null) {
                    addSolution(solved, synonyms.second, solutionFirst)
                }
                if (solutionSecond != null) {
                    addSolution(solved, synonyms.first, solutionSecond)
                }

//                if (solutionFirst != null && solutionSecond == null) {
//                    addSolution(solved, synonyms.second, solutionFirst)
//                }
//                if (solutionFirst == null && solutionSecond != null) {
//                    addSolution(solved, synonyms.first, solutionSecond)
//                }
            }
        }

        fun findBetweenSynonyms(solved: Input, processed: Set<Pair<String, String>>): Set<Pair<String, String>> {
            val res = mutableSetOf<Pair<String, String>>()
            val names = solved.locations.keys
            for (key in names) {
                val locations = solved.locations(key)
                if (locations != null) {
                    for (location in locations) {
                        if (location.between != null) {
                            for (key2 in names) {
                                val locations2 = solved.locations(key2)
                                if (locations2 != null) {
                                    for (location2 in locations2) {
                                        if (location2.between != null) {
                                            val list1 = listOf(key, location.between.first, location.between.second)
                                            val list2 = listOf(key2, location2.between.first, location2.between.second)
                                            val synonyms = synonyms(list1, list2)
                                            if (synonyms != null && !processed.contains(synonyms)) {
                                                res.add(synonyms)
                                            }
                                            val list3 = listOf(key2, location2.between.second, location2.between.first)
                                            val synonyms3 = synonyms(list1, list3)
                                            if (synonyms3 != null && !processed.contains(synonyms3)) {
                                                res.add(synonyms3)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return res
        }

        fun betweenLocations(input: Input): Collection<Location> =
            input.locations.values.flatten().filter { it.between != null }

        fun processRelative(solved: Input, processed: Set<Pair<String, String>>): ProcessOutcome{
            val synonyms = mutableSetOf<Pair<String, String>>()
            val byPosition = HashMap<Position, HashSet<Location>>()
            val names = solved.locations.keys
            for (key in names) {
                val locations = solved.locations(key)
                if (locations != null) {
                    for (location in locations) {
                        if (location.relative != null) {
                            byPosition.computeIfAbsent(location.relative.second) { HashSet() }.add(location)
                        }
                    }
                }
            }
            val betweenLocations = betweenLocations(solved)
            val newLocations = HashSet<Location>()
            byPosition.filter { [_, value] -> value.size > 1 }
                .forEach { [position, locations] ->
                    val locationsList = locations.toList()
                    for (i in locationsList.indices) {
                        for (j in i + 1 ..< locationsList.size) {
                            val l1 = locationsList[i]
                            val l2 = locationsList[j]

                            val r1 = l1.relative!!.first
                            val r2 = l2.relative!!.first
                            if (l1.name == l2.name && r1 != r2) {
                                val syn = Pair(r1, r2)
                                if (!processed.contains(syn)) {
                                    synonyms.add(syn)
                                }
                            } else if (l1.name != l2.name && r1 == r2) {
                                val syn = Pair(l1.name, l2.name)
                                if (!processed.contains(syn)) {
                                    synonyms.add(syn)
                                }
                            }
                            betweenLocations.filter { it.between!!.first == l1.name && it.between.second == l2.name }.forEach {
                                betweenLocations.filter { innerBetween ->
                                    (innerBetween.between!!.first == r1 && innerBetween.between.second == r2) ||
                                            (innerBetween.between.first == r2 && innerBetween.between.second == r1)
                                }.forEach { foundBetween ->
                                    newLocations.add(Location(it.name, null, Pair(foundBetween.name, position), null, null))
                                }
//                                newLocations.add(Location(
//                                    it.name,
//                                    null,
//                                    null,
//                                    Pair(r1, r2),
//                                    null
//                                ))
                            }
                            betweenLocations.filter { it.between!!.first == l2.name && it.between.second == l1.name }.forEach {
                                betweenLocations.filter { innerBetween ->
                                    (innerBetween.between!!.first == r1 && innerBetween.between.second == r2) ||
                                            (innerBetween.between.first == r2 && innerBetween.between.second == r1)
                                }.forEach { foundBetween ->
                                    newLocations.add(Location(it.name, null, Pair(foundBetween.name, position), null, null))
                                }
//                                newLocations.add(Location(
//                                    it.name,
//                                    null,
//                                    null,
//                                    Pair(r2, r1),
//                                    null
//                                ))
                            }
                        }
                    }
                }

            for (key in names) {
                val locations = solved.locations(key)?.filter { it.relative != null } ?: continue
                for (i in locations.indices) {
                    for (j in (i + 1..< locations.size)) {
                        val location1 = locations[i]
                        val location2 = locations[j]
                        val rp1 = location1.relative!!.second
                        val rp2 = location2.relative!!.second
                        if (rp1 != rp2) {
                            val p1 = Position(rp2.x - rp1.x, rp2.y - rp1.y)
                            val newLocation1 = Location(location1.relative.first, null, Pair(location2.relative.first, p1), null, null)
                            val p2 = Position(rp1.x - rp2.x, rp1.y - rp2.y)
                            val newLocation2 = Location(location2.relative.first, null, Pair(location1.relative.first, p2), null, null)
                            newLocations.add(newLocation1)
                            newLocations.add(newLocation2)
                        }
                    }
                }
            }

            return ProcessOutcome(synonyms, newLocations)
        }

        fun synonyms(between1: List<String>, between2: List<String>): Pair<String, String>? {
            var iDiffers = -1
            for (i in 0 until between1.size) {
                if (between1[i] != between2[i]) {
                    if (iDiffers >= 0) {
                        return null
                    }
                    iDiffers = i
                }
            }
            if (iDiffers == -1) {
                return null
            }
            return Pair(between1[iDiffers], between2[iDiffers])
        }

        data class ProcessOutcome(
            val synonyms: Set<Pair<String, String>>,
            val newLocations: Set<Location>
        )

        data class Input(
            val locations: HashMap<String, ArrayList<Location>>,
            val synonyms: HashMap<String, HashSet<String>>,
            val solutions: MutableMap<String, Position>
        ) {
            fun locations(name: String): Set<Location>? {
                val names = synonyms[name]
                if (names.isNullOrEmpty()) {
                    return locations[name]?.toSet()
                }
                return Stream.concat(names.stream(), Stream.of(name))
                    .flatMap { locations[it]?.stream() }
                    .toList().toSet()
            }
            fun solutions(name: String): Position? {
                val names = synonyms[name]
                if (names.isNullOrEmpty()) {
                    return solutions[name]
                }
                val stream = Stream.concat(names.stream(), Stream.of(name))
                    .map { solutions[it] }
                    .filter { it != null }
                val set = stream.toList().toSet()
                if (set.size > 1) {
                    throw IllegalStateException("More than 1 solution")
                }
                return if (set.isEmpty()) null else set.iterator().next()
                //return stream.findFirst().orElse(null)
            }
        }

        data class Location(
            val name: String,
            val position: Position?,
            val relative: Pair<String, Position>?,
            val between: Pair<String, String>?,
            val betweenOpposite: Pair<String, String>?
        )
    }
}