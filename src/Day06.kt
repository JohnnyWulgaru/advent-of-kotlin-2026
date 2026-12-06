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

        // find the four corners
        val corners = nodes.filter { [_, n] ->
            n.conn.size == 2
        }

        print(corners)
        return input.size
    }

    fun part2(input: List<String>): Int {
        return input.size
    }

    val day = 6
    val testInput = readInput(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 6)

    val input = readInput(Path("input/2026/$day.txt"))
    check(part1(input))
    check(part2(input))
}
