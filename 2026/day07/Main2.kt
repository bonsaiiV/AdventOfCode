import kotlin.math.abs

fun rotate_rel_instruction(s: List<String>): String {
	val delta_s = s[2].split(',')
	return "${4} is ${-delta_s[0].toInt()},${-delta_s[1].toInt()} from ${s[0]}"
}

data class Koefficient(val e: Int, val d: Int) {
	operator fun times(b: Koefficient): Koefficient {
		return Koefficient(e * b.e, d * b.d)
	}
}

data class instruction{} (
	val left_side
)

fun find_location2(name: String, instructions: MutableSet<String>, known_locations: MutableMap<String, Pair<Int, Int>>): Pair<Int, Int> {
	val var_to_inst = mutableMapOf<String, String>()
	var vars = mutableMapOf<String, Int>()
	for (inst in instructions) {
		val s = inst.split(' ')
		if (s[2] == "at") {
			val s_pos = s[3].split(",")
			val location = Pair(s_pos[0].toInt(), s_pos[1].toInt())
			known_locations.put(s[0], location)
			//instructions.remove(i)
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
		} else if (s[2] == "between") {
			var_to_inst.put(s[0], inst)
			var_to_inst.put(s[3], inst)
			var_to_inst.put(s[5], inst)
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[3], vars.getOrDefault(s[3], 0)+1)
			vars.put(s[5], vars.getOrDefault(s[5], 0)+1)
		} else {
			var_to_inst.put(s[0], inst)
			var_to_inst.put(s[4], inst)
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[4], vars.getOrDefault(s[4], 0)+1)
		}
	}
	for ((variable, count) in vars) {
		if (count != 2 ) {
			continue
		}
	}

	var location = Pair(0, 0)
	var do_exit = false
	var n_known = 0
	var prev_n_known = n_known
	while (!known_locations.contains(name)) {
		do {
			prev_n_known = n_known
			n_known = known_locations.size
			val curInstructions = instructions.toSet()
			for (i in curInstructions) {
				val s = i.split(' ')
				if (s[2] == "at") {
					val s_pos = s[3].split(",")
					location = Pair(s_pos[0].toInt(), s_pos[1].toInt())
					known_locations.put(s[0], location)
					instructions.remove(i)
					continue
				}
				if (s[3] == "from") {
					if (known_locations.contains(s[0])) {
						location = known_locations.getValue(s[0])
						val s_delta = s[2].split(",")
						location = Pair(location.first + s_delta[0].toInt(), location.second + s_delta[1].toInt())
						known_locations.put(s[4], location)
						instructions.remove(i)
						continue
					}
					if (known_locations.contains(s[4])) {
						location = known_locations.getValue(s[4])
						val s_delta = s[2].split(",")
						location = Pair(location.first + s_delta[0].toInt(), location.second + s_delta[1].toInt())
						known_locations.put(s[0], location)
						instructions.remove(i)
						continue
					}
				}
				if (s[2] == "between") {
					if (known_locations.contains(s[3]) && known_locations.contains(s[5])) {
						location = known_locations.getValue(s[3])
						val location2 = known_locations.getValue(s[5])
						location = Pair((location.first + location2.first) / 2, (location.second + location2.second) / 2)
						known_locations.put(s[0], location)
						instructions.remove(i)
						continue
					}
					if (known_locations.contains(s[0]) && known_locations.contains(s[5])) {
						location = known_locations.getValue(s[0])
						val location2 = known_locations.getValue(s[5])
						location = Pair((location.first + location2.first) / 2, (location.second + location2.second) / 2)
						known_locations.put(s[3], location)
						instructions.remove(i)
						continue
					}
					if (known_locations.contains(s[0]) && known_locations.contains(s[3])) {
						location = known_locations.getValue(s[0])
						val location2 = known_locations.getValue(s[3])
						location = Pair((location.first + location2.first) / 2, (location.second + location2.second) / 2)
						known_locations.put(s[5], location)
						instructions.remove(i)
						continue
					}
				}
			}
		} while (n_known < known_locations.size)
		val curInstructions = instructions.toSet()
		for (i in curInstructions) {
			val s = i.split(' ')
			if (s[2] == "between") {
				if (known_locations.contains(s[0])) {
					if (vars.getValue(s[3]) != 2 || vars.getValue(s[5]) != 2) {
						continue
					}
					location = known_locations.getValue(s[0])
					known_locations.put(s[3], location)
					known_locations.put(s[5], location)
					instructions.remove(i)
					continue
				}
				if (known_locations.contains(s[3])) {
					if (vars.getValue(s[0]) != 2 || vars.getValue(s[5]) != 2) {
						continue
					}
					location = known_locations.getValue(s[3])
					known_locations.put(s[0], location)
					known_locations.put(s[5], location)
					instructions.remove(i)
					continue
				}
				if (known_locations.contains(s[5])) {
					if (vars.getValue(s[0]) != 2 || vars.getValue(s[3]) != 2) {
						continue
					}
					location = known_locations.getValue(s[5])
					known_locations.put(s[0], location)
					known_locations.put(s[3], location)
					instructions.remove(i)
					continue
				}
			}
		}
		if (prev_n_known == n_known) {
			vars = mutableMapOf<String, Int>()
			for (inst in instructions) {
				println(inst)
				val s = inst.split(' ')
				if (s[2] == "at") {
					vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
				} else if (s[2] == "between") {
					vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
					vars.put(s[3], vars.getOrDefault(s[3], 0)+1)
					vars.put(s[5], vars.getOrDefault(s[5], 0)+1)
				} else {
					vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
					vars.put(s[4], vars.getOrDefault(s[4], 0)+1)
				}
			}
			for (v in vars.keys) {
				if (known_locations.contains(v)) {
					val loc = known_locations.getValue(v)
					println("$v is at +${loc.first},+${loc.second}")
				}
			}
			return Pair(0, 0)
		}
	}
	return known_locations.getValue(name)
}

fun find_location(name: String, instructions: MutableMap<String, String>, known_locations: MutableMap<String, Pair<Int, Int>>) : Pair<Int, Int> {
	if (known_locations.containsKey(name)) {
		return known_locations.getValue(name)
	}
	var location = Pair(0, 0)
	val s = instructions.getValue(name).split(" ")
	if (s[2] == "at") {
		val s_pos = s[3].split(",")
		location = Pair(s_pos[0].toInt(), s_pos[1].toInt())
	} else if (s[2] == "between") {
		location = find_location(s[3], instructions, known_locations)
		val location2 = find_location(s[5], instructions, known_locations)
		location = Pair((location.first + location2.first) / 2, (location.second + location2.second) / 2)
	} else {
		location = find_location(s[4], instructions, known_locations)
		val s_delta = s[2].split(",")
		location = Pair(location.first + s_delta[0].toInt(), location.second + s_delta[1].toInt())
	}
	known_locations.put(name, location)
	return location
}

fun shorten_input(name: String, instructions: MutableSet<String>) {
	var vars = mutableMapOf<String, Int>()
	for (inst in instructions) {
		val s = inst.split(' ')
		if (s[2] == "at") {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
		} else if (s[2] == "between") {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[3], vars.getOrDefault(s[3], 0)+1)
			vars.put(s[5], vars.getOrDefault(s[5], 0)+1)
		} else {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[4], vars.getOrDefault(s[4], 0)+1)
		}
	}
	vars.put(name, 2)
	var curInstructions = setOf<String>()
	while (curInstructions.size != instructions.size) {
		curInstructions = instructions.toSet()
		val var_count = vars.size
		for (inst in curInstructions) {
			val s = inst.split(' ')
			if (s[2] == "at") {
				if (vars.getValue(s[0]) == 1) {
					instructions.remove(inst)
					vars.remove(s[0])
				}
			} else if (s[2] == "between") {
				if (
					vars.getValue(s[0]) == 1
				) {
					instructions.remove(inst)
					vars.remove(s[0])
					vars.put(s[3], vars.getValue(s[3])-1)
					vars.put(s[5], vars.getValue(s[5])-1)
					continue
				}
				if (
					vars.getValue(s[3]) == 1
				) {
					instructions.remove(inst)
					vars.remove(s[3])
					vars.put(s[0], vars.getValue(s[0])-1)
					vars.put(s[5], vars.getValue(s[5])-1)
					continue
				}
				if (
					vars.getValue(s[5]) == 1
				) {
					instructions.remove(inst)
					vars.remove(s[5])
					vars.put(s[0], vars.getValue(s[0])-1)
					vars.put(s[3], vars.getValue(s[3])-1)
					continue
				}
			} else {
				if (
					vars.getValue(s[0]) == 1
				) {
					instructions.remove(inst)
					vars.remove(s[0])
					vars.put(s[4], vars.getValue(s[4])-1)
					continue
				}
				if (
					vars.getValue(s[4]) == 1
				) {
					instructions.remove(inst)
					vars.remove(s[4])
					vars.put(s[0], vars.getValue(s[0])-1)
					continue
				}
			}
		}
	}
}

fun find_location_sage(name: String, instructions: MutableSet<String>) {
	var vars = mutableMapOf<String, Int>()
	for (inst in instructions) {
		val s = inst.split(' ')
		if (s[2] == "at") {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
		} else if (s[2] == "between") {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[3], vars.getOrDefault(s[3], 0)+1)
			vars.put(s[5], vars.getOrDefault(s[5], 0)+1)
		} else {
			vars.put(s[0], vars.getOrDefault(s[0], 0)+1)
			vars.put(s[4], vars.getOrDefault(s[4], 0)+1)
		}
	}
	for (v in vars.keys) {
		println("${v}_1 = var('${v}_1')")
		println("${v}_2 = var('${v}_2')")
	}
	println("print(solve([")
	for (inst in instructions) {
		val s = inst.split(' ')
		if (s[2] == "at") {
			val s_pos = s[3].split(',')
			println("${s[0]}_1 == ${s_pos[0]},")
		} else if (s[2] == "between") {
			println("2 * ${s[0]}_1 == ${s[3]}_1 + ${s[5]}_1,")
		} else {
			val s_pos = s[2].split(',')
			println("${s[0]}_1 == ${s[4]}_1 ${s_pos[0]},")
		}
	}
	println("], ${name}_1))")

	println("print(solve([")
	for (inst in instructions) {
		val s = inst.split(' ')
		if (s[2] == "at") {
			val s_pos = s[3].split(',')
			println("${s[0]}_2 == ${s_pos[0]},")
		} else if (s[2] == "between") {
			println("2 * ${s[0]}_2 == ${s[3]}_2 + ${s[5]}_2,")
		} else {
			val s_pos = s[2].split(',')
			println("${s[0]}_2 == ${s[4]}_2 ${s_pos[1]},")
		}
	}
	println("], ${name}_2))")
}

fun main(args: Array<String>) {
	var instructions = mutableMapOf<String, String>()
	var allInstructions = mutableSetOf<String>()
	val input = java.io.File(args[0]).forEachLine { l ->
		val s = l.split(" ")
		allInstructions.add(l)
		instructions.put(s[0], l)
	}
	var known_locations = mutableMapOf<String, Pair<Int, Int>>()
	//println(find_location("SHOVEL", instructions, known_locations))
	shorten_input("SHOVEL", allInstructions)
	find_location_sage("SHOVEL", allInstructions)
	//println(find_location2("X", allInstructions, known_locations))
}
