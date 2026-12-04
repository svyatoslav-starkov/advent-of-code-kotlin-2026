private const val DAY = "Day04"

fun main() {
    check(part1(readInput("${DAY}_test0")) == 16)
    check(part2(readInput("${DAY}_test1")) == 16)

    val input = readInput(DAY)
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): Int =
    input.sumOf { barcode ->
        barcode.indices.map(Int::inc).first { length -> isValid(barcode, length) }
    }

private fun isValid(input: String, length: Int): Boolean {
    val establishedChar = CharArray(length) { '?' }
    for (i in input.indices) {
        when {
            input[i] == '?' -> continue
            establishedChar[i % length] == '?' -> establishedChar[i % length] = input[i]
            input[i] != establishedChar[i % length] -> return false
        }
    }
    return true
}

private fun part2(input: List<String>): Int = part1(listOf(input.joinToString("")))

