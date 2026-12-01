import kotlin.io.path.Path

fun main() {
    fun part1(input: List<String>): Int {
        return input.size
    }

    fun part2(input: List<String>): Int {
        return input.size
    }

    val day = 10
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput))

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input))
    check(part2(input))
}
