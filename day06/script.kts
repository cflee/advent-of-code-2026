import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun parseInput(lines: List<String>): Map<Int, Set<Int>> {
    val adjs = mutableMapOf<Int, MutableSet<Int>>()
    lines.forEach { line ->
        val parts = line.split("-")
        val u = parts[0].toInt()
        parts[1].split(",").forEach { pt ->
            val v = pt.toInt()
            adjs.getOrPut(u) { mutableSetOf<Int>() }.add(v)
            adjs.getOrPut(v) { mutableSetOf<Int>() }.add(u)
        }
    }
    return adjs
}

data class Point(val x: Int, val y: Int)

fun part1(input: List<String>): Int {
    val adjs = parseInput(input)
    // there's always 4 points with 2 adj, so probably corners
    // maybe can build out the grid from a corner from the center of each diagonal
    //adjs.keys.toList().sorted().forEach { key ->
    //    println("$key->${adjs[key]!!.toList().sorted().joinToString(",")}")
    //}
    val placed = mutableSetOf<Int>()
    val grid = mutableMapOf<Point, Int>()
    val queue = ArrayDeque<Point>()
    val queued = mutableSetOf<Point>()

    // setup the start
    val firstCorner = adjs.entries.first { it.value.size <= 2 }
    placed.add(firstCorner.key)
    grid.put(Point(0, 0), firstCorner.key)
    val startingTwo = adjs[firstCorner.key]!!.toList()
    placed.add(startingTwo[0])
    placed.add(startingTwo[1])
    grid.put(Point(0, 1), startingTwo[0])
    grid.put(Point(1, 0), startingTwo[1])

    // start the exploration
    queued.add(Point(1, 1))
    queued.add(Point(0, 2))
    queued.add(Point(2, 0))
    queue.addLast(Point(1, 1))
    queue.addLast(Point(0, 2))
    queue.addLast(Point(2, 0))
    
    var maxX = 1
    while (queue.isNotEmpty() && placed.size < adjs.size) {
        val cur = queue.removeFirst()
        val left = grid.get(Point(cur.x - 1, cur.y))
        val up = grid.get(Point(cur.x, cur.y - 1))
        val filtered = (if (left == null) {
            adjs[up]!!
        } else if (up == null) {
            adjs[left]!!
        } else {
            adjs[up]!!.intersect(adjs[left]!!)
        }).subtract(placed)
        if (filtered.size == 1) {
            placed.add(filtered.first())
            grid.put(cur, filtered.first())
            if (cur.y == 0) {
                maxX = max(maxX, cur.x)
            }

            val right = Point(cur.x + 1, cur.y)
            val down = Point(cur.x, cur.y + 1)
            if (!queued.contains(right)) {
                queue.addLast(right)
                queued.add(right)
            }
            if (!queued.contains(down)) {
                queue.addLast(down)
                queued.add(down)
            }
        } else if (filtered.size > 1) {
            queue.addLast(cur)
        }
    }
    return grid.get(Point(maxX / 2, maxX / 2))!!
}

fun part2(input: List<String>, targets: List<Point>, targetID: Int): Point {
    val adjs = parseInput(input)

    fun process(c1: Int, c2: Int, c3: Int): Map<Point, Int> {
        val placed = mutableSetOf<Int>()
        val grid = mutableMapOf<Point, Int>()
        val queue = ArrayDeque<Point>()
        val queued = mutableSetOf<Point>()

        placed.add(c1)
        placed.add(c2)
        placed.add(c3)
        grid.put(Point(0, 0), c1)
        grid.put(Point(0, 1), c2)
        grid.put(Point(1, 0), c3)

        queued.add(Point(1, 1))
        queued.add(Point(0, 2))
        queued.add(Point(2, 0))
        queue.addLast(Point(1, 1))
        queue.addLast(Point(0, 2))
        queue.addLast(Point(2, 0))
        
        while (queue.isNotEmpty() && placed.size < adjs.size) {
            val cur = queue.removeFirst()
            val left = grid.get(Point(cur.x - 1, cur.y))
            val up = grid.get(Point(cur.x, cur.y - 1))
            val filtered = (if (left == null) {
                adjs[up]!!
            } else if (up == null) {
                adjs[left]!!
            } else {
                adjs[up]!!.intersect(adjs[left]!!)
            }).subtract(placed)
            if (filtered.size == 1) {
                placed.add(filtered.first())
                grid.put(cur, filtered.first())

                val right = Point(cur.x + 1, cur.y)
                val down = Point(cur.x, cur.y + 1)
                if (!queued.contains(right)) {
                    queue.addLast(right)
                    queued.add(right)
                }
                if (!queued.contains(down)) {
                    queue.addLast(down)
                    queued.add(down)
                }
            } else if (filtered.size > 1) {
                queue.addLast(cur)
            }
        }
        return grid
    }

    fun getLights(grid: Map<Point, Int>): List<Pair<Int, Point>> {
        return grid.entries.filter {
            when (it.value) {
                1 -> true
                2 -> true
                3 -> true
                targetID -> true
                else -> false
            }
        }.map {
            it.value to it.key
        }.sortedBy { it.first }
    }

    fun transformLights(lights: List<Pair<Int, Point>>, target: Point): List<Pair<Int, Point>> {
        val light1 = lights.first { it.first == 1 }.second
        val xDiff = light1.x - target.x
        val yDiff = light1.y - target.y
        return lights.map { light ->
            light.first to Point(light.second.x - xDiff, light.second.y - yDiff)
        }
    }

    val corners = adjs.entries.filter { it.value.size <= 2 }.map { it.key }
    val candidates = mutableListOf<List<Pair<Int, Point>>>()
    for (corner in corners) {
        val startingTwo = adjs[corner]!!.toList()
        val grid1 = process(corner, startingTwo[0], startingTwo[1])
        val grid2 = process(corner, startingTwo[1], startingTwo[0])
        candidates.add(transformLights(getLights(grid1), targets[0]))
        candidates.add(transformLights(getLights(grid2), targets[0]))
    }
    return candidates.first { cand ->
        cand[1].second == targets[1] && cand[2].second == targets[2]
    }.first { it.first == targetID }.second
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

println(part2(testInput, listOf(Point(11, 20), Point(10, 22), Point(12, 20)), 7))
println(part2(actualInput, listOf(Point(47, 30), Point(29, 59), Point(56, 35)), 2026))
