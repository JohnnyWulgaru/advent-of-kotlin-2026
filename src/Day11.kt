import kotlin.io.path.Path

enum class Operation(val key: Char) {
    ADD('+'),
    SUB('-'),

    NONE(' '),
    LE('<'),
    GE('>'),
}

data class Instruction(val op: Operation, val first: Int?, val second: Int?, val check: Operation, val checkValue: Int)

private val instructionPattern = Regex(
    """acc\s*=\s*(acc|-?\d+)\s*([+-])\s*(acc|-?\d+)(?:\s+if\s+acc\s*([<>])\s*(-?\d+))?"""
)

fun parseInstructions(input: List<String>): List<Instruction> = input.mapIndexedNotNull { index, line ->
    if (line.isBlank()) return@mapIndexedNotNull null

    val match = instructionPattern.matchEntire(line.trim())
        ?: error("Invalid instruction on line ${index + 1}: $line")
    val (firstToken, opToken, secondToken, checkToken, checkValueToken) = match.destructured

    fun parseOperand(token: String): Int? =
        if (token == "acc") null else token.toIntOrNull() ?: error("Invalid operand on line ${index + 1}: $line")

    val first = parseOperand(firstToken)
    val second = parseOperand(secondToken)

    Instruction(
        op = when (opToken) {
            "+" -> Operation.ADD
            "-" -> Operation.SUB
            else -> error("Invalid operation on line ${index + 1}: $line")
        },
        first = first,
        second = second,
        check = when (checkToken) {
            "" -> Operation.NONE
            "<" -> Operation.LE
            ">" -> Operation.GE
            else -> error("Invalid comparison on line ${index + 1}: $line")
        },
        checkValue = if (checkToken.isEmpty()) 0 else checkValueToken.toIntOrNull()
            ?: error("Invalid comparison value on line ${index + 1}: $line")
    )
}

class Computer(val instructions: List<Instruction>, var acc: Long) {
    var index = 0

    private fun step(i: Instruction) {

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

fun main() {
    fun part1(input: List<String>): Long {
        val instructions = parseInstructions(input)
        val computer = Computer(instructions, 2026)
        println(computer)
        return input.size.toLong()
    }

    fun part2(input: List<String>): Long {
        return input.size.toLong()
    }

    val day = 11
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 3545)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input))
    check(part2(input))
}
