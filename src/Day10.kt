import kotlin.io.path.Path

data class RobotPathsResult(val shelter: Pos, val numSteps: Int)

data class Region(
    val walls: MutableMap<Pos,Boolean> = mutableMapOf<Pos,Boolean>(),
    val robots: MutableList<Pos> = mutableListOf(),
    val shelters: MutableList<Pos> = mutableListOf(),

    // store results of BFS algorithm
    val resMinimumPaths: MutableMap<Pos, MutableList<RobotPathsResult>> = mutableMapOf()
)

private val DIRECTIONS = listOf(Pos(1, 0), Pos(-1, 0), Pos(0, 1), Pos(0, -1))

fun Region.computeMinimumPaths() {
    val all = buildSet {
        addAll(walls.keys)
        addAll(robots)
        addAll(shelters)
    }
    val minX = all.minOf { it.x }
    val maxX = all.maxOf { it.x }
    val minY = all.minOf { it.y }
    val maxY = all.maxOf { it.y }

    fun isOpen(p: Pos) =
        p.x in minX..maxX && p.y in minY..maxY && walls[p] != true

    resMinimumPaths.clear()
    for (robot in robots) {
        val dist = mutableMapOf(robot to 0)
        val queue = ArrayDeque<Pos>()
        queue.addLast(robot)

        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            val d = dist.getValue(cur)
            for (dir in DIRECTIONS) {
                val next = cur + dir
                if (isOpen(next) && next !in dist) {
                    dist[next] = d + 1
                    queue.addLast(next)
                }
            }
        }

        for (shelter in shelters) {
            if(resMinimumPaths[robot] == null) {
                resMinimumPaths[robot] = mutableListOf<RobotPathsResult>()
            }
            resMinimumPaths[robot]!!.add(RobotPathsResult(shelter, dist[shelter] ?: Int.MAX_VALUE))
        }
    }
}

fun main() {
    fun parseInput(input: List<String>): List<Region> {
        fun parseLine(r: Region, line: String, y: Int) {
            line.forEachIndexed { x, ch ->
                when(ch) {
                    '#' -> r.walls[Pos(x, y)] = true
                    '@' -> r.robots.add(Pos(x, y))
                    'S' -> r.shelters.add(Pos(x, y))
                    '.' -> { /* noop */ }
                    else -> error("parse error")
                }
            }
        }

        val regions = mutableListOf<Region>()
        var currentRegion = Region()
        input.forEachIndexed { y, line ->
            if(line.trim().isEmpty()) {
                regions.add(currentRegion)
                currentRegion = Region()
            }
            parseLine(currentRegion, line, y)

        }

        regions.add(currentRegion)
        return regions;
    }

    fun part1(input: List<String>): Long {
        val regions = parseInput(input)
        regions.forEach {
            it.computeMinimumPaths()
        }

        // calculate results from paths
        val valuePerRegion = regions.map { region ->
            val valuesPerRobot = region.resMinimumPaths.map { robots ->
                val validPaths = robots.value.filter { it.numSteps < Int.MAX_VALUE }
                println(validPaths)
                validPaths.minBy { p -> p.numSteps }
                    .numSteps.toLong()
            }
            valuesPerRobot.sum()
        }

        return valuePerRegion.fold(1L) { a, v -> a * v }

    }

    fun part2(input: List<String>): Long {
        return input.size.toLong()
    }

    val day = 10
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 48384L)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 45408190464L)

    check(part2(testInput), 21L * 16L * 34L)
    check(part2(input))
}
