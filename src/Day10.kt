import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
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

fun Region.minCommands(): Int {
    fun canMoveOrOld(p: Pos, d: Pos): Pos {
        val n = p + d
        return if (walls[n] == true) p else n
    }

    val shelterDist = shelters.associateWith { 0 }.toMutableMap()
    val bfsQueue = ArrayDeque(shelters)
    while (bfsQueue.isNotEmpty()) {
        val cur = bfsQueue.removeFirst()
        for (dir in DIRECTIONS) {
            val next = canMoveOrOld(cur, dir)
            if (next !in shelterDist) {
                shelterDist[next] = shelterDist.getValue(cur) + 1
                bfsQueue.addLast(next)
            }
        }
    }

    fun heuristic(state: List<Pos>) = state.maxOf { shelterDist.getValue(it) }

    // Stolen A* code from previous AoC and adapted
    val start = robots.toList()
    val best = hashMapOf(start to 0)
    val buckets = mutableMapOf<Int, MutableList<Pair<Int, List<Pos>>>>()
    var f = heuristic(start)
    buckets.getOrPut(f) { mutableListOf() }.add(0 to start)
    while (buckets.isNotEmpty()) {
        val bucket = buckets[f]
        if (bucket.isNullOrEmpty()) {
            buckets.remove(f)
            f++
            continue
        }
        val [g, cur] = bucket.removeAt(bucket.lastIndex)
        if (g != best[cur]) continue
        if (f == g) return g
        val ng = g + 1
        for (dir in DIRECTIONS) {
            val next = cur.map { canMoveOrOld(it, dir) }
            if (ng < (best[next] ?: Int.MAX_VALUE)) {
                best[next] = ng
                buckets.getOrPut(ng + heuristic(next)) { mutableListOf() }.add(ng to next)
            }
        }
    }
    return Int.MAX_VALUE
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
                validPaths.minBy { p -> p.numSteps }
                    .numSteps.toLong()
            }
            valuesPerRobot.sum()
        }

        return valuePerRegion.fold(1L) { a, v -> a * v }

    }

    fun part2(input: List<String>): Long = runBlocking {
        // using coroutines from a previous attempt but that didnt help either
        // since it was just one of the regions that turned out to be tricky with
        // the naive BFS approach from part1
        parseInput(input).map { region ->
            async(Dispatchers.Default) {
                region.minCommands().also { println("Debug: $it") }
            }
        }.awaitAll().fold(1L) { acc, commands -> acc * commands }
    }

    val day = 10
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 48384L)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 45408190464L)

    check(part2(testInput), 21L * 16L * 34L)
    check(part2(input))
}
