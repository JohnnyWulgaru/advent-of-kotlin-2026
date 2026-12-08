import kotlin.io.path.Path

fun main() {
    val colors = listOf('r', 'o', 'y', 'g', 'b', 'v')

    fun shortestCandidate(barcode: String): String {
        lengthLoop@ for (length in 1..maxOf(1, barcode.length)) {
            val candidate = CharArray(length) { '?' }
            for ([index, color] in barcode.withIndex()) {
                if (color == '?') continue
                val slot = index % length
                if (candidate[slot] != '?' && candidate[slot] != color) continue@lengthLoop
                candidate[slot] = color
            }
            return candidate.concatToString().replace('?', colors.first())
        }
        error("No candidate found")
    }

    fun testExampleBarCodes() {
        assert(shortestCandidate("rgbrgbrgbr") == "rgb")
        assert(shortestCandidate("o??v???y") == "ovyvo")
        assert(shortestCandidate("??bg?v??") == "bvbg")
        assert(shortestCandidate("??b?????") == "b")
        assert(shortestCandidate("???") == "b")
        assert(shortestCandidate("?rv") == "vr")
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { shortestCandidate(it).length }
    }

    fun part2(input: List<String>): Int {
        return shortestCandidate(input.joinToString(separator = "")).length
    }

    testExampleBarCodes()

    val day = 4
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 16)
    val part2Example = readInput(Path("input/2026/$day.example2.txt"))
    check(part2(part2Example), 16)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 7862)
    check(part2(input),1749)
}
