private const val DAY = "Day06"

fun main() {
    check(part1(readInput("${DAY}_test")) == 6)
    check(part2(readInput("${DAY}_test"), listOf(11 to 20, 10 to 22, 12 to 20), 7) == "12,22")

    val input = readInput(DAY)
    part1(input).println()
    part2(input, listOf(47 to 30, 29 to 59, 56 to 35), 2026).println()
}

private fun part1(input: List<String>): Int {
    val graph = buildGraph(input)
    val grid = buildGrid(graph)
    val n = grid.size
    return grid[n / 2][n / 2]
}

private fun Int.sqrt(): Int = (1..this).first { i -> i * i == this }

private fun buildGraph(input: List<String>): Map<Int, MutableSet<Int>> {
    val graph = mutableMapOf<Int, MutableSet<Int>>()
    input.forEach { line ->
        val dashIndex = line.indexOfFirst { it == '-' }
        val first = line.substring(0, dashIndex).toInt()
        line.substring(dashIndex + 1).split(",").map(String::toInt).forEach { second ->
            graph.getOrPut(first, ::mutableSetOf).add(second)
            graph.getOrPut(second, ::mutableSetOf).add(first)
        }
    }
    return graph
}

private fun buildGrid(graph: Map<Int, MutableSet<Int>>): Array<IntArray> {
    val vertices = graph.keys.toMutableList()
    var n = vertices.size.sqrt()
    val result = Array(n) { IntArray(n) }
    val previousBorderThirdVertexNeighbors = mutableListOf<Int>()
    var topLeftCorner: Int? = null
    var topLeftCornerShift = 0
    while (n > 1) {
        val toExtract = 4 * (n - 1)
        val extracted = mutableListOf<Int>()
        vertices.sortByDescending { vertex -> graph[vertex]?.size ?: 0 }
        repeat(toExtract) {
            extracted += vertices.removeLast()
        }
        if (topLeftCorner == null) {
            topLeftCorner = extracted.first()
        }
        val topLeftCornerNeighbors = requireNotNull(graph[topLeftCorner]).toList()
        check(topLeftCornerNeighbors.size == 2)
        val (neighbor1, neighbor2) = topLeftCornerNeighbors
        val nextTopLeftCorner =
            ((requireNotNull(graph[neighbor1]) intersect requireNotNull(graph[neighbor2])) - topLeftCorner).single()
        val nextBorderNeighbor =
            previousBorderThirdVertexNeighbors.firstOrNull { vertex -> vertex in extracted } ?: neighbor1
        previousBorderThirdVertexNeighbors.clear()
        var row = topLeftCornerShift
        var col = topLeftCornerShift
        val remains = extracted.toMutableSet()
        var lastVertexAdded = -1
        repeat(extracted.size) { iteration ->
            when (iteration) {
                0 -> {
                    result[row][col] = topLeftCorner
                    lastVertexAdded = topLeftCorner
                }

                1 -> {
                    result[row][col] = nextBorderNeighbor
                    lastVertexAdded = nextBorderNeighbor
                }

                else -> {
                    val nextVertex = requireNotNull(graph[lastVertexAdded]).first { vertex -> vertex in remains }
                    if (previousBorderThirdVertexNeighbors.isEmpty()) {
                        previousBorderThirdVertexNeighbors += requireNotNull(graph[nextVertex])
                    }
                    result[row][col] = nextVertex
                    lastVertexAdded = nextVertex
                }
            }
            remains -= lastVertexAdded

            when (iteration) {
                in 0 until n - 1 -> ++col
                in n - 1 until 2 * (n - 1) -> ++row
                in 2 * (n - 1) until 3 * (n - 1) -> --col
                in 3 * (n - 1) until 4 * (n - 1) -> --row
                else -> error("Unexpected iteration: $iteration for n=$n")
            }
        }
        cleanupBorder(graph, extracted)

        topLeftCorner = nextTopLeftCorner
        ++topLeftCornerShift
        n -= 2
    }
    result[topLeftCornerShift][topLeftCornerShift] = vertices.single()
    return result
}

private fun cleanupBorder(graph: Map<Int, MutableSet<Int>>, extracted: List<Int>) {
    extracted.forEach { vertex ->
        val neighbors = requireNotNull(graph[vertex])
        neighbors.forEach { neighbor ->
            requireNotNull(graph[neighbor]) -= vertex
        }
        neighbors.clear()
    }
}

private fun part2(input: List<String>, basis: List<Pair<Int, Int>>, target: Int): String {
    val grid = buildGrid(buildGraph(input))
    val posOf1Before = grid.posOf(1)
    val posOf2Before = grid.posOf(2)
    val posOf3Before = grid.posOf(3)
    if ((posOf3Before.first != posOf1Before.first && (basis[2].first - basis[0].first) % (posOf3Before.first - posOf1Before.first) != 0) ||
        (posOf2Before.first != posOf1Before.first && (basis[1].first - basis[0].first) % (posOf2Before.first - posOf1Before.first) != 0) ||
        (posOf3Before.second != posOf1Before.second && (basis[2].second - basis[0].second) % (posOf3Before.second - posOf1Before.second) != 0) ||
        (posOf2Before.second != posOf1Before.second && (basis[1].second - basis[0].second) % (posOf2Before.second - posOf1Before.second) != 0)
    ) {
        transpose(grid)
    }
    val posOf1 = grid.posOf(1)
    val posOf2 = grid.posOf(2)
    val posOf3 = grid.posOf(3)
    val dx = if (posOf2.first == posOf1.first) {
        (basis[2].first - basis[0].first) / (posOf3.first - posOf1.first)
    } else {
        (basis[1].first - basis[0].first) / (posOf2.first - posOf1.first)
    }
    val dy = if (posOf2.second == posOf1.second) {
        (basis[2].second - basis[0].second) / (posOf3.second - posOf1.second)
    } else {
        (basis[1].second - basis[0].second) / (posOf2.second - posOf1.second)
    }
    val posOfTarget = grid.posOf(target)
    val x = (basis[0].first + dx * (posOfTarget.first - posOf1.first)).toString()
    val y = (basis[0].second + dy * (posOfTarget.second - posOf1.second)).toString()
    return "$x,$y"
}

private fun transpose(grid: Array<IntArray>) {
    for (i in grid.indices) {
        for (j in 0 until i) {
            val tmp = grid[i][j]
            grid[i][j] = grid[j][i]
            grid[j][i] = tmp
        }
    }
}

private fun Array<IntArray>.posOf(x: Int): Pair<Int, Int> {
    for (row in indices) {
        for (col in this[row].indices) {
            if (this[row][col] == x) {
                return row to col
            }
        }
    }
    error("$x not found")
}
