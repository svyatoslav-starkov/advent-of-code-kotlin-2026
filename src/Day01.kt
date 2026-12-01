fun main() {
    val testInput = readInput("Day01_test")
    check(part1(testInput) == 186276)

    val input = readInput("Day01")
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): Int = common(input) { sortedByDescending { it.value } }

private fun part2(input: List<String>): Int = common(input) { sortedBy { it.value } }

private inline fun common(
    input: List<String>,
    sortedByComparator: Iterable<Map.Entry<Int, Int>>.() -> List<Map.Entry<Int, Int>>,
): Int = input.map(String::toInt)
    .groupingBy { it }
    .eachCount()
    .entries
    .sortedByComparator()
    .take(n = 3)
    .map { it.key }
    .fold(1, Int::times)

