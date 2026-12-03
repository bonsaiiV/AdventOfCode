fun main(args: Array<String>) {
	var trees = mutableSetOf<Pair<Int, Int>>()
	var trees_per_line = mutableSetOf<MutableSet<Pair<Int, Int>>>()
	var line_nr = 0
	val input = java.io.File(args[0]).forEachLine {line ->
		var index = 0
		var trees_this_line = mutableSetOf<Pair<Int, Int>>()
		for (ch : Char in line.iterator()) {
			if (ch == '#') {
				trees.add(Pair(line_nr, index))
				trees_this_line.add(Pair(line_nr, index))
			}
			index++
		}
		trees_per_line.add(trees_this_line)
		line_nr++
	}
	var res1 = 0
	for (l in trees_per_line) {
		for (t1 in l) {
			for (t2 in l) {
				if (t1.second >= t2.second) {
					continue
				}
				val delta = t2.second - t1.second
				val t3 = Pair(t1.first + delta, t1.second)
				val t4 = Pair(t2.first + delta, t2.second)
				if (trees.contains(t3) && trees.contains(t4)) {
					res1++
				}
			}
		}
	}

	var res2 = 0
	for (t1 in trees) {
		for (t2 in trees) {
			if (t1 == t2) {
				continue
			}
			val deltax = t2.second - t1.second
			val deltay = t2.first - t1.first

			val t3 = Pair(t1.first + deltax, t1.second - deltay)
			val t4 = Pair(t2.first + deltax, t2.second - deltay)
			if (trees.contains(t3) && trees.contains(t4)) {
				res2++
			}
		}
	}
	println(res2)
	res2 /= 4

	println(res1)
	println(res2)
}
