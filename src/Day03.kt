import kotlin.io.path.Path

typealias Map2D<T> = Array<Array<T>>


private fun readMap(path: java.nio.file.Path): Map2D<Char> =
    readInput(path).map { it.toCharArray().toTypedArray() }.toTypedArray()

val <T> Map2D<T>.width: Int
    get() = maxOfOrNull { it.size } ?: 0

val <T> Map2D<T>.height: Int
    get() = size

operator fun <T> Map2D<T>.get(x: Int, y: Int): T? = getOrNull(y)?.getOrNull(x)

fun main() {
    fun part1(map: Map2D<Char>): Int {
        var squares = 0
        for (top in 0 until map.height) {
            for (left in 0 until map.width) {
                if (map[left, top] != '#') continue

                val maxSide = minOf(map.height - 1 - top, map.width - 1 - left)
                for (side in 1..maxSide) {
                    val right = left + side
                    if (map[right, top] != '#') continue

                    val bottom = top + side
                    if (map[left, bottom] == '#' && map[right, bottom] == '#') {
                        squares++
                    }
                }
            }
        }
        return squares
    }

    fun part2(map: Map2D<Char>): Int {
        val trees = buildList {
            for (y in 0 until map.height) {
                for (x in 0 until map.width) {
                    if (map[x, y] == '#') add(x to y)
                }
            }
        }

        /*
     ..X....  A=
B=   .......   dx=4
dx=2  ......A  dy=2
dy=4 .......
     B......
     .......
     ....#..
         */

        var squares = 0
        for ([x, y] in trees) {
            for ([rightX, rightY] in trees) {
                val dx = rightX - x
                val dy = rightY - y
                if (dx <= 0 || dy < 0) continue

                if (map[x - dy, y + dx] == '#' && map[rightX - dy, rightY + dx] == '#') {
                    squares++
                }
            }
        }
        return squares
    }

    val day = 3
    val testInput = readMap(Path("input/2026/$day.example.txt"))
    check(part1(testInput), 5)

    val input = readMap(Path("input/2026/$day.txt"))
    check(part1(input), 316)
    check(part2(input), 1273)
}
