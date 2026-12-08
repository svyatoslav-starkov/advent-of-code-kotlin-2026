import kotlin.math.sign

private const val DAY = "Day08"

fun main() {
    check(part1(readInput("${DAY}_test")) == "dceacbed")
    check(part2(readInput("${DAY}_test")) == "edebcaac")

    val input = readInput(DAY)
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): String = parse(input).let {
    solve(it.first, it.second, it.third)
}

private fun part2(input: List<String>): String = parse(input).let {
    solve(it.first, it.second + 100_000_000_000_000L, it.third)
}

private fun solve(seed: String, start: Long, length: Int): String {
    data class Data(
        val start: Long,
        val length: Int,
    )
    var position = seed.length.toLong()
    var currentLength = 1
    val segments = mutableListOf<Data>()
    while (start + length - 1 >= position) {
        segments += Data(position, currentLength)
        position += currentLength
        ++currentLength
    }
    return buildString {
        repeat(length) {
            var currentPosition = start + it
            while (currentPosition !in seed.indices) {
                val index = segments.binarySearch { element -> (element.start - currentPosition).sign }
                    .let { position -> if (position < 0) position.inv() - 1 else position }
                currentPosition = segments[index].length - 1 +
                        (segments[index].length - (currentPosition - segments[index].start) - 1)
            }
            append(seed[currentPosition.toInt()])
        }
    }
}

private fun parse(input: List<String>): Triple<String, Long, Int> {
    return input.let {
        Triple(
            it[0].split(" ").last(),
            it[1].split(" ").last().toLong() - 1,
            it[2].split(" ").last().toInt(),
        )
    }
}
