private const val DAY = "Day02"
private const val COLORS = "roygbv"

fun main() {
    check(part1("obbvb") == 16)
    check(part1("roygbv") == 11)
    check(part1("vbgyor") == 30)
    check(part1("vvvvvv") == 35)

    check(part2("rybryb") == 32)
    check(part2("vrvbvg") == 33)
    check(part2("groovyyoyo") == 55)
    check(part2("roygbvroygbvroygbv") == 103)

    val input = readInput(DAY)
    part1(input.single()).println()
    part2(input.single()).println()
}

private fun part1(input: String): Int {
    val order = HashMap<Char, Int>().apply {
        COLORS.forEachIndexed { index, ch -> put(ch, index) }
    }
    var currentPosition = 0
    for (c in input) {
        val orderOfNextColor = requireNotNull(order[c])
        val shift = if (currentPosition % COLORS.length < orderOfNextColor) {
            orderOfNextColor - currentPosition % COLORS.length
        } else {
            COLORS.length + orderOfNextColor - currentPosition % COLORS.length
        }
        currentPosition += shift
    }
    return currentPosition
}

private fun part2(input: String): Int {
    val order = HashMap<Char, Int>().apply {
        COLORS.forEachIndexed { index, ch -> put(ch, (COLORS.length + index - 1) % COLORS.length) }
    }
    return part1(input.toCharArray().sortedByDescending { order[it] }.joinToString(""))
}


