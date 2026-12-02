import kotlin.io.path.Path

enum class Color(val code: String, val index: Int) {
    RED("r", 0),
    ORANGE("o", 1),
    YELLOW("y", 2),
    GREEN("g", 3),
    BLUE("b", 4),
    VIOLET("v", 5);

    companion object {
        fun fromCode(code: String): Color =
            entries.first { it.code == code }

        fun fromCode(c: Char) = fromCode(c.toString())
    }
}

data class StepSum(val pos: Int, val total: Int)

fun main() {

    fun distance(from: Color, to: Color): Int {
        val step = (to.index - from.index + 6) % 6
        return if (step == 0) 6 else step
    }

    fun part1(input: List<String>): Int {
        return input[0].map { Color.fromCode(it) }
            .map { it.index }
            .fold(StepSum(0, 0)) { acc, target ->
                val (pos, total) = acc
                var step = (target - pos + 6) % 6
                if (step == 0) {
                    step = 6
                }
                StepSum(target, total + step)
            }.total
    }


    fun part2(input: List<String>): Int {
        val remaining: MutableMap<Color, Int> = input[0]
            .map { Color.fromCode(it) }
            .groupingBy { it }
            .eachCount()
            .toMutableMap()

        val numberOfMoves = remaining.values.sum()

        var position = Color.RED
        var totalDistance = 0

        repeat(numberOfMoves) {
            val best: Color = remaining
                .filter { (_, count) -> count > 0 }
                .keys
                .maxBy { color -> distance(position, color) }

            remaining[best] = remaining[best]!! - 1

            totalDistance += distance(position, best)
            position = best
        }

        return totalDistance
    }

    val day = 2
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 11)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 3568)

    check(part2(listOf("rybryb")), 32)
    check(part2(listOf("vrvbvg")), 33)
    check(part2(listOf("groovyyoyo")), 55)
    check(part2(listOf("roygbvroygbvroygbv")), 103)

    check(part2(input), 5845)
}
