import javax.xml.stream.Location
import org.apache.commons.math3.linear.Array2DRowRealMatrix
import org.apache.commons.math3.linear.ArrayRealVector
import org.apache.commons.math3.linear.SingularValueDecomposition
import kotlin.math.abs
import kotlin.math.roundToInt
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
    fun parseLocationOperations(input: List<String>): List<LocationOperation> = input.mapIndexed { index, line ->
        atPattern.matchEntire(line)?.destructured?.let { [name, x, y] ->
            LocationOperation.At(name, x.toInt(), y.toInt())
        } ?: fromPattern.matchEntire(line)?.destructured?.let { [name, dx, dy, origin] ->
            LocationOperation.From(name, dx.toInt(), dy.toInt(), origin)
        } ?: betweenPattern.matchEntire(line)?.destructured?.let { [name, first, second] ->
            LocationOperation.Between(name, first, second)
        } ?: throw IllegalArgumentException("Invalid location operation on line ${index + 1}: $line")
    }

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
        val operations = parseLocationOperations(input).associateBy(LocationOperation::name)
        resolveLocations(operations)
        return operations["SHOVEL"]!!.resolvedX!! to operations["SHOVEL"]!!.resolvedY!!
    }

    fun linearSolver(target: String, operations: List<LocationOperation>): Pair<Int, Int> {
        val columns = operations
            .flatMap { op ->
                when (op) {
                    is LocationOperation.At -> listOf(op.name)
                    is LocationOperation.From -> listOf(op.name, op.origin)
                    is LocationOperation.Between -> listOf(op.name, op.first, op.second)
                }
            }
            .distinct()
            .withIndex()
            .associate { [index, name] -> name to index }

        val a = Array2DRowRealMatrix(operations.size, columns.size)
        val bx = DoubleArray(operations.size)
        val by = DoubleArray(operations.size)

        operations.forEachIndexed { row, op ->
            when (op) {
                is LocationOperation.At -> {                 //  A = (x, y)
                    a.addToEntry(row, columns.getValue(op.name), 1.0)
                    bx[row] = op.x.toDouble(); by[row] = op.y.toDouble()
                }
                is LocationOperation.From -> {               //  A - B = (dx, dy)
                    a.addToEntry(row, columns.getValue(op.name), 1.0)
                    a.addToEntry(row, columns.getValue(op.origin), -1.0)
                    bx[row] = op.dx.toDouble(); by[row] = op.dy.toDouble()
                }
                is LocationOperation.Between -> {            //  2A - B - C = 0
                    a.addToEntry(row, columns.getValue(op.name), 2.0)
                    a.addToEntry(row, columns.getValue(op.first), -1.0)
                    a.addToEntry(row, columns.getValue(op.second), -1.0)
                }
            }
        }

        val svd = SingularValueDecomposition(a)
        val targetColumn = columns.getValue(target)

        val solver = svd.solver
        val x = solver.solve(ArrayRealVector(bx, false)).getEntry(targetColumn)
        val y = solver.solve(ArrayRealVector(by, false)).getEntry(targetColumn)

        return x.roundToInt() to y.roundToInt()
    }

    fun part2(input: List<String>): Pair<Int, Int> =
        linearSolver("X", parseLocationOperations(input))

    val day = 7
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 10185 to 13797)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 14478 to 11722)
    check(part2(input), 15654 to 19830)
}
