import kotlin.io.path.Path
import kotlin.math.sqrt

data class PasswordSpecs(
    val seed: String,
    val start: Int,
    val len: Int,
)

fun main() {
    fun parseInput(input: List<String>): PasswordSpecs {
        val seed = input[0].split(": ")[1]
        val start = input[1].split(": ")[1].toInt()
        val len = input[2].split(": ")[1].toInt()
        return PasswordSpecs(seed, start, len)
    }
    fun part1(input: List<String>): String {
        val (seed, start, len) = parseInput(input)
        val passwordStart = start - 1
        val passwordEnd = passwordStart + len
        val expanded = StringBuilder(seed)
        var step = 1
        while (expanded.length < passwordEnd) {
            val first = step - 1
            val last = first + step - 1
            for (index in last downTo first) {
                expanded.append(expanded[index])
            }
            step++
        }
        return expanded.substring(passwordStart, passwordEnd)
    }

    fun part2(input: List<String>): String {
        val spec = parseInput(input)
        val seed = spec.seed
        val start = spec.start + 100_000_000_000_000L
        val len = spec.len

        fun insertPosAtStepNum(step: Long): Long = seed.length + step * (step - 1) / 2

        tailrec fun characterAt(index: Long): Char {
            /*
            Write a function that recursively travels back to the seed.
            How to find out where a character at `index` came from recursively.

            Step 6:
            abcde|a|cb|edc|caed|ebcae|
                  ^ ^^ ^^^            vvvvvv
            abcde|a|cb|edc|caed|ebcae|cdebca
                                  ^w     ^q
               0  1  2  3   4     5      6
            How to calculate where the q came from?
            index_q = 24 | 6
            distance_q = 19 | 1
            step_q = 4->6 | 1->2
            offset_q = 4 | 0
            first_q = 3 | 1
            last_q = 10 | 2
            new_index_q = 6 | 1
             */

            // we have arrived at the seed - return the character
            if (index < seed.length) return seed[index.toInt()]

            // how far away from the seed are we
            val distance = index - seed.length

            // estimate a starting position
            var step = sqrt(distance.toDouble()).toLong()

            // find the correct step
            while (index >= insertPosAtStepNum(step + 1)) {
                step++
            }

            // calculate the next character to look up based on the determined step
            val offset = index - insertPosAtStepNum(step)
            val first = step - 1
            val last = first + (step - 1)
            return characterAt(last - offset)
        }

        characterAt(24)

        return (0 until len).joinToString("") { characterAt(start - 1 + it).toString() }
    }

    val day = 8
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), "dceacbed")

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), "dqgcpfcbfqgcbvdq")

    check(part2(testInput), "edebcaac")
    check(part2(input))
}
