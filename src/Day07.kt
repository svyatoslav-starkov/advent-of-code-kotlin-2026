private const val DAY = "Day07"

fun main() {
    check(part1(readInput("${DAY}_test")) == "10185,13797")

    val input = readInput(DAY)
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): String = solution(input, "SHOVEL")

private fun solution(input: List<String>, target: String): String {
    val data = input.map(String::toData)
    val index = buildSet {
        for (item in data) {
            when (item) {
                is Data.Location -> add(item.name)
                is Data.Offset -> addAll(listOf(item.name, item.from))
                is Data.Between -> addAll(listOf(item.name, item.a, item.b))
            }
        }
    }.withIndex().associate { (index, name) -> name to index }
    val n = index.size
    val gauss = Gauss(n)
    for (item in data) {
        val equation = IntArray(n + 2)
        when (item) {
            is Data.Location -> {
                equation[index.getValue(item.name)] = 1
                equation[n] = item.x
                equation[n + 1] = item.y
            }
            is Data.Offset -> {
                equation[index.getValue(item.name)] = 1
                equation[index.getValue(item.from)] -= 1
                equation[n] = item.dx
                equation[n + 1] = item.dy
            }
            is Data.Between -> {
                equation[index.getValue(item.name)] = 2
                equation[index.getValue(item.a)] -= 1
                equation[index.getValue(item.b)] -= 1
            }
        }
        gauss.add(equation)
    }
    val (x, y) = gauss.coordinates(index.getValue(target))
    return "$x,$y"
}

private fun String.toData(): Data = when {
    contains("is at") -> {
        val (name, location) = split(" ").let { it.first() to it.last() }
        val (x, y) = location.split(",").map(String::toInt)
        Data.Location(name, x, y)
    }

    contains(" from ") -> {
        val (name, location, from) = split(" ").let {
            Triple(it[0], it[2], it[4])
        }
        val (dx, dy) = location.split(",").map(String::toInt)
        Data.Offset(name, dx, dy, from)
    }

    contains(" between ") -> {
        val (name, a, b) = split(" ").let {
            Triple(it[0], it[3], it[5])
        }
        Data.Between(name, a, b)
    }

    else -> error("Unknown description")
}

private sealed interface Data {
    class Location(val name: String, val x: Int, val y: Int) : Data
    class Offset(val name: String, val dx: Int, val dy: Int, val from: String) : Data
    data class Between(val name: String, val a: String, val b: String) : Data
}

private fun part2(input: List<String>): String = solution(input, "X")

private class Gauss(private val n: Int) {
    private val mod = 1_000_000_007
    private val a = arrayOfNulls<IntArray>(n)
    private val pivotInverse = IntArray(n)

    fun add(vec: IntArray): Boolean {
        require(vec.size == n + 2)
        val pivot = reduce(vec)
        if (pivot == -1) {
            return false
        }
        a[pivot] = vec.copyOf()
        pivotInverse[pivot] = inverse(vec[pivot])
        return true
    }

    fun coordinates(index: Int): Pair<Int, Int> {
        val vec = IntArray(n + 2)
        vec[index] = 1
        return signed(-vec[n]) to signed(-vec[n + 1])
    }

    private fun reduce(vec: IntArray): Int {
        for (i in vec.indices) {
            vec[i] = normalize(vec[i])
        }
        for (i in n - 1 downTo 0) {
            if (vec[i] == 0) continue
            val row = a[i] ?: return i
            val mult = multiply(vec[i], pivotInverse[i])
            for (j in 0..i) {
                vec[j] = normalize(vec[j] - multiply(row[j], mult))
            }
            for (j in n until n + 2) {
                vec[j] = normalize(vec[j] - multiply(row[j], mult))
            }
        }
        return -1
    }

    private fun normalize(value: Int): Int {
        val result = value % mod
        return if (result < 0) result + mod else result
    }

    private fun signed(value: Int): Int {
        val result = normalize(value)
        return if (result > mod / 2) result - mod else result
    }

    private fun multiply(a: Int, b: Int): Int = (a.toLong() * b % mod).toInt()

    private fun inverse(a: Int): Int = binaryPower(a, mod - 2)

    private fun binaryPower(_a: Int, _n: Int): Int {
        var result = 1
        var a = _a
        var n = _n
        while (n > 0) {
            if (n % 2 == 1) result = multiply(result, a)
            a = multiply(a, a)
            n /= 2
        }
        return result
    }
}
