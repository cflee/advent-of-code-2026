import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun parseInput(lines: List<String>): List<List<String>> {
    val regions = mutableListOf<List<String>>()
    var region = mutableListOf<String>()
    lines.forEach { line ->
        if (line == "") {
            regions.add(region)
            region = mutableListOf()
        } else {
            region.add(line)
        }
    }
    regions.add(region)
    return regions
}

data class Point(val r: Int, val c: Int) {
    operator fun plus(o: Point) = Point(o.r + r, o.c + c)
}
val dirs = arrayOf(Point(0, 1), Point(0, -1), Point(1, 0), Point(-1, 0))

fun part1(input: List<String>): Long {
    val regions = parseInput(input)
    var total = 1L
    for (region in regions) {
        val robots = mutableListOf<Point>()
        for (r in 0..<region.size) {
            for (c in region[r].indices) {
                if (region[r][c] == '@') {
                    robots.add(Point(r, c))
                }
            }
        }
        fun inRegion(p: Point) = p.r in 0..<region.size && p.c in 0..<region[p.r].length
        var regionSum = 0L
        for (robot in robots) {
            val queue = ArrayDeque<Pair<Point, Int>>()
            val queued = mutableSetOf<Point>()
            queue.add(robot to 0)
            queued.add(robot)
            while (queue.isNotEmpty()) {
                val (cur, curDist) = queue.removeFirst()
                if (region[cur.r][cur.c] == 'S') {
                    regionSum += curDist
                    break
                }
                for (dir in dirs) {
                    val other = cur + dir
                    if (inRegion(other) && region[other.r][other.c] != '#' && !queued.contains(other)) {
                        queue.add(other to curDist + 1)
                        queued.add(other)
                    }
                }
            }
        }
        total *= regionSum
    }
    return total
}

fun part2(input: List<String>): Long {
    return 0L
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

//println(part2(actualInput))
