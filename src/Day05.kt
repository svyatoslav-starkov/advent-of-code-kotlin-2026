private const val DAY = "Day05"

fun main() {
    check(part1(readInput("${DAY}_test")) == 4268)
    check(part2(readInput("${DAY}_test")) == 35332647)

    val input = readInput(DAY)
    part1(input).println()
    part2(input).println()
}

private fun part1(input: List<String>): Int {
    val instructions = input.extractInstructions()
    val reachableNumbers = mutableSetOf<Int>()
    Solution1().dfs(0, 0, instructions, reachableNumbers)
    return reachableNumbers.sum()
}

private fun List<String>.extractInstructions(): List<Instruction> {
    return single().split(" ").map { it.toInstruction() }
}

private class Solution1 {
    fun dfs(depth: Int, currentValue: Int, instructions: List<Instruction>, reachableNumbers: MutableSet<Int>) {
        if (depth == MAX_DEPTH) {
            reachableNumbers.add(currentValue)
            return
        }

        for (instruction in instructions) {
            dfs(depth + 1, applyInstruction(currentValue, instruction), instructions, reachableNumbers)
        }
    }

    companion object {
        private const val MAX_DEPTH = 3
    }
}

private fun applyInstruction(currentValue: Int, instruction: Instruction): Int {
    return when (instruction) {
        is Instruction.Append -> currentValue * 10 + instruction.value
        is Instruction.Multiply -> currentValue * instruction.value
        is Instruction.Divide -> currentValue / instruction.value
        is Instruction.Move -> move(currentValue, instruction)
        is Instruction.Octal -> currentValue.toString(8).toInt()
        is Instruction.Backspace -> currentValue / 10
    }
}

private fun move(currentValue: Int, instruction: Instruction.Move): Int {
    val digits = StringBuilder(currentValue.toString())
    val aStr = instruction.a.toString()
    val bStr = instruction.b.toString()
    for (i in digits.indices) {
        if (digits.substring(i, i + aStr.length) == aStr) {
            digits.replace(i, i + aStr.length, bStr)
        }
    }
    return digits.toString().toInt()
}

private fun String.toInstruction(): Instruction {
    val innerPart = substring(1 until lastIndex)
    return when {
        innerPart.startsWith("*") -> Instruction.Multiply(innerPart.substring(1).toInt())
        innerPart.startsWith("/") -> Instruction.Divide(innerPart.substring(1).toInt())
        innerPart.startsWith("oct") -> Instruction.Octal
        innerPart.startsWith("bksp") -> Instruction.Backspace
        innerPart.contains("->") -> {
            val (from, to) = innerPart.split("->").map(String::toInt)
            Instruction.Move(from, to)
        }
        else -> Instruction.Append(innerPart.toInt())
    }
}

private sealed interface Instruction {
    class Append(val value: Int) : Instruction
    class Multiply(val value: Int) : Instruction
    class Divide(val value: Int) : Instruction
    class Move(val a: Int, val b: Int) : Instruction
    object Octal : Instruction
    object Backspace : Instruction
}

private fun part2(input: List<String>): Int {
    val instructions = input.extractInstructions()
    val reachableNumbers = mutableSetOf<Int>()
    Solution2().dfs(0, instructions, reachableNumbers)
    return reachableNumbers.sum()
}

private class Solution2 {
    fun dfs(currentValue: Int, instructions: List<Instruction>, reachableNumbers: MutableSet<Int>) {
        if (currentValue > MAX_NUMBER || currentValue in reachableNumbers) return
        reachableNumbers.add(currentValue)

        for (instruction in instructions) {
            val nextValue = applyInstruction(currentValue, instruction)
            dfs(nextValue, instructions, reachableNumbers)
        }
    }

    companion object {
        private const val MAX_NUMBER = 9999
    }
}
