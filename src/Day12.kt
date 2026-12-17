import java.util.PriorityQueue
import kotlin.io.path.Path

private enum class Door(val delta: Pos) {
    North(Pos(0, -1)), South(Pos(0, 1)), West(Pos(-1, 0)), East(Pos(1, 0));
    val opposite: Door get() = entries[ordinal xor 1]
}

// length of the shortest path between two doors of a room, counted in mundane tiles
private typealias DoorDistances = Map<Set<Door>, Long>

private class RoomGrid(private val rows: List<String>) {
    val width = rows.first().length
    val height = rows.size

    operator fun contains(p: Pos) = p.y in 0 until height && p.x in 0 until width
    operator fun get(p: Pos): Char = rows[p.y][p.x]

    // the doors are in the middle of each side
    fun doorPos(door: Door): Pos = when (door) {
        Door.North -> Pos(width / 2, 0)
        Door.South -> Pos(width / 2, height - 1)
        Door.West -> Pos(0, height / 2)
        Door.East -> Pos(width - 1, height / 2)
    }
}

private data class Room(val recursive: RoomGrid, val mundane: RoomGrid)

// standing in the room at pos, after entering through the given door
private data class RoomState(val pos: Pos, val entered: Door)

// BFS on the tiles
private fun RoomGrid.mundaneDistances(): DoorDistances = buildMap {
    for (start in Door.entries) {
        val startPos = doorPos(start)
        val dist = mutableMapOf(startPos to 1L)
        val queue = ArrayDeque(listOf(startPos))

        while (queue.isNotEmpty()) {
            val cur = queue.removeFirst()
            for (door in Door.entries) {
                val next = cur + door.delta
                if (next in this@mundaneDistances && this@mundaneDistances[next] != '#' && next !in dist) {
                    dist[next] = dist.getValue(cur) + 1
                    queue.addLast(next)
                }
            }
        }

        for (end in Door.entries) {
            if (end != start) dist[doorPos(end)]?.let { put(setOf(start, end), it) }
        }
    }
}

// Dijkstra on the rooms, crossing a room costs whatever it costs one level further down
private fun RoomGrid.recursiveDistances(inner: Map<Char, DoorDistances>): DoorDistances = buildMap {
    for (start in Door.entries) {
        val startState = RoomState(doorPos(start), start)
        val dist = mutableMapOf(startState to 0L)
        val queue = PriorityQueue<Pair<Long, RoomState>>(compareBy { it.first })
        queue.add(0L to startState)

        while (queue.isNotEmpty()) {
            val [d, cur] = queue.remove()
            // outside the grid: we left through some door
            if (d != dist[cur] || cur.pos !in this@recursiveDistances) continue

            val crossings = inner.getValue(this@recursiveDistances[cur.pos])
            for (exit in Door.entries) {
                val cost = crossings[setOf(cur.entered, exit)] ?: continue
                val next = RoomState(cur.pos + exit.delta, exit.opposite)
                if (d + cost < (dist[next] ?: Long.MAX_VALUE)) {
                    dist[next] = d + cost
                    queue.add(d + cost to next)
                }
            }
        }

        for (end in Door.entries) {
            val endState = RoomState(doorPos(end) + end.delta, end.opposite)
            if (end != start) dist[endState]?.let { put(setOf(start, end), it) }
        }
    }
}

fun main() {
    fun parseInput(input: List<String>): Map<Char, Room> =
        input.joinToString("\n")
            .split("Room")
            .filter { it.isNotBlank() }
            .associate { room ->
                val [name, recursive, mundane] = room.split("\n\n")
                name.trim()[1] to Room(RoomGrid(recursive.trim().lines()), RoomGrid(mundane.trim().lines()))
            }

    fun part1(input: List<String>): Long {
        val rooms = parseInput(input)
        val mundane = rooms.mapValues { it.value.mundane.mundaneDistances() }
        val distances = (1..9).fold(mundane) { inner, _ ->
            rooms.mapValues { it.value.recursive.recursiveDistances(inner) }
        }
        // number of steps is one less than the number of tiles
        return distances.getValue('T').getValue(setOf(Door.West, Door.East)) - 1
    }

    fun part2(input: List<String>): Int {
        return input.size
    }

    val day = 12
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput))

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input),992837375367356L)
    check(part2(input))
}
