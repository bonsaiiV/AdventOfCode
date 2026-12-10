import kotlin.math.abs

fun rotate_rel_instruction(s: List<String>): String {
	val delta_s = s[2].split(',')
	return "${4} is ${-delta_s[0].toInt()},${-delta_s[1].toInt()} from ${s[0]}"
}

fun find_location(name: String, instructions: MutableMap<String, String>, known_locations: MutableMap<String, Pair<Int, Int>>, duplicates: MutableSet<String>) : Pair<Int, Int> {
	if (known_locations.containsKey(name)) {
		return known_locations.getValue(name)
	}
	var location = Pair(0, 0)
	if (!instructions.containsKey(name)) {
		for (dup in duplicates) {
			var s = dup.split(" ")
			if (s[3] == "from") {
				if (s[4] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val s_delta = s[2].split(",")
					location = Pair(location.first - s_delta[0].toInt(), location.second - s_delta[1].toInt())
					break
				}
			}
			if (s[2] == "between") {
				if (s[3] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val location2 = find_location(s[5], instructions, known_locations, duplicates)
					location = Pair((2 * location.first - location2.first), (2 * location.second - location2.second))
					break
				} else if (s[5] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val location2 = find_location(s[3], instructions, known_locations, duplicates)
					location = Pair((2 * location.first - location2.first), (2 * location.second - location2.second))
					break
				}
			}
			s = instructions.getValue(s[0]).split(" ")
			if (s[3] == "from") {
				if (s[4] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val s_delta = s[2].split(",")
					location = Pair(location.first - s_delta[0].toInt(), location.second - s_delta[1].toInt())
					break
				}
			}
			if (s[2] == "between") {
				if (s[3] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val location2 = find_location(s[5], instructions, known_locations, duplicates)
					location = Pair((2 * location.first - location2.first), (2 * location.second - location2.second))
					break
				} else if (s[5] == name) {
					location = find_location(s[0], instructions, known_locations, duplicates)
					val location2 = find_location(s[3], instructions, known_locations, duplicates)
					location = Pair((2 * location.first - location2.first), (2 * location.second - location2.second))
					break
				}
			}
		}
		if (location.first == 0 && location.second == 0) {
			println(name)
		}
	} else {
		val s = instructions.getValue(name).split(" ")
		if (s[2] == "at") {
			val s_pos = s[3].split(",")
			location = Pair(s_pos[0].toInt(), s_pos[1].toInt())
		} else if (s[2] == "between") {
			location = find_location(s[3], instructions, known_locations, duplicates)
			val location2 = find_location(s[5], instructions, known_locations, duplicates)
			location = Pair((location.first + location2.first) / 2, (location.second + location2.second) / 2)
		} else {
			location = find_location(s[4], instructions, known_locations, duplicates)
			val s_delta = s[2].split(",")
			location = Pair(location.first + s_delta[0].toInt(), location.second + s_delta[1].toInt())
		}
	}
	known_locations.put(name, location)
	return location
}

fun main(args: Array<String>) {
	var instructions = mutableMapOf<String, String>()
	var duplicates = mutableSetOf<String>()
	val input = java.io.File(args[0]).forEachLine { l ->
		val s = l.split(" ")
		if (instructions.containsKey(s[0])) {
			duplicates.add(l)
		} else {
			instructions.put(s[0], l)
		}
	}
	var known_locations = mutableMapOf<String, Pair<Int, Int>>()
	println(find_location("SHOVEL", instructions, known_locations, duplicates))
	println(find_location("X", instructions, known_locations, duplicates))
}
