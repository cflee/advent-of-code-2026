import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun part1(input: List<String>): Long {
    var count = 0L
    for (line in input) {
        lenLoop@
        for (len in 1..line.length) {
            for (start in 0..<len) {
                var seen = ' '
                for (i in start..<line.length step len) {
                    if (line[i] != '?') {
                        if (seen == ' ') {
                            seen = line[i]
                        } else if (seen != line[i]) {
                            continue@lenLoop
                        }
                    }
                }
            }
            count += len
            break
        }
    }
    return count
}

fun part2(input: List<String>): Long {
    val sb = StringBuilder()
    input.forEach { sb.append(it) }
    val line = sb.toString()
    lenLoop@
    for (len in 1..line.length) {
        for (start in 0..<len) {
            var seen = ' '
            for (i in start..<line.length step len) {
                if (line[i] != '?') {
                    if (seen == ' ') {
                        seen = line[i]
                    } else if (seen != line[i]) {
                        continue@lenLoop
                    }
                }
            }
        }
        return len.toLong()
    }
    return -1L
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

println(part1(testInput))
println(part2(actualInput))
