fun main(args: Array<String>) {
	val input = java.io.File(args[0]).readText()
	val waypoints = mapOf(
		'r' to 6,
		'o' to 1,
		'y' to 2,
		'g' to 3,
		'b' to 4,
		'v' to 5,
	)
	var seen = mutableSetOf<Int>()
	var pos = 0
	var distance = 0
	var count = 0
	for (ch : Char in input.iterator()) {
		if (ch == '\n') {
			break
		}
		count++
		var next_pos = waypoints.get(ch)!!
		seen.add(next_pos)

		if (next_pos <= pos) {
			distance += next_pos - pos + 6
		} else {
			distance += next_pos - pos
		}
		pos = next_pos
	}
	var ret2 = count * 6
	ret2 += seen.min() - 6
	println(seen.min())
	println("part1: ${distance}")
	println("part2: ${ret2}")

}
