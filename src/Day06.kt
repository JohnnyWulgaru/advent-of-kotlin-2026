import kotlin.io.path.Path

data class Node(
    val id: Int,
    val conn: MutableList<Node> = mutableListOf<Node>()
) {
    // override so we are not getting an overflow
    override fun toString(): String =
        "[$id] -> ${conn.joinToString(",") { it.id.toString() }}"
}

fun main() {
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

    fun part1(input: List<String>): Int {
        val nodes = parseNodes(input)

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

        val corners = nodes.values.filter { node ->
            // distinct in case there are multiple connections in the input file
            node.conn.distinctBy {
                it.id
            }.size == 2
        }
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

    fun part2(input: List<String>): Int {
        return input.size
    }

    val day = 6
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 6)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input), 1657)
    check(part2(input))
}
