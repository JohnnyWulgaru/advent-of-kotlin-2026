import kotlin.io.path.Path

data class Node(
    val id: Int,
    val conn: MutableList<Node> = mutableListOf<Node>()
) {
    // override so we are not getting an overflow
    override fun toString(): String =
        "[$id] -> ${conn.joinToString(",") { it.id.toString() }}"
}

private data class Pos(val x: Int, val y: Int) {
    operator fun plus(other: Pos) = Pos(x + other.x, y + other.y)
    operator fun minus(other: Pos) = Pos(x - other.x, y - other.y)

    override fun toString() = "$x,$y"
}

fun main() {

    fun bfs(source: Node): Map<Int, Int> {
        val distances = mutableMapOf(source.id to 0)
        val queue = ArrayDeque<Node>()
        queue.addLast(source)

        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val nextDistance = distances.getValue(node.id) + 1

            for (neighbor in node.conn) {
                if (neighbor.id !in distances) {
                    distances[neighbor.id] = nextDistance
                    queue.addLast(neighbor)
                }
            }
        }
        return distances
    }

    fun parseNodes(input: List<String>): MutableMap<Int, Node> {
        val allNodes = mutableMapOf<Int, Node>()
        for (line in input) {
            val [first, rest] = line.split("-")
            val other = rest.split(",")

            val firstId = first.toInt()
            val otherIds = other.map { it.toInt() }

            // create nodes if not exist
            if (firstId !in allNodes) {
                val n = Node(firstId)
                allNodes[firstId] = n
            }
            for (nid in otherIds) {
                if (nid !in allNodes) {
                    val n = Node(nid)
                    allNodes[nid] = n
                }
            }

            // connect them all
            val firstNode = allNodes[firstId]!!
            firstNode.conn.addAll(otherIds.map { allNodes[it]!! })

            for (nid in otherIds) {
                allNodes[nid]!!.conn.add(firstNode)
            }
        }
        return allNodes
    }

    fun findCorners(nodes: Collection<Node>): List<Node> =
        nodes.filter { node -> node.conn.distinctBy { it.id }.size == 2 }

    fun part1(input: List<String>): Int {
        val nodes = parseNodes(input)
        val corners = findCorners(nodes.values)
        val cornerDistances = corners.map(::bfs)
        var centerId = nodes.keys.first()
        var bestDistance = Int.MAX_VALUE
        // loop through all nodes and find the farthest distance to all corners
        // the node with thes shortest distance to all corners must be the center
        for (nodeId in nodes.keys) {
            var farthestCornerDistance = 0
            for (distancesFromCorner in cornerDistances) {
                val distance = distancesFromCorner.getValue(nodeId)
                if (distance > farthestCornerDistance) {
                    farthestCornerDistance = distance
                }
            }
            if (farthestCornerDistance < bestDistance) {
                bestDistance = farthestCornerDistance
                centerId = nodeId
            }
        }
        return centerId
    }

    fun part2(
        input: List<String>,
        anchors: List<Pos>,
        targetId: Int
    ): Pos {
        /*
       o ------- A
       |         |
       |    c    |
       |         |
       B ------- x
        */
        val nodes = parseNodes(input)
        val corners = findCorners(nodes.values)
        val origin = corners.first() // o
        val fromOrigin = bfs(origin)
        val opposite = corners.maxBy { fromOrigin.getValue(it.id) } // x
        val xCorner = corners.first { it.id != origin.id && it.id != opposite.id } // A | B
        val fromXCorner = bfs(xCorner)
        val width = fromOrigin.getValue(xCorner.id)

        fun gridPos(id: Int): Pos {
            // Distances to (0, 0) and (width, 0) are x + y and width - x + y.
            val distanceFromOrigin = fromOrigin.getValue(id)
            val x = (distanceFromOrigin - fromXCorner.getValue(id) + width) / 2
            return Pos(x, distanceFromOrigin - x)
        }

        // get the positions in the base grid for ids 1 to 3
        val anchorIds = (1..3).map { gridPos(it) }

        // swap axis and flip signs in x and y should give all possible orientation
        // of the net
        for (swapAxes in listOf(false, true)) {
            for (xSign in listOf(1, -1)) {
                for (ySign in listOf(1, -1)) {
                    fun orient(point: Pos): Pos =
                        if (swapAxes) Pos(xSign * point.y, ySign * point.x)
                        else Pos(xSign * point.x, ySign * point.y)

                    // check if the oriented anchor pos all line up
                    // yes get the oriented position of the targetId
                    val offset = anchors[0] - orient(anchorIds[0])
                    val orientedAnchorPos = anchorIds.map { orient(it) }
                    if (orientedAnchorPos[1] + offset == anchors[1] &&
                        orientedAnchorPos[2] + offset == anchors[2]
                    ) {
                        return orient(gridPos(targetId)) + offset
                    }
                }
            }
        }
        error("fubar")
    }

    val day = 6
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 6)
    check(part2(testInput, listOf(Pos(11, 20), Pos(10, 22), Pos(12, 20)), 7), Pos(12, 22))

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 1657)
    check(part2(input, listOf(Pos(47, 30), Pos(29, 59), Pos(56, 35)), 2026), Pos(30, 40))
}
