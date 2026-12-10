import java.util.TreeSet
import kotlin.io.path.Path
import kotlin.io.path.readLines
import kotlin.math.*
import kotlin.time.measureTime

fun readInput(name: String): List<String> = Path("$name.txt").readLines()

fun parseInput(lines: List<String>): Array<CharArray> {
    val result = Array(lines.size) { CharArray(0) }
    for (i in lines.indices) {
        result[i] = lines[i].toCharArray()
    }
    return result
}

fun score(grid: Array<CharArray>): Long {
    var result = 0L
    for (r in grid.indices) {
        for (c in grid[r].indices) {
            result += (1 + r + c * 1000L) * when(grid[r][c]) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            }
        }
    }
    return result
}

fun printGrid(grid: Array<CharArray>) {
    grid.forEach { println(it.joinToString("")) }
}

data class Point(val r: Int, val c: Int)
enum class Status { MAYBE, YES, NO }

fun part1(input: List<String>): Long {
    val grid = parseInput(input)
    val queue = ArrayDeque<Point>()
    for (r in grid.indices) {
        for (c in grid[r].indices) {
            if (grid[r][c] == '.') {
                queue.addLast(Point(r, c))
            }
        }
    }
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (grid[cur.r][cur.c] != '.') continue
        val top = if (cur.r == 0) {
            Status.NO
        } else {
            when (grid[cur.r - 1][cur.c]) {
                '|', 'F', '7' -> Status.YES
                '#', '-', 'L', 'J' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val bottom = if (cur.r == grid.size - 1) {
            Status.NO
        } else {
            when (grid[cur.r + 1][cur.c]) {
                '|', 'L', 'J' -> Status.YES
                '#', '-', 'F', '7' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val left = if (cur.c == 0) {
            Status.NO
        } else {
            when (grid[cur.r][cur.c - 1]) {
                '-', 'F', 'L' -> Status.YES
                '#', '|', '7', 'J' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val right = if (cur.c == grid[cur.r].size - 1) {
            Status.NO
        } else {
            when (grid[cur.r][cur.c + 1]) {
                '-', '7', 'J' -> Status.YES
                '#', '|', 'F', 'L' -> Status.NO
                else -> Status.MAYBE
            }
        }
        // println("cur=$cur ${grid[cur.r][cur.c]} $top $bottom , $left $right")
        var changed = false
        if (arrayOf(top, bottom, left, right).count { it == Status.NO } == 2) {
            changed = true
            grid[cur.r][cur.c] = if (top != Status.NO) {
                if (left != Status.NO) {
                    'J'
                } else if (right != Status.NO) {
                    'L'
                } else {
                    '|'
                }
            } else if (bottom != Status.NO) {
                if (left != Status.NO) {
                    '7'
                } else {
                    'F'
                }
            } else {
                '-'
            }
        } else if (arrayOf(top, bottom, left, right).count { it == Status.YES } == 2) {
            changed = true
            grid[cur.r][cur.c] = if (top == Status.YES) {
                if (left == Status.YES) {
                    'J'
                } else if (right == Status.YES) {
                    'L'
                } else {
                    '|'
                }
            } else if (bottom == Status.YES) {
                if (left == Status.YES) {
                    '7'
                } else {
                    'F'
                }
            } else {
                '-'
            }
        }
        if (changed) {
            if (cur.r > 0 && grid[cur.r - 1][cur.c] == '.') {
                queue.addLast(Point(cur.r - 1, cur.c))
            }
            if (cur.r < grid.size - 1 && grid[cur.r + 1][cur.c] == '.') {
                queue.addLast(Point(cur.r + 1, cur.c))
            }
            if (cur.c > 0 && grid[cur.r][cur.c - 1] == '.') {
                queue.addLast(Point(cur.r, cur.c - 1))
            }
            if (cur.c < grid[cur.r].size - 1 && grid[cur.r][cur.c + 1] == '.') {
                queue.addLast(Point(cur.r, cur.c + 1))
            }
        }
    }
    printGrid(grid)
    return score(grid)
}

fun part2(input: List<String>): Long {
    val grid = parseInput(input)
    val queue = ArrayDeque<Point>()
    for (r in grid.indices) {
        for (c in grid[r].indices) {
            if (grid[r][c] == '.') {
                queue.addLast(Point(r, c))
            }
        }
    }
    while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        if (grid[cur.r][cur.c] != '.') continue
        val top = if (cur.r == 0) {
            Status.NO
        } else {
            when (grid[cur.r - 1][cur.c]) {
                '|', 'F', '7' -> Status.YES
                '#', '-', 'L', 'J' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val bottom = if (cur.r == grid.size - 1) {
            Status.NO
        } else {
            when (grid[cur.r + 1][cur.c]) {
                '|', 'L', 'J' -> Status.YES
                '#', '-', 'F', '7' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val left = if (cur.c == 0) {
            Status.NO
        } else {
            when (grid[cur.r][cur.c - 1]) {
                '-', 'F', 'L' -> Status.YES
                '#', '|', '7', 'J' -> Status.NO
                else -> Status.MAYBE
            }
        }
        val right = if (cur.c == grid[cur.r].size - 1) {
            Status.NO
        } else {
            when (grid[cur.r][cur.c + 1]) {
                '-', '7', 'J' -> Status.YES
                '#', '|', 'F', 'L' -> Status.NO
                else -> Status.MAYBE
            }
        }
        // println("cur=$cur ${grid[cur.r][cur.c]} $top $bottom , $left $right")
        var changed = false
        val neighbours = arrayOf(top, bottom, left, right)
        if (neighbours.count { it == Status.NO } == 2) {
            changed = true
            grid[cur.r][cur.c] = if (top != Status.NO) {
                if (left != Status.NO) {
                    'J'
                } else if (right != Status.NO) {
                    'L'
                } else {
                    '|'
                }
            } else if (bottom != Status.NO) {
                if (left != Status.NO) {
                    '7'
                } else {
                    'F'
                }
            } else {
                '-'
            }
        } else if (neighbours.count { it == Status.YES } == 2) {
            changed = true
            grid[cur.r][cur.c] = if (top == Status.YES) {
                if (left == Status.YES) {
                    'J'
                } else if (right == Status.YES) {
                    'L'
                } else {
                    '|'
                }
            } else if (bottom == Status.YES) {
                if (left == Status.YES) {
                    '7'
                } else {
                    'F'
                }
            } else {
                '-'
            }
        } else if (neighbours.count { it == Status.YES } == 1) {
        }
        if (changed) {
            if (cur.r > 0 && grid[cur.r - 1][cur.c] == '.') {
                queue.addLast(Point(cur.r - 1, cur.c))
            }
            if (cur.r < grid.size - 1 && grid[cur.r + 1][cur.c] == '.') {
                queue.addLast(Point(cur.r + 1, cur.c))
            }
            if (cur.c > 0 && grid[cur.r][cur.c - 1] == '.') {
                queue.addLast(Point(cur.r, cur.c - 1))
            }
            if (cur.c < grid[cur.r].size - 1 && grid[cur.r][cur.c + 1] == '.') {
                queue.addLast(Point(cur.r, cur.c + 1))
            }
        }
    }
    printGrid(grid)
    println("remaining dots ${grid.sumOf { it.count { it == '.' }.toInt() }}")
    return score(grid)
}

val test1 = readInput("test1")
val actualInput = readInput("actual")

//println(part1(test1))
//println(part1(actualInput))

println(part2(actualInput))
