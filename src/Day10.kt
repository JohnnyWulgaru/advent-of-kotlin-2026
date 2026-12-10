import kotlin.io.path.Path

data class RobotPaths(val robotStart: Pos, val shelter: Pos, val numSteps: Int)

data class Region(
    val walls: MutableMap<Pos,Boolean> = mutableMapOf<Pos,Boolean>(),
    val robots: MutableList<Pos> = mutableListOf(),
    val shelters: MutableList<Pos> = mutableListOf(),

    // store results of BFS algorithm
    val resMinimumPaths: MutableList<RobotPaths> = mutableListOf<RobotPaths>()
)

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

    fun part1(input: List<String>): Int {
        val regions = parseInput(input)



        return input.size
    }

    fun part2(input: List<String>): Int {
        return input.size
    }

    val day = 10
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 48384)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input))
    check(part2(input))
}
