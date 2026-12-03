import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun part1(input: List<String>): Long {
    val rows = Array(input.size) { TreeSet<Int>() }
    val cols = Array(input[0].length) { TreeSet<Int>() }
    for (r in input.indices) {
        for (c in input[r].indices) {
            if (input[r][c] == '#') {
                rows[r].add(c)
                cols[c].add(r)
            }
        }
    }
    var count = 0L
    // for all trees
    for (r1 in rows.indices) {
        for (c1 in rows[r1]) {
            // find all trees to the right
            var c2 = rows[r1].higher(c1)
            while (c2 != null) {
                val w = c2 - c1
                if (cols[c1].contains(r1 + w) && cols[c2].contains(r1 + w)) {
                    count++
                }
                c2 = rows[r1].higher(c2)
            }
        }
    }
    return count
}

data class Point(val x: Int, val y: Int) {
    operator fun plus(o: Point) = Point(x + o.x, y + o.y)
    operator fun minus(o: Point) = Point(x - o.x, y - o.y)
    fun rotated() = Point(-y, x)
}
fun part2(input: List<String>): Long {
    val trees = mutableSetOf<Point>()
    for (r in input.indices) {
        for (c in input[r].indices) {
            if (input[r][c] == '#') {
                trees.add(Point(x = r, y = c))
            }
        }
    }
    var count = 0L
    for (tree1 in trees) {
        for (tree2 in trees) {
            if (tree2.x < tree1.x || tree2.y <= tree1.y) continue
            val diff2 = (tree2 - tree1).rotated()
            val tree3 = tree2 + diff2
            if (trees.contains(tree3)) {
                val diff3 = diff2.rotated()
                val tree4 = tree3 + diff3
                if (trees.contains(tree4)) {
                    count++
                }
            }
        }
    }
    return count
}

val actualInput = readInput("actual")

println(part1(actualInput))

println(part2(actualInput))
