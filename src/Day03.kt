private const val DAY = "Day03"

fun main() {
    (0..3).map { it.toString().padStart(2, '0') }.forEach { index ->
        check(part1(readInput("${DAY}_test$index")) == 1)
    }
    (4..7).map { it.toString().padStart(2, '0') }.forEach { index ->
        check(part1(readInput("${DAY}_test$index")) == 2)
    }
    check(part1(readInput("${DAY}_test08")) == 5)
    check(part1(readInput("${DAY}_test09")) == 30)

    (10..13).map { it.toString().padStart(2, '0') }.forEach { index ->
        check(part2(readInput("${DAY}_test$index")) == 1)
    }
    (14..15).map { it.toString().padStart(2, '0') }.forEach { index ->
        check(part2(readInput("${DAY}_test$index")) == 6)
    }
    check(part2(readInput("${DAY}_test16")) == 5)
    check(part2(readInput("${DAY}_test17")) == 196)

    val input = readInput(DAY)
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): Int {
    val n = input.size
    val m = input[0].length
    var result = 0
    for (i in input.indices) {
        for (j in input[i].indices) {
            if (input[i][j] != '#') {
                continue
            }
            var sideLength = 2
            while (i + sideLength <= n && j + sideLength <= m) {
                if (input[i][j + sideLength - 1] == '#' && input[i + sideLength - 1][j] == '#'
                    && input[i + sideLength - 1][j + sideLength - 1] == '#') {
                    ++result
                }
                ++sideLength
            }
        }
    }
    return result
}

private fun part2(input: List<String>): Int {
    val n = input.size
    val m = input[0].length
    var result = 0
    for (i in input.indices) {
        for (j in input[i].indices) {
            if (input[i][j] != '#') {
                continue
            }
            for (di in 0..<n) {
                for (dj in 1..<m) {
                    if (i - di in 0 until n && j + dj in 0..<m && input[i - di][j + dj] == '#' &&
                        i - di + dj in 0 until n && j + dj + di in 0 until m && input[i - di + dj][j + dj + di] == '#' &&
                        i + dj in 0 until n && j + di in 0 until m && input[i + dj][j + di] == '#'
                    ) {
                        ++result
                    }
                }
            }
        }
    }
    return result
}


