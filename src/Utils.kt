import java.math.BigInteger
import java.security.MessageDigest
import kotlin.io.path.Path
import kotlin.io.path.readText

/**
 * Reads lines from the given input txt file.
 */
fun readInput(name: String) = readInput(Path("src/$name.txt"))

fun readInput(path: java.nio.file.Path) = path.readText().trim().lines()

/**
 * Converts string to md5 hash.
 */
fun String.md5() = BigInteger(1, MessageDigest.getInstance("MD5").digest(toByteArray()))
    .toString(16)
    .padStart(32, '0')

/**
 * The cleaner shorthand for printing output.
 */
fun Any?.println() = println(this)

fun <T : Any> check(result: T, expectedResult: T? = null) {
    if (expectedResult == null) {
        println("$result (no check)")
    } else {
        println("Result: $result")
        kotlin.check(result == expectedResult) { "Expected $expectedResult, got $result" }
    }
}
