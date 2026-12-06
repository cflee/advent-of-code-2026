import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.pow
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

interface Button {
    fun act(input: Long): Long
}

class AppendButton(val x: Int) : Button {
    override fun act(input: Long) = input * 10 + x
}

class BkspButton() : Button {
    override fun act(input: Long) = input / 10
}

class MultiplyButton(val x: Int) : Button {
    override fun act(input: Long) = input * x
}

class DivideButton(val x: Int) : Button {
    override fun act(input: Long) = input / x
}

class ReplaceButton(val x: Int, val y: Int) : Button {
    override fun act(input: Long) = input.toString().replace(x.digitToChar(), y.digitToChar()).toLong()
}

class OctalButton() : Button {
    override fun act(input: Long): Long {
        var cur = input
        val acc = ArrayDeque<Int>()
        var power = 1
        while (cur > 0) {
            val rem = (cur % 8).toInt()
            acc.addLast(rem)
            power++
            cur /= 8
        }
        var answer = 0L
        while (acc.isNotEmpty()) {
            answer = answer * 10 + acc.removeLast()
        }
        return answer
    }
}

fun parseInput(line: String): Set<Button> {
    return line.split(" ").map { defn ->
        val trimmed = defn.trim('[', ']')
        when {
            trimmed == "bksp" -> BkspButton()
            trimmed == "oct" -> OctalButton()
            trimmed[0] == '*' -> MultiplyButton(trimmed.substring(1).toInt())
            trimmed[0] == '/' -> DivideButton(trimmed.substring(1).toInt())
            trimmed.contains("->") -> {
                val parts = trimmed.split("->")
                ReplaceButton(parts[0].toInt(), parts[1].toInt())
            }
            else -> AppendButton(trimmed.toInt())
        }
    }.toSet()
}

fun part1(input: List<String>): Long {
    val buttons = parseInput(input[0])
    val seen = mutableSetOf<Long>()
    fun recurse(depth: Int, input: Long) {
        seen.add(input)
        if (depth == 3) return
        buttons.forEach { button ->
            recurse(depth + 1, button.act(input))
        }
    }
    recurse(0, 0L)
    return seen.sum()
}

fun part2(input: List<String>): Long {
    val buttons = parseInput(input[0])
    val seen = mutableSetOf<Long>()
    fun recurse(input: Long) {
        seen.add(input)
        buttons.forEach { button ->
            val nextInput = button.act(input)
            if (nextInput < 10000 && !seen.contains(nextInput)) {
                recurse(nextInput)
            }
        }
    }
    recurse(0L)
    return seen.sum()
}

val testInput = readInput("test")
val actualInput = readInput("actual")

println(part1(testInput))
println(part1(actualInput))

println(part2(testInput))
println(part2(actualInput))
