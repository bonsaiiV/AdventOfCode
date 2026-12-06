import kotlin.math.abs

fun get_distance(start: Int, target: Int, edges: MutableMap<Int,MutableList<Int>>) : Int {
	if (start == target) {
		return 0
	}
	var finishedIds = mutableSetOf(start)
	var nextFront = mutableSetOf(start)
	var dist = 1
	while (true) {
		val curFront = nextFront.toSet()
		nextFront = mutableSetOf<Int>()
		for (id in curFront) {
			for (n in edges.getValue(id)) {
				if (finishedIds.contains(n)) {
					continue
				}
				if (n == target) {
					return dist
				}
				nextFront.add(n)
				finishedIds.add(n)
			}
		}
		dist++
	}
}

fun main(args: Array<String>) {
	var allIds = mutableSetOf<Int>()
	var edges = mutableMapOf<Int, MutableList<Int>>()
	val input = java.io.File(args[0]).forEachLine { l ->
		val s = l.split("-")
		val first = s[0].toInt()
		var neighbors_f = edges.getOrPut(first) {mutableListOf<Int>()}
		allIds.add(first)
		for (second in s[1].split(",")) {
			allIds.add(second.toInt())
			neighbors_f.add(second.toInt())

			var neighbors_s = edges.getOrPut(second.toInt()) {mutableListOf<Int>()}
			neighbors_s.add(first)
		}
	}
	var finishedIds = mutableSetOf<Int>()
	var nextLayer = mutableSetOf<Int>()
	for ((id, neighbors) in edges) {
		if (neighbors.size < 4) {
			finishedIds.add(id)
			nextLayer.add(id)
		}
	}
	while (nextLayer.size > 1) {
		val curLayer = nextLayer.toSet()
		nextLayer = mutableSetOf<Int>()
		for (id in curLayer) {
			for (n in edges.getValue(id)) {
				if (finishedIds.contains(n)) {
					continue
				}
				nextLayer.add(n)
				finishedIds.add(n)
			}
		}
	}
	for (final_id in nextLayer) {
		println(final_id)
	}
	val pos1 = Pair(47, 30)
	val pos2 = Pair(29, 59)
	val pos3 = Pair(56, 35)
	val realdist12 = abs(pos1.first-pos2.first) + abs(pos1.second-pos2.second)
	val edgedist12 = get_distance(1, 2, edges)
	val edgelength = realdist12/edgedist12

	// first attempt: triangulation
	// does not work under l_1 metric
	var candidates = mutableSetOf<Pair<Int, Int>>()
	val dist1 = get_distance(1, 770, edges)
	for (dx in 0..dist1) {
		val dy = dist1-dx
		candidates.add(Pair(pos1.first + dx, pos1.second + dy))
		candidates.add(Pair(pos1.first + dx, pos1.second - dy))
		candidates.add(Pair(pos1.first - dx, pos1.second + dy))
		candidates.add(Pair(pos1.first - dx, pos1.second - dy))
	}
	val dist2 = get_distance(2, 770, edges)
	val dist3 = get_distance(3, 770, edges)
	for (pos_c in candidates) {
		val d2 = abs(pos2.first-pos_c.first) + abs(pos2.second-pos_c.second)
		val d3 = abs(pos3.first-pos_c.first) + abs(pos3.second-pos_c.second)
		if (d2 == dist2 && d3 == dist3) {
			println("(${pos_c.first}, ${pos_c.second})")
		}
	}

	// create grid starting from single corner
	// use distance to another corner to know, where the line continues
	var corners = mutableListOf<Int>()
	for (id in allIds) {
		if (edges.getValue(id).size == 2) {
			corners.add(id)
		}
	}
	val first_corner = corners[0]
	var opposite_corner = corners[1]
	var opposite_corner_dist = get_distance(opposite_corner, first_corner, edges)
	val c_dist2 = get_distance(corners[2], first_corner, edges)
	if (c_dist2 < opposite_corner_dist) {
		opposite_corner_dist = c_dist2
		opposite_corner = corners[2]
	}

	val c_dist3 = get_distance(corners[3], first_corner, edges)
	if (c_dist3 < opposite_corner_dist) {
		opposite_corner_dist = c_dist3
		opposite_corner = corners[3]
	}

	var lines = mutableListOf<List<Int>>()
	finishedIds = mutableSetOf<Int>()
	var nextLineStart = first_corner
	var nextLineStart_dist = get_distance(nextLineStart, opposite_corner, edges)
	var first_line = mutableListOf<Int>()
	while (finishedIds.size < allIds.size) {
		var line = mutableListOf(nextLineStart)
		var cur_id = nextLineStart
		var cur_id_dist = nextLineStart_dist
		for (n in edges.getValue(cur_id)) {
			if (finishedIds.contains(n)) {
				continue
			}
			val n_dist = get_distance(n, opposite_corner, edges)
			if (n_dist > cur_id_dist) {
				nextLineStart = n
				nextLineStart_dist = n_dist
			}
		}
		while (true) {
			var next_id = cur_id
			var next_id_dist = cur_id_dist
			for (n in edges.getValue(cur_id)) {
				if (finishedIds.contains(n)) {
					continue
				}
				val n_dist = get_distance(n, opposite_corner, edges)
				if (n_dist < cur_id_dist) {
					next_id = n
					next_id_dist = n_dist
					break
				}
			}
			finishedIds.add(cur_id)
			if (next_id == cur_id) {
				break
			}
			line.add(next_id)
			cur_id = next_id
			cur_id_dist = next_id_dist
		}
		lines.add(line)
	}
	var grid_pos = mutableMapOf<Int, Pair<Int, Int>>()
	val interesting_ids = setOf(1, 2, 3, 2026)
	for (y in 0..lines.size-1) {
		var line = lines[y]
		for (x in 0..line.size-1) {
			val id = line[x]
			if (interesting_ids.contains(id)) {
				grid_pos.put(id, Pair(x, y))
			}
		}
	}
	val d12 = Pair(pos1.first - pos2.first, pos1.second - pos2.second)
	val d12_in_grid = Pair(grid_pos.getValue(1).first - grid_pos.getValue(2).first, grid_pos.getValue(1).second - grid_pos.getValue(2).second)
	println("${d12}: ${d12_in_grid}")
	// use offset in grid to calculate the position
	// flipping is done based on previous print
	println("${pos1.first - edgelength * (grid_pos.getValue(2026).second-grid_pos.getValue(1).second)}")
	println("${pos1.second + edgelength * (grid_pos.getValue(2026).first-grid_pos.getValue(1).first)}")
}
