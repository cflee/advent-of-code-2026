import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

val instr = Regex("acc = ([\\w\\d\\-]+) ([+-]) ([\\w\\d\\-]+)")
val ifCondition = Regex("acc ([<>]) ([0-9\\-]+)")

fun part1(input: List<String>): Long {
    var acc = 2026L
    input.forEach { line ->
        val clauses = line.split(" if ")
        var execute = true
        if (clauses.size > 1) {
            when (val result = ifCondition.find(clauses[1])) {
                null -> {}
                else -> {
                    execute = when (result.groups[1]!!.value) {
                        ">" -> acc > result.groups[2]!!.value.toLong()
                        else -> acc < result.groups[2]!!.value.toLong()
                    }
                }
            }
        }
        if (execute) {
            val result = instr.find(clauses[0])
            if (result == null) {
                println("something went wrong for ${clauses[0]}")
            }
            when (result!!.groups[2]!!.value) {
                "+" -> {
                    acc = acc + result!!.groups[3]!!.value.toLong()
                }
                else -> {
                    acc = result!!.groups[1]!!.value.toLong() - acc
                }
            }
        }
    }
    return acc
}

fun part2(input: List<String>): Long {
    return 0L
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

//println(part2(actualInput))
