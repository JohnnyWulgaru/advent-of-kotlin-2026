import kotlin.io.path.Path

fun main() {

    fun counts(input: List<String>) =
        input.groupingBy { it.toInt() }
            .eachCountTo(HashMap())

    fun part1(input: List<String>): Int {
        val top3 = counts(input).entries
            .sortedByDescending { it.value }
            .take(3)
        return top3.fold(1) { acc, i -> acc * i.key }
    }

    fun part2(input: List<String>): Int {
        val bottom3 = counts(input).entries
            .sortedByDescending { it.value }
            .takeLast(3)
        return bottom3.fold(1) { acc, i -> acc * i.key }
    }

    val day = 1
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 186276)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 36376469)
    check(part2(input), 284762202)
}
