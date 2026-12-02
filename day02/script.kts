import kotlin.io.path.Path
import kotlin.io.path.readLines

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

val waypoints = "roygbv"
fun waypointIdx(ch: Char): Int = waypoints.indexOf(ch)

fun part1(program: String): Long {
    var cur = 0L
    program.forEach { move ->
        val dstIdx = waypointIdx(move)
        val curIdx = ((cur + 1) % 6).toInt()
        cur = cur + 1 + (dstIdx - curIdx).mod(6)
    }
    return cur
}

fun part2(program: String): Long {
    val counts = IntArray(6)
    program.forEach { counts[waypointIdx(it)]++ }
    var cur = 0L
    repeat(program.length) {
        val curIdx = ((cur + 1) % 6).toInt()
        var dstIdx = (cur % 6).toInt()
        while (counts[dstIdx] == 0) {
            dstIdx = (dstIdx - 1).mod(6)
        }
        counts[dstIdx]--
        cur = cur + 1 + (dstIdx - curIdx).mod(6)
    }
    return cur
}

val actualInput = readInput("actual")

println(part1(actualInput[0]))

println(part2(actualInput[0]))
