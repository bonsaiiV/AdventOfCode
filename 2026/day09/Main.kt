enum class Direction {
	NORTH, SOUTH, WEST, EAST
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
}

fun dirToPos(dir: Direction): Position {
	when (dir) {
		Direction.NORTH -> return Position(0, -1)
		Direction.SOUTH -> return Position(0, 1)
		Direction.WEST -> return Position(-1, 0)
		Direction.EAST -> return Position(1, 0)
	}
}

fun cost(shape: Char, pos: Position): Int {
	val costs = mapOf(
		'#' to 0,
		'.' to 0,
		'|' to 2,
		'-' to 3,
		'F' to 5,
		'7' to 7,
		'L' to 11,
		'J' to 13,
	)
	return costs.getValue(shape) * (1 + pos.y + 1000 * pos.x)
}

fun count_blockers(l: MutableList<MutableList<Char>>): Int {
	var ret = 0
	for (y in 0..l.size-1) {
		for (x in 0..l[0].size-1) {
			if (l[y][x] == '#') {
				ret++
			}
		}
	}
	return ret
}

class Board(val grid: MutableList<MutableList<Char>>) {
	val height = grid.size
	val width = grid[0].size
	val n_blocked = count_blockers(grid)
	val n_cells = width * height - n_blocked
	val connections = mapOf(
		'|' to listOf(Direction.NORTH, Direction.SOUTH),
		'-' to listOf(Direction.WEST, Direction.EAST),
		'F' to listOf(Direction.SOUTH, Direction.EAST),
		'7' to listOf(Direction.SOUTH, Direction.WEST),
		'L' to listOf(Direction.NORTH, Direction.EAST),
		'J' to listOf(Direction.NORTH, Direction.WEST),
		'#' to listOf<Direction>(),
	)

	fun is_hc(): Boolean {
		var pos = Position(1, 0)

		var n_visited = 1;
		var last = Direction.EAST
		while (pos.x != 0 || pos.y != 0) {
			var next = opposite(last)
			for (dir in connections.getValue(this[pos])) {
				if (dir != opposite(last)) {
					next = dir
				}
			}
			pos += next
			last = next
			n_visited++
		}
		return n_visited == n_cells
	}

	fun is_loop(p_pos: Position): Boolean {
		var pos = p_pos
		var last = Direction.EAST
		do {
			var next = opposite(last)
			val shape = this[pos]
			if (shape == '.') {
				return false
			}
			for (dir in connections.getValue(shape)) {
				if (dir != opposite(last)) {
					next = dir
				}
			}
			pos += next
			last = next
		} while (pos.x != p_pos.x || pos.y != p_pos.y)
		return true
	}
	fun get_constraints(pos: Position): Pair<Set<Direction>, Set<Direction>> {
		var connected = mutableSetOf<Direction>()
		var blocked = mutableSetOf<Direction>()
		for (dir in Direction.entries) {
			if (!this.in_bounds(pos + dir)) {
				blocked.add(dir)
				continue
			}
			val shape = this[pos + dir]
			if (shape == '.') {
				continue
			}
			if (connections.getValue(shape).contains(opposite(dir))) {
				connected.add(dir)
			} else {
				blocked.add(dir)
			}
		}
		return Pair(connected, blocked)
	}

	fun in_bounds(pos: Position): Boolean {
		return pos.x >= 0 && pos.x < height && pos.y >= 0 && pos.y < width
	}
	operator fun get(pos: Position): Char {
		return grid[pos.y][pos.x]
	}
	operator fun set(pos: Position, shape: Char) {
		grid[pos.y][pos.x] = shape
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
	fun get_cost(): Long {
		var ret = 0.toLong()
		for (y in 0..height-1) {
			for (x in 0..width-1) {
				ret += cost(grid[y][x], Position(x, y)).toLong()
			}
		}
		return ret
	}
	fun check_positions(p_to_check: Set<Position>) {
		var to_check = p_to_check.toMutableSet()
		while (to_check.size > 0) {
			val cur_to_check = to_check.toSet()
			to_check = mutableSetOf<Position>()
			for (pos in cur_to_check) {
				if (!this.in_bounds(pos)) {
					continue
				}
				if (this[pos] != '.') {
					continue
				}
				val constraints = get_constraints(pos)
				if (constraints.first.size < 2 && constraints.second.size < 2) {
					continue
				}
				if (constraints.first.size == 2) {
					this[pos] = get_shape_by_connections(constraints.first)
				} else {
					this[pos] = get_shape_by_blockers(constraints.second)
				}
				to_check.add(pos + Direction.NORTH)
				to_check.add(pos + Direction.WEST)
				to_check.add(pos + Direction.SOUTH)
				to_check.add(pos + Direction.EAST)
			}
		}
	}
	fun get_open_positions(): List<Position> {
		var ret = mutableListOf<Position>()
		for (y in 0..height-1) {
			for (x in 0..width-1) {
				if (grid[y][x] == '.') {
					ret.add(Position(x, y))
				}
			}
		}
		return ret.toList()
	}
}

fun opposite(dir: Direction): Direction {
	when (dir) {
		Direction.NORTH -> return Direction.SOUTH
		Direction.SOUTH -> return Direction.NORTH
		Direction.WEST -> return Direction.EAST
		Direction.EAST -> return Direction.WEST
	}
}


fun get_shape_by_connections(connections: Set<Direction>): Char {
	val matcher: Map<Set<Direction>, Char> = mapOf(
		setOf(Direction.NORTH, Direction.SOUTH) to '|',
		setOf(Direction.WEST, Direction.EAST) to '-',
		setOf(Direction.EAST, Direction.SOUTH) to 'F',
		setOf(Direction.WEST, Direction.SOUTH) to '7',
		setOf(Direction.NORTH, Direction.EAST) to 'L',
		setOf(Direction.WEST, Direction.NORTH) to 'J'
	)
	return matcher.getValue(connections)
}

fun get_shape_by_blockers(blockers: Set<Direction>): Char {
	val matcher: Map<Set<Direction>, Char> = mapOf(
		setOf(Direction.NORTH, Direction.SOUTH) to '-',
		setOf(Direction.WEST, Direction.EAST) to '|',
		setOf(Direction.EAST, Direction.SOUTH) to 'J',
		setOf(Direction.WEST, Direction.SOUTH) to 'L',
		setOf(Direction.NORTH, Direction.EAST) to '7',
		setOf(Direction.WEST, Direction.NORTH) to 'F'
	)
	return matcher.getValue(blockers)
}

fun back_trace(board: Board, open_pos: List<Position>, i: Int): Boolean {
	if (i == open_pos.size) {
		return board.is_hc()
	}
	val connections = mapOf(
		'|' to listOf(Direction.NORTH, Direction.SOUTH),
		'-' to listOf(Direction.WEST, Direction.EAST),
		'F' to listOf(Direction.SOUTH, Direction.EAST),
		'7' to listOf(Direction.SOUTH, Direction.WEST),
		'L' to listOf(Direction.NORTH, Direction.EAST),
		'J' to listOf(Direction.NORTH, Direction.WEST),
	)
	val blockers = mapOf(
		'-' to listOf(Direction.NORTH, Direction.SOUTH),
		'|' to listOf(Direction.WEST, Direction.EAST),
		'J' to listOf(Direction.SOUTH, Direction.EAST),
		'L' to listOf(Direction.SOUTH, Direction.WEST),
		'7' to listOf(Direction.NORTH, Direction.EAST),
		'F' to listOf(Direction.NORTH, Direction.WEST),
	)
	val pos = open_pos[i]
	val constraints = board.get_constraints(pos)
	for (shape in arrayOf('-', '|', 'F', '7', 'L', 'J')) {
		if (!connections.getValue(shape).containsAll(constraints.first)) {
			continue
		}
		if (!blockers.getValue(shape).containsAll(constraints.second)) {
			continue
		}
		board[pos] = shape
		if (constraints.first.size == 2 && board.is_loop(pos)) {
			if (i == open_pos.size - 1) {
				return true
			}
			board[pos] = '.'
			return false
		}
		if (back_trace(board, open_pos, i+1)) {
			return true
		}
	}
	board[pos] = '.'
	return false
}

fun main(args: Array<String>) {
	var lines = mutableListOf<MutableList<Char>>()
	val input = java.io.File(args[0]).forEachLine { l ->
		lines.add(l.toMutableList())
	}
	val board = Board(lines)
	var replacement_candidates = setOf<Pair<Int, Int>>()
	var to_check = mutableSetOf<Position>()
	for (y in 0..board.height-1) {
		for (x in 0..board.width-1) {
			val pos = Position(x, y)
			if (board[pos] != '.') {
				continue
			}
			val constraints = board.get_constraints(pos)
			if (constraints.first.size < 2 && constraints.second.size < 2) {
				continue
			}
			if (constraints.first.size == 2) {
				board[pos] = get_shape_by_connections(constraints.first)
			} else {
				board[pos] = get_shape_by_blockers(constraints.second)
			}
			to_check.add(pos + Direction.NORTH)
			to_check.add(pos + Direction.WEST)
		}
	}
	board.check_positions(to_check)
	println(board.get_cost())
	to_check = mutableSetOf<Position>()
	val open_pos = board.get_open_positions()
	println(back_trace(board, open_pos, 0))
	board.check_positions(to_check)
	println(board)
	println(board.get_cost())
}
