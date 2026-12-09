import kotlin.io.path.Path

private data class PcbPoint(val x: Int, val y: Int) {
    fun move(direction: PcbDirection) = PcbPoint(x + direction.dx, y + direction.dy)
}

private enum class PcbDirection(val dx: Int, val dy: Int) {
    Up(0, 1), Down(0, -1), Left(-1, 0), Right(1, 0);

    val opposite: PcbDirection
        get() = when (this) {
            Up -> Down
            Down -> Up
            Left -> Right
            Right -> Left
        }
}

private enum class Trace(val connections: Set<PcbDirection>, val basePrintTime: Int) {
    Obstruction(emptySet(), 0),
    Damaged(PcbDirection.entries.toSet(), 0),
    Vertical(setOf(PcbDirection.Down, PcbDirection.Up), 2),
    Horizontal(setOf(PcbDirection.Left, PcbDirection.Right), 3),
    CornerDR(setOf(PcbDirection.Down, PcbDirection.Right), 5),
    CornerDL(setOf(PcbDirection.Down, PcbDirection.Left), 7),
    CornerUR(setOf(PcbDirection.Up, PcbDirection.Right), 11),
    CornerUL(setOf(PcbDirection.Up, PcbDirection.Left), 13),
}

private class TraceGrid(rows: List<String>) {
    val height = rows.size
    val width = rows.first().length

    private val cells: Array<Array<Trace>> = Array(height) { y ->
        val row = rows[height - 1 - y]
        require(row.length == width) { "Ragged input." }
        Array(width) { x ->
            when (row[x]) {
                '#' -> Trace.Obstruction
                '.' -> Trace.Damaged
                '|' -> Trace.Vertical
                '-' -> Trace.Horizontal
                'F' -> Trace.CornerDR
                '7' -> Trace.CornerDL
                'L' -> Trace.CornerUR
                'J' -> Trace.CornerUL
                else -> error("Invalid input.")
            }
        }
    }

    operator fun contains(p: PcbPoint) = p.x in 0 until width && p.y in 0 until height
    operator fun get(p: PcbPoint): Trace = cells[p.y][p.x]
    operator fun set(p: PcbPoint, value: Trace) { cells[p.y][p.x] = value }
    fun getOrNull(p: PcbPoint): Trace? = if (p in this) get(p) else null

    fun points(): Sequence<Pair<PcbPoint, Trace>> = sequence {
        for (y in height - 1 downTo 0) for (x in 0 until width) {
            val p = PcbPoint(x, y)
            yield(p to get(p))
        }
    }
}

private class CircuitBoard(private val traces: TraceGrid) {

    private val parent = mutableMapOf<PcbPoint, PcbPoint>()

    private fun find(p: PcbPoint): PcbPoint {
        val up = parent.getOrPut(p) { p }
        if (up == p) return p
        return find(up).also { parent[p] = it }
    }

    private fun union(a: PcbPoint, b: PcbPoint) {
        val rootA = find(a)
        val rootB = find(b)
        if (rootA != rootB) parent[rootA] = rootB
    }

    init {
        traces.points()
            .filter { it.second.connections.size == 2 }
            .forEach { connect(it.first) }

        require(parent.isNotEmpty()) { "fail - no solution?" }
    }

    fun printCost(): Long = traces.points().sumOf { [loc, value] ->
        value.basePrintTime * (traces.height - loc.y + loc.x * 1000L)
    }

    private fun update(point: PcbPoint, value: Trace) {
        kotlin.check(value.connections.size == 2) { "fail" }
        traces[point] = value

        connect(point)
    }

    private fun connect(point: PcbPoint) {
        find(point)
        traces[point].connections
            .map(point::move)
            .filter { it in traces && traces[it].connections.size == 2 }
            .forEach { union(point, it) }
    }

    private fun neighbourConnections(point: PcbPoint, forced: Boolean): Set<PcbDirection> =
        PcbDirection.entries
            .filter { direction ->
                traces.getOrNull(point.move(direction)).let { neighbor ->
                    neighbor != null &&
                            (!forced || neighbor.connections.size == 2) &&
                            direction.opposite in neighbor.connections
                }
            }
            .toSet()
            .apply {
                kotlin.check(!forced || size <= 2) { "only two neighbors" }
                kotlin.check(forced || size >= 2) { "only two neighbors" }
            }

    fun deduce(singleLoop: Boolean) {
        fun forcedDirections(point: PcbPoint): Set<PcbDirection>? {
            // Check if no choice because environment (walls, edges, blocked traces).
            val available = neighbourConnections(point, false)
            if (available.size == 2) return available

            // Check if no choice because previous open connections.
            val forced = neighbourConnections(point, true)
            if (forced.size == 2) return forced

            if (!singleLoop || forced.size != 1) return null

            val input = forced.single()
            val candidates = available - input

            val possible = candidates.filter { direction ->
                val next = point.move(direction)
                val forcedOfNext = neighbourConnections(next, true)
                if (forcedOfNext.isEmpty()) return@filter true
                if (forcedOfNext.size == 2) return@filter false

                find(point.move(input)) != find(next.move(forcedOfNext.single()))
            }

            return if (possible.size == 1) setOf(possible.single(), input)
            else null
        }

        val deductions = Trace.entries.filter { it.connections.size == 2 }.associateBy { it.connections }
        var modified: Boolean

        do {
            modified = false

            traces.points()
                .filter { it.second == Trace.Damaged }
                .map { it.first }
                .toList()
                .forEach { cell ->
                    forcedDirections(cell)?.let { forced ->
                        update(cell, deductions.getValue(forced))
                        modified = true
                    }
                }
        } while (modified)

        if (singleLoop) {
            kotlin.check(traces.points().none { it.second == Trace.Damaged }) { "fail" }
            kotlin.check(traces.points().filter { it.second.connections.size == 2 }.map { find(it.first) }.distinct().count() == 1) { "fail - loop" }
        }
    }
}

fun main() {
    fun part1(input: List<String>): Long = CircuitBoard(TraceGrid(input)).apply { deduce(singleLoop = false) }.printCost()
    fun part2(input: List<String>): Long = CircuitBoard(TraceGrid(input)).apply { deduce(singleLoop = true) }.printCost()

    val day = 9
    //val testInput = readInput(Path("input/2026/$day.example.txt"))
    //check(part1(testInput), 290521L)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 7959231106L)
    check(part2(input), 8791130001L)
}
