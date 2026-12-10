import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun parseInput(lines: List<String>): Triple<String, Int, Int> {
    return Triple(
        lines[0].split(" ")[1],
        lines[1].split(" ")[2].toInt(),
        lines[2].split(" ")[2].toInt()
    )
}

fun part1(input: List<String>): String {
    // start is 1-indexed
    val (seed, start, len) = parseInput(input)
    val sb = StringBuilder()
    sb.append(seed)
    var step = 1
    while (sb.length < start + len - 1) {
        val offset = step
        val len = step
        for (i in (offset + len - 1 - 1) downTo (offset - 1)) {
            sb.append(sb.get(i))
        }
        step++
    }
    return sb.substring(start - 1, start - 1 + len)
}

fun part2(input: List<String>): String {
    return ""
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

// println(part2(actualInput))
