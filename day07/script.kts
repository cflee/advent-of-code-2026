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

var instructions = mapOf<String, Instruction>()

interface Instruction {
    fun resolve(): Point
}

class AbsoluteInstruction(val pos: Point) : Instruction {
    override fun resolve(): Point {
        return pos
    }
    override fun toString() = "Absolute{pos=$pos}"
}

class RelativeInstruction(val start: String, val diff: Point) : Instruction {
    override fun resolve(): Point {
        return instructions[start]!!.resolve() + diff
    }
    override fun toString() = "Relative{start=$start,diff=$diff}"
}

class BetweenInstruction(val i1: String, val i2: String) : Instruction {
    override fun resolve(): Point {
        val v1 = instructions[i1]!!.resolve()
        val v2 = instructions[i2]!!.resolve()
        val diff = v2 - v1
        return Point(v1.x + diff.x / 2, v1.y + diff.y / 2)
    }
    override fun toString() = "Between{$i1,$i2}"
}

fun parseInput(lines: List<String>): Map<String, Instruction> {
    val absolute = Regex("(\\w+) is at (\\d+),(\\d+)")
    val between = Regex("(\\w+) is between (\\w+) and (\\w+)")
    val relative = Regex("(\\w+) is ([0-9+-]+),([0-9+-]+) from (\\w+)")
    val instrs = mutableMapOf<String, Instruction>()
    lines.forEach { line ->
        val absoluteResult = absolute.find(line)
        if (absoluteResult != null) {
            instrs[absoluteResult.groups[1]!!.value] = AbsoluteInstruction(
                Point(absoluteResult.groups[2]!!.value.toInt(), absoluteResult.groups[3]!!.value.toInt())
            )
            return@forEach
        }
        val betweenResult = between.find(line)
        if (betweenResult != null) {
            instrs[betweenResult.groups[1]!!.value] = BetweenInstruction(
                betweenResult.groups[2]!!.value, betweenResult.groups[3]!!.value
            )
            return@forEach
        }
        val relativeResult = relative.find(line)
        if (relativeResult != null) {
            instrs[relativeResult.groups[1]!!.value] = RelativeInstruction(
                relativeResult.groups[4]!!.value, 
                Point(relativeResult.groups[2]!!.value.toInt(), relativeResult.groups[3]!!.value.toInt())
            )
            return@forEach
        }
        println("could not match for: $line")
    }
    return instrs
}

fun part1(input: List<String>): Point {
    instructions = parseInput(input)
    return instructions["SHOVEL"]!!.resolve()
}

fun part2(input: List<String>): Point {
    instructions = parseInput(input)
    return instructions["X"]!!.resolve()
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

// println(part2(actualInput))
