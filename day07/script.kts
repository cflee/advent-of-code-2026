import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

data class Point(val x: Int, val y: Int) {
    operator fun plus(o: Point) = Point(x + o.x, y + o.y)
    operator fun minus(o: Point) = Point(x - o.x, y - o.y)
}

interface Instruction {}

class AbsoluteInstruction(val pos: Point) : Instruction {
    override fun toString() = "Absolute{pos=$pos}"
}

class RelativeInstruction(val start: String, val diff: Point) : Instruction {
    override fun toString() = "Relative{start=$start,diff=$diff}"
}

class BetweenInstruction(val i1: String, val i2: String) : Instruction {
    override fun toString() = "Between{$i1,$i2}"
}

val absoluteRegex = Regex("(\\w+) is at (\\d+),(\\d+)")
val betweenRegex = Regex("(\\w+) is between (\\w+) and (\\w+)")
val relativeRegex = Regex("(\\w+) is ([0-9+-]+),([0-9+-]+) from (\\w+)")

fun parseInput(lines: List<String>): Map<String, Set<Instruction>> {
    val instrs = mutableMapOf<String, MutableSet<Instruction>>()
    fun getSet(name: String) = instrs.getOrPut(name) { mutableSetOf() }
    lines.forEach { line ->
        val absoluteResult = absoluteRegex.find(line)
        if (absoluteResult != null) {
            getSet(absoluteResult.groups[1]!!.value).add(AbsoluteInstruction(
                Point(absoluteResult.groups[2]!!.value.toInt(), absoluteResult.groups[3]!!.value.toInt())
            ))
            return@forEach
        }
        val betweenResult = betweenRegex.find(line)
        if (betweenResult != null) {
            getSet(betweenResult.groups[1]!!.value).add(BetweenInstruction(
                betweenResult.groups[2]!!.value, betweenResult.groups[3]!!.value
            ))
            return@forEach
        }
        val relativeResult = relativeRegex.find(line)
        if (relativeResult != null) {
            getSet(relativeResult.groups[1]!!.value).add(RelativeInstruction(
                relativeResult.groups[4]!!.value, 
                Point(relativeResult.groups[2]!!.value.toInt(), relativeResult.groups[3]!!.value.toInt())
            ))
            return@forEach
        }
        println("could not match for: $line")
    }
    return instrs
}

fun part1(input: List<String>): Point {
    val instructions = parseInput(input)
    val visited = mutableSetOf<String>()
    fun notVisited(name: String) = !visited.contains(name)
    fun resolve(name: String): Point {
        visited.add(name)
        val cur = instructions[name]!!.first()
        val result = when (cur) {
            is AbsoluteInstruction -> cur.pos
            is RelativeInstruction if notVisited(cur.start) -> {
                resolve(cur.start) + cur.diff
            }
            is BetweenInstruction if notVisited(cur.i1) && notVisited(cur.i2) -> {
                val v1 = resolve(cur.i1)
                val v2 = resolve(cur.i2)
                val diff = v2 - v1
                Point(v1.x + diff.x / 2, v1.y + diff.y / 2)
            }
            else -> Point(0, 0)
        }
        visited.remove(name)
        return result
    }
    return resolve("SHOVEL")
}

fun part2(input: List<String>): Point {
    val instructions = parseInput(input)
    return Point(0, 0)
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

// println(part2(actualInput))
