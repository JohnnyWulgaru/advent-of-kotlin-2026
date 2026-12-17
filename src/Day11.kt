import java.math.BigInteger
import kotlin.io.path.Path

enum class Operation(val key: Char) {
    ADD('+'), SUB('-'),

    NONE(' '), LE('<'), GE('>'),
}

data class Instruction(
    val op: Operation, val first: Long?, val second: Long?, val check: Operation, val checkValue: Long
)

private val instructionPattern = Regex(
    """acc\s*=\s*(acc|-?\d+)\s*([+-])\s*(acc|-?\d+)(?:\s+if\s+acc\s*([<>])\s*(-?\d+))?"""
)

fun parseInstructions(input: List<String>): List<Instruction> = input.mapIndexedNotNull { index, line ->
    if (line.isBlank()) return@mapIndexedNotNull null

    val match = instructionPattern.matchEntire(line.trim()) ?: error("Invalid ${index + 1}: $line")
    val [firstToken, opToken, secondToken, checkToken, checkValueToken] = match.destructured

    fun parseOperand(token: String): Long? =
        if (token == "acc") null else token.toLongOrNull() ?: error("Invalid ${index + 1}: $line")

    val first = parseOperand(firstToken)
    val second = parseOperand(secondToken)

    Instruction(
        op = when (opToken) {
            "+" -> Operation.ADD
            "-" -> Operation.SUB
            else -> error("Invalid ${index + 1}: $line")
        },
        first = first,
        second = second,
        check = when (checkToken) {
            "" -> Operation.NONE
            "<" -> Operation.LE
            ">" -> Operation.GE
            else -> error("Invalid ${index + 1}: $line")
        },
        checkValue = if (checkToken.isEmpty()) 0L else checkValueToken.toLongOrNull()
            ?: error("Invalid ${index + 1}: $line")
    )
}

class Computer(val instructions: List<Instruction>, var acc: Long) {
    var index = 0

    private fun step(i: Instruction) {
        println("step $index")
        // check if instruction applies
        when(i.check) {
            Operation.LE -> if (acc >= i.checkValue) return // inv to abort
            Operation.GE -> if (acc <= i.checkValue) return // inv to abort
            else -> {}
        }

        // run instruction
        val f = i.first ?: acc
        val s = i.second ?: acc
        when (i.op) {
            Operation.ADD -> {
                acc = f + s
            }

            Operation.SUB -> {
                acc = f - s
            }

            else -> {}
        }
    }

    fun run(): Long {
        while (index < instructions.size) {
            val instruction = instructions[index]
            step(instruction)
            index++
        }
        return acc
    }
}

private data class IdRange(val first: BigInteger, val last: BigInteger)

private fun IdRange.intersect(lower: BigInteger? = null, upper: BigInteger? = null): IdRange? {
    val start = lower?.max(first) ?: first
    val end = upper?.min(last) ?: last
    return if (start <= end) IdRange(start, end) else null
}

private fun sortAndCombineRanges(ranges: List<IdRange>): List<IdRange> {
    if (ranges.isEmpty()) return emptyList()

    val sorted = ranges.sortedWith(compareBy<IdRange> { it.first }.thenBy { it.last })
    val merged = mutableListOf<IdRange>()
    var current = sorted.first()
    for (range in sorted.drop(1)) {
        if (range.first <= current.last + BigInteger.ONE) {
            current = IdRange(current.first, current.last.max(range.last))
        } else {
            merged.add(current)
            current = range
        }
    }
    merged.add(current)
    return merged
}

fun countLocations(instructions: List<Instruction>, target: Long = 2026L): Long {
    // Idea: if we run the algorithm in reverse, we can see which ranges of inputs are possible to reach the last target
    // target = 2026
    // then check previous instruction and figure out what inputs are possible there in this case only 2385 -> acc = acc + -359
    // and so on...
    // using BigInteger just in case..

    var ranges = listOf(IdRange(target.toBigInteger(), target.toBigInteger()))
    for (instruction in instructions.asReversed()) {
        val offset = when (instruction.op) {
            Operation.ADD -> when {
                instruction.first == null && instruction.second != null -> instruction.second
                instruction.first != null && instruction.second == null -> instruction.first
                else -> error("Invalid $instruction")
            }
            Operation.SUB -> if (instruction.first != null && instruction.second == null) {
                instruction.first
            } else {
                error("Invalid $instruction")
            }
            else -> error("Invalid ${instruction.op}")
        }.toBigInteger()

        val previous = mutableListOf<IdRange>()
        for (range in ranges) {
            val inverse = if (instruction.op == Operation.ADD) {
                IdRange(range.first - offset, range.last - offset)
            } else {
                IdRange(offset - range.last, offset - range.first)
            }
            when (instruction.check) {
                Operation.NONE -> previous.add(inverse)
                Operation.LE -> {
                    val threshold = instruction.checkValue.toBigInteger()
                    inverse.intersect(upper = threshold - BigInteger.ONE)?.let(previous::add)
                    range.intersect(lower = threshold)?.let(previous::add)
                }
                Operation.GE -> {
                    val threshold = instruction.checkValue.toBigInteger()
                    inverse.intersect(lower = threshold + BigInteger.ONE)?.let(previous::add)
                    range.intersect(upper = threshold)?.let(previous::add)
                }
                Operation.ADD, Operation.SUB -> error("Invalid ${instruction.check}")
            }
        }
        ranges = sortAndCombineRanges(previous)
    }

    return ranges.fold(BigInteger.ZERO) { count, (val first, val last) ->
        count + last - first + BigInteger.ONE
    }.longValueExact()
}

fun main() {
    fun part1(input: List<String>): Long {
        val instructions = parseInstructions(input)
        val computer = Computer(instructions, 2026L)
        return computer.run()
    }

    fun part2(input: List<String>): Long {
        return countLocations(parseInstructions(input))
    }

    val day = 11
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 3545L)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 38347073L)

    check(part2(testInput), 40L)
    check(part2(input), 144549295777798L)
}
