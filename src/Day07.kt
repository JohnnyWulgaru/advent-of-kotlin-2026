import kotlin.io.path.Path

sealed class LocationOperation {
    abstract val name: String
    abstract var resolvedX: Int?
    abstract var resolvedY: Int?

    data class At(
        override val name: String,
        val x: Int,
        val y: Int,
        override var resolvedX: Int? = null,
        override var resolvedY: Int? = null
    ) : LocationOperation()

    data class From(
        override val name: String,
        val dx: Int,
        val dy: Int,
        val origin: String,
        override var resolvedX: Int? = null,
        override var resolvedY: Int? = null
    ) : LocationOperation()

    data class Between(
        override val name: String,
        val first: String,
        val second: String,
        override var resolvedX: Int? = null,
        override var resolvedY: Int? = null
    ) : LocationOperation()
}

private val atPattern = Regex("""(\S+) is at ([+-]?\d+),([+-]?\d+)""")
private val fromPattern = Regex("""(\S+) is ([+-]?\d+),([+-]?\d+) from (\S+)""")
private val betweenPattern = Regex("""(\S+) is between (\S+) and (\S+)""")



fun main() {
    fun parseLocationOperations(input: List<String>): Map<String, LocationOperation> = input.mapIndexed { index, line ->
        atPattern.matchEntire(line)?.destructured?.let { [name, x, y] ->
            LocationOperation.At(name, x.toInt(), y.toInt())
        } ?: fromPattern.matchEntire(line)?.destructured?.let { [name, dx, dy, origin] ->
            LocationOperation.From(name, dx.toInt(), dy.toInt(), origin)
        } ?: betweenPattern.matchEntire(line)?.destructured?.let { [name, first, second] ->
            LocationOperation.Between(name, first, second)
        } ?: throw IllegalArgumentException("Invalid location operation on line ${index + 1}: $line")
    }.associateBy(LocationOperation::name)

    fun resolveLocations(operations: Map<String,LocationOperation>) {
        do {
            var resolvedSomething = false

            for([_, operation] in operations) {
                if (operation.resolvedX != null && operation.resolvedY != null) continue;

                when(operation) {
                    is LocationOperation.At -> {
                        operation.resolvedX = operation.x
                        operation.resolvedY = operation.y
                        resolvedSomething = true
                    }
                    is LocationOperation.Between -> {
                        val first = operations[operation.first]
                        val second = operations[operation.second]

                        if(first?.resolvedX != null && first.resolvedY != null &&
                            second?.resolvedX != null && second.resolvedY != null) {

                            val maxX = maxOf(first.resolvedX!!, second.resolvedX!!)
                            val minX = minOf(first.resolvedX!!, second.resolvedX!!)
                            val maxY = maxOf(first.resolvedY!!, second.resolvedY!!)
                            val minY = minOf(first.resolvedY!!, second.resolvedY!!)


                            operation.resolvedX = minX + ((maxX - minX) / 2)
                            operation.resolvedY = minY + ((maxY - minY) / 2)
                            resolvedSomething = true
                        }
                    }
                    is LocationOperation.From -> {
                        val offset = operations[operation.origin]
                        if (offset?.resolvedX != null && offset.resolvedY != null) {
                            operation.resolvedX = offset.resolvedX!! + operation.dx
                            operation.resolvedY = offset.resolvedY!! + operation.dy
                            resolvedSomething = true
                        }
                    }
                }
            }

        } while(resolvedSomething)
    }

    fun part1(input: List<String>): Pair<Int, Int> {
        val operations = parseLocationOperations(input)
        resolveLocations(operations)
        return operations["SHOVEL"]!!.resolvedX!! to operations["SHOVEL"]!!.resolvedY!!
    }

    fun part2(input: List<String>): Pair<Int, Int> {
        val operations = parseLocationOperations(input)
        resolveLocations(operations)

        // in my input X is referenced in a from operation - find it
        var cur = operations["RKBB"]
        val stack = mutableListOf(cur)

        do {
            if(cur!!.resolvedX != null && cur.resolvedY != null) {
                break
            }
        } while(true)

        return 0 to 0
    }

    val day = 7
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 10185 to 13797)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 14478 to 11722)
    check(part2(input))
}
