class Instruction(line: String) {
	val s = line.split(' ')
	val acc_factor = if (s[2] == "acc") 1 else -1
	val summand = if (acc_factor == 1) s[4].toLong() else s[2].toLong()
	val run_always = s.size == 5
	val greater = if (run_always || s[7] == ">") 1L else -1L
	val i_split_offset = (greater + 1L) / 2L
	val cmp_to: Long = if (run_always) 0L else s[8].toLong()

	override fun toString(): String {
		var ret = "acc = "
		if (acc_factor > 0) {
			ret += "acc + ${summand}"
		} else {
			ret += "${summand} - acc"
		}
		if (!run_always) {
			if (greater == 1L) {
				ret += "acc > "
			} else {
				ret += "acc < "
			}
			ret += "$cmp_to"
		}
		return ret
	}

	fun check_condition(current_acc: Long): Boolean {
		if (run_always) {
			return true
		}
		return greater * current_acc > greater * cmp_to
	}

	fun apply(current_acc: Long): Long {
		if (!check_condition(current_acc)) {
			return current_acc
		}
		return acc_factor * current_acc + summand
	}

	fun apply(range: Interval): List<Interval> {
		println(range)
		if (check_condition(range.lower) == check_condition(range.upper)) {
			if (check_condition(range.lower)) {
				val ret = listOf(range * acc_factor + summand)
				println("ret: $ret")
				return ret
			} else {
				val ret = listOf(range)
				println("ret: $ret")
				return ret
			}
		} else {
			println("$cmp_to, $greater, [${range.lower}, ${range.upper}]")
			return this.apply(Interval(range.lower, cmp_to - 1 + i_split_offset)) + this.apply(Interval(cmp_to + i_split_offset, range.upper))
		}
	}
}

data class Interval(val lower: Long, val upper: Long) {
	val l_unbounded = lower == Long.MIN_VALUE + 1
	val r_unbounded = upper == Long.MAX_VALUE - 1

	constructor(): this(Long.MIN_VALUE + 1, Long.MAX_VALUE - 1) {}
	constructor(interval: Interval): this(interval.lower, interval.upper) {}

	operator fun plus(b: Interval): Interval {
		val ret_lower = kotlin.math.min(lower, b.lower)
		val ret_upper = kotlin.math.max(upper, b.upper)
		return Interval(ret_lower, ret_upper)
	}

	fun contains(b: Long): Boolean {
		return (b >= lower && b <= upper)
	}

	operator fun plus(b: Long): Interval {
		val new_lower = if (l_unbounded) lower else lower + b
		val new_upper = if (r_unbounded) upper else upper + b
		return Interval(new_lower, new_upper)
	}

	operator fun minus(b: Long): Interval {
		val new_lower = if (l_unbounded) lower else lower - b
		val new_upper = if (r_unbounded) upper else upper - b
		return Interval(new_lower, new_upper)
	}

	operator fun times(b: Long): Interval {
		if (b == 0L) {
			return Interval(0L, 0L)
		} else if (b > 0L) {
			val new_lower = if(l_unbounded) lower else lower * b
			val new_upper = if(r_unbounded) upper else upper * b
			return Interval(new_lower, new_upper)
		} else {
			val new_lower = if(r_unbounded) upper else upper * b
			val new_upper = if(l_unbounded) lower else lower * b
			return Interval(new_upper, new_lower)
		}
	}

	operator fun times(b: Int): Interval {
		if (b == 0) {
			return Interval(0L, 0L)
		} else if (b > 0) {
			val new_lower = if(l_unbounded) lower else lower * b
			val new_upper = if(r_unbounded) upper else upper * b
			return Interval(new_lower, new_upper)
		} else {
			val new_lower = if(r_unbounded) Long.MIN_VALUE + 1 else upper * b
			val new_upper = if(l_unbounded) Long.MAX_VALUE - 1 else lower * b
			return Interval(new_lower, new_upper)
		}
	}
}

fun main(args: Array<String>) {
	var res1 = 2026L
	val instructions = mutableListOf<Instruction>()
	java.io.File(args[0]).forEachLine { l ->
		val inst = Instruction(l)
		instructions += inst
		res1 = inst.apply(res1)
	}
	println(res1)
	var ranges = mutableMapOf(Interval() to 1L)
	for (inst in instructions) {
		val cur_ranges = ranges.toMap()
		ranges = mutableMapOf<Interval, Long>()
		for ((range, count) in cur_ranges) {
			println("$range, $count")
			for (new_range in inst.apply(range)) {
				var total_count = count
				if (ranges.contains(new_range)) {
					total_count += ranges.getValue(new_range)
				}
				ranges.put(new_range, total_count)
			}
		}
		println("")
	}
	var res2 = 0L
	for ((range, count) in ranges) {
		println(range)
		if (range.contains(2026L)) {
			res2 += count
		}
	}
	println(res2)

}
