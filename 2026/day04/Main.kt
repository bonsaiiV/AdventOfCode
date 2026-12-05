fun findMinLen(indexes : MutableSet<Pair<Int, Char>>) : Int {
	var len = 1;
	while (true) {
		var collision = false
		var slots = CharArray(len) {'?'}
		for ((i, c) in indexes) {
			if (slots[i % len] == c) {
				continue
			}
			if (slots[i % len] == '?') {
				slots[i % len] = c
				continue
			}
			collision = true
			break
		}
		if (collision) {
			len++
		} else {
			return len
		}
	}
}

fun main(args: Array<String>) {
	var res1 = 0
	var allIndices = mutableSetOf<Pair<Int, Char>>()
	var globalIndex = 0

	val input = java.io.File(args[0]).forEachLine {line ->
		var indexes = mutableSetOf<Pair<Int, Char>>()

		for ((i, ch) in line.withIndex()) {
			if (ch != '?') {
				indexes.add(Pair(i, ch))
				allIndices.add(Pair(globalIndex, ch))
			}
			globalIndex++
		}
		res1 += findMinLen(indexes)
	}

	println(res1)
	println(findMinLen(allIndices))
}
