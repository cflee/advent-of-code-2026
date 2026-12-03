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

/*
clockwise rotation is
x + 3, y + 1
x - 1, y + 3
x - 3, y - 1
x + 1, y - 3
copy the xDiff to yDiff, invert the yDiff to be xDiff
*/
fun part2(input: List<String>): Long {
    val trees = mutableListOf<Pair<Int, Int>>()
    for (r in input.indices) {
        for (c in input[r].indices) {
            if (input[r][c] == '#') {
                trees.add(r to c)
            }
        }
    }
    fun rotate(x: Int, y: Int) = Pair(-y, x)
    fun exists(pos: Pair<Int, Int>) = pos.first in 0..<input.size && pos.second in 0..<input[0].length && input[pos.first][pos.second] == '#'
    var count = 0L
    for (tree1 in trees) {
        for (tree2 in trees) {
            if (tree1 == tree2) continue
            if (tree2.first < tree1.first || tree2.second <= tree1.second) continue
            val xDiff1 = tree2.first - tree1.first
            val yDiff1 = tree2.second - tree1.second
            val (xDiff2, yDiff2) = rotate(xDiff1, yDiff1)
            val tree3 = Pair(tree2.first + xDiff2, tree2.second + yDiff2)
            if (exists(tree3)) {
                val (xDiff3, yDiff3) = rotate(xDiff2, yDiff2)
                val tree4 = Pair(tree3.first + xDiff3, tree3.second + yDiff3)
                if (exists(tree4)) {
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
