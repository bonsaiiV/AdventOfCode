enum class Direction {
	NORTH, SOUTH, WEST, EAST
}

fun dirToPos(dir: Direction): Position {
	when (dir) {
		Direction.NORTH -> return Position(0, -1)
		Direction.SOUTH -> return Position(0, 1)
		Direction.WEST -> return Position(-1, 0)
		Direction.EAST -> return Position(1, 0)
	}
}


class Position(val x: Int, val y: Int) {
	operator fun plus(b: Position): Position {
		return Position(x + b.x, y + b.y)
	}
	operator fun plus(b: Direction): Position {
		return this + dirToPos(b)
	}
	override fun toString(): String {
		return "($x, $y)"
	}
	override fun equals(other: Any?): Boolean {
		return Pair(x, y) == other
	}
	override fun hashCode(): Int {
		return Pair(x, y).hashCode()
	}
}

fun find_positions(grid: List<List<Char>>, sym: Char): Set<Position> {
	val ret = mutableSetOf<Position>()
	for (y in 0..grid.size-1) {
		for (x in 0..grid[0].size-1) {
			if (grid[y][x] == sym)
			ret += Position(x, y)
		}
	}
	return ret.toSet()
}

class Board(val grid: List<List<Char>>) {
	val height = grid.size
	val width = grid[0].size
	val robots = find_positions(grid, '@')
	val shelters = find_positions(grid, 'S')

	fun in_bounds(pos: Position): Boolean {
		return pos.x >= 0 && pos.x < height && pos.y >= 0 && pos.y < width
	}

	operator fun get(pos: Position): Char {
		return grid[pos.y][pos.x]
	}

	override fun toString(): String {
		var ret = ""
		for (y in 0..height-1) {
			for (x in 0..width-1) {
				ret += grid[y][x]
			}
			ret += '\n'
		}
		return ret
	}
	fun all_in_goal(p: Set<Position>): Boolean {
		for (pos in p) {
			if (this[pos] != 'S') {
				return false
			}
		}
		return true
	}
	fun find_closest_shelter_broadcast(s: Set<Position>): Int {
		val finishedPos = mutableSetOf<String>()
		var nextFront = mutableSetOf(s)
		var dist = 0
		while (true) {
			if (nextFront.size == 0) {
				print(this)
				return 0
			}
			val curFront = nextFront.toSet()
			nextFront = mutableSetOf<Set<Position>>()
			dist++
			for (pos in curFront) {
				finishedPos.add(pos.toString())
				for (dir in Direction.entries) {
					val next_pos = mutableSetOf<Position>()
					for (robot in pos) {
						if (this[robot + dir] == '#') {
							next_pos += robot
						} else {
							next_pos += robot + dir
						}
					}
					if (all_in_goal(next_pos)) {
						println("finished")
						return dist
					}
					if (finishedPos.contains(next_pos.toString())) {
						continue
					}
					nextFront.add(next_pos.toSet())
				}
			}
		}
	}
	fun find_closest_shelter(s: Position): Int {
		val finishedPos = mutableSetOf<String>()
		var nextFront = mutableSetOf(s)
		var dist = 0
		while (true) {
			if (nextFront.size == 0) {
				print(this)
				return 0
			}
			val curFront = nextFront.toSet()
			nextFront = mutableSetOf<Position>()
			dist++
			for (pos in curFront) {
				finishedPos.add(pos.toString())
				for (dir in Direction.entries) {
					val next_pos = pos + dir
					if (this[next_pos] == 'S') {
						return dist
					}
					if (this[next_pos] == '#') {
						continue
					}
					if (finishedPos.contains(next_pos.toString())) {
						continue
					}
					nextFront.add(next_pos)
				}
			}
		}
	}
}


fun main(args: Array<String>) {
	var lines = mutableListOf<List<Char>>()
	val boards = mutableListOf<Board>()
	val input = java.io.File(args[0]).forEachLine { l ->
		if(l == "") {
			boards.add(Board(lines.toList()))
			lines = mutableListOf<List<Char>>()
			return@forEachLine
		}
		lines.add(l.toList())
	}
	var res1 = 1.toLong()
	var res2 = 1.toLong()
	for (board in boards) {
		var sum = 0
		for (robot in board.robots) {
			sum += board.find_closest_shelter(robot)
		}
		res1 *= sum.toLong()
		res2 *= board.find_closest_shelter_broadcast(board.robots)
	}
	println(res1)
	println(res2)
}
