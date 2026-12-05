import com.github.michaelbull.itertools.permutationsWithReplacement
import java.math.BigInteger
import kotlin.io.path.Path

sealed interface MicrowaveOperation {
    data class Num(val x: Int) : MicrowaveOperation
    data class Multiply(val x: Int) : MicrowaveOperation
    data class Divides(val x: Int) : MicrowaveOperation
    data object Backspace : MicrowaveOperation
    data object Oct : MicrowaveOperation
    data class Replace(val x: Int, val y: Int) : MicrowaveOperation
}

fun parseMicrowaveOperations(line: String): List<MicrowaveOperation> {
    if (line.isBlank()) return emptyList()

    return line.trim().split(Regex("\\s+")).map { button ->
        require(button.startsWith("[") && button.endsWith("]")) {
            "Expected a bracketed button label, got '$button'"
        }
        val label = button.substring(1, button.lastIndex)
        when {
            label == "bksp" -> MicrowaveOperation.Backspace
            label == "oct" -> MicrowaveOperation.Oct
            label.startsWith("*") -> MicrowaveOperation.Multiply(label.drop(1).toInt())
            label.startsWith("/") -> MicrowaveOperation.Divides(label.drop(1).toInt())
            "->" in label -> {
                val [from, to] = label.split("->", limit = 2)
                MicrowaveOperation.Replace(from.toInt(), to.toInt())
            }
            else -> MicrowaveOperation.Num(label.toInt())
        }
    }
}

class Microwave(private val maxDigits: Int = Int.MAX_VALUE) {
    var display = "0"

    fun reset() {
        display = "0"
    }

    fun doOperations(op: List<MicrowaveOperation>) = op.forEach { doOperation(it) }

    fun doOperation(op: MicrowaveOperation) {
        val previousDisplay = display
        when (op) {
            is MicrowaveOperation.Num -> buttonNum(op.x)
            is MicrowaveOperation.Multiply -> buttonMultiply(op.x)
            is MicrowaveOperation.Divides -> buttonDivide(op.x)
            is MicrowaveOperation.Replace -> buttonReplace(op.x, op.y)
            MicrowaveOperation.Oct -> buttonOct()
            MicrowaveOperation.Backspace -> buttonBackspace()
        }
        if (display.removePrefix("-").length > maxDigits) {
            display = previousDisplay
        }
    }

    private fun buttonNum(number: Int) {
        display = if (display == "0") number.toString() else display + number
    }

    private fun buttonMultiply(multiplier: Int) {
        display = (display.toBigInteger() * multiplier.toBigInteger()).toString()
    }

    private fun buttonDivide(divisor: Int) {
        val [quotient, remainder] = display.toBigInteger().divideAndRemainder(divisor.toBigInteger())
        val roundDown = remainder.signum() != 0 && remainder.signum() != divisor.compareTo(0)
        display = (if (roundDown) quotient - BigInteger.ONE else quotient).toString()
    }

    private fun buttonReplace(from: Int, to: Int) {
        display = display.replace(from.toString(), to.toString())
    }

    private fun buttonOct() {
        display = display.toBigInteger().toString(8)
    }

    private fun buttonBackspace() {
        display = display.dropLast(1).let { if (it.isEmpty() || it == "-") "0" else it }
    }
}

fun main() {
    fun part1(input: List<String>): Int {
        val buttons = parseMicrowaveOperations(input.first())
        val microwave = Microwave()

        return (1..3).asSequence()
            .flatMap { presses -> buttons.permutationsWithReplacement(presses) }
            .map { operations ->
                microwave.reset()
                microwave.doOperations(operations)
                microwave.display.toInt()
            }
            .distinct()
            .sum()
    }

    fun part2(input: List<String>): Int {
        val buttons = parseMicrowaveOperations(input.first())
        val microwave = Microwave(maxDigits = 4)
        val seen = mutableSetOf(microwave.display)
        val pending = ArrayDeque(seen)

        while (pending.isNotEmpty()) {
            val display = pending.removeFirst()
            for (button in buttons) {
                microwave.display = display
                microwave.doOperation(button)
                if (seen.add(microwave.display)) {
                    pending.addLast(microwave.display)
                }
            }
        }

        return seen.asSequence().map(String::toInt).distinct().sum()
    }

    val day = 5
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 4268)
    check(part2(testInput), 35332647)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 20445)
    check(part2(input), 40091834)
}
