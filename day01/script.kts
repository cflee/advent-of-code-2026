import kotlin.io.path.Path
import kotlin.io.path.readLines

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun part1(lines: List<String>): Long {
    val counts = lines.map { it.toInt() }.groupingBy { it }.eachCount()
    return counts.entries.sortedByDescending { it.value }.take(3).map { it.key }.fold (1L) { acc, t -> acc * t }
}

fun part2(lines: List<String>): Long {
    val counts = lines.map { it.toInt() }.groupingBy { it }.eachCount()
    return counts.entries.sortedBy { it.value }.take(3).map { it.key }.fold (1L) { acc, t -> acc * t }
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

println(part2(testInput))
println(part2(actualInput))
