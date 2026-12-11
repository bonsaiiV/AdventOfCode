class Instruction(line: String) {
	val s = line.split(' ')
	val acc_factor = if (s[2] == "acc") 1 else -1
	val summand = if (acc_factor == 1) s[4].toLong() else s[2].toLong()
	val run_always = s.size == 5
	val greater = if (run_always || s[7] == ">") 1L else -1L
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

	fun apply(current_acc: CountResult): CountResult {
		if (!check_condition(current_acc.value)) {
			return current_acc
		}
		return current_acc * acc_factor + summand
	}

	fun reverse(acc: Long): Set<Long> {
		val ret = mutableSetOf<Long>()
		if (!check_condition(acc)) {
			ret += acc
		}
		val prev = acc_factor * (acc - summand)
		if (check_condition(prev)) {
			ret += prev
		}
		return ret
	}
}

data class Interval(val lower: Long, val upper: Long, val count: Long) {

	constructor(acc: Long): this(acc, acc, 1) {}
	constructor(): this(0, 0, 0) {}
	constructor(interval: Interval): this(interval.lower, interval.upper, interval.count) {}

	operator fun plus(b: Interval): Interval {
		if (b.count == 0L) {
			return Interval(this)
		}
		if (count == 0L) {
			return Interval(b)
		}
		val ret_lower = kotlin.math.min(lower, b.lower)
		val ret_upper = kotlin.math.max(upper, b.upper)
		val ret_count = count + b.count
		return Interval(ret_lower, ret_upper, ret_count)
	}

	fun contains(b: CountResult): Boolean {
		return (b.cmp(lower) != b.cmp(upper))
	}

	operator fun plus(b: Long): Interval {
		return Interval(lower + b, upper + b, count)
	}

	operator fun minus(b: Long): Interval {
		return Interval(lower - b, upper - b, count)
	}

	operator fun times(b: Long): Interval {
		if (b >= 0L) {
			return Interval(lower * b, upper * b, count)
		} else {
			return Interval(upper * b, lower * b, count)
		}
	}

	operator fun times(b: Int): Interval {
		if (b >= 0) {
			return Interval(lower * b, upper * b, count)
		} else {
			return Interval(upper * b, lower * b, count)
		}
	}
}

fun count_starts(instructions: List<Instruction>, i: Int, acc: Long): Long {
	if (i < 0) {
		return 1
	}
	var ret = 0L
	for (prev in instructions[i].reverse(acc)) {
		ret +=count_starts(instructions, i -1, prev)
	}
	return ret
}

data class CountResult(val success: Boolean, val value: Long, val factor: Long) {
	constructor(value: Long): this(true, value, 1) {}

	operator fun plus(b: CountResult): CountResult {
		if (!success) {
			return CountResult(false, value, factor)
		}
		if (!b.success) {
			return CountResult(false, b.value, b.factor)
		}
		return CountResult(value + b.value)
	}

	fun cmp(b: Long): Boolean {
		return b * factor > value * factor
	}

	operator fun plus(b: Long): CountResult {
		return CountResult(success, value + b, factor)
	}

	operator fun minus(b: Long): CountResult {
		return CountResult(success, value - b, factor)
	}

	operator fun times(b: Long): CountResult {
		return CountResult(success, value * b, factor)
	}

	operator fun times(b: Int): CountResult {
		return CountResult(success, value * b, factor)
	}
}

fun count_starts_interval(instructions: List<Instruction>, i: Int,  range: Interval): CountResult {
	//println(range)
	if (i < 0) {
		return CountResult(range.count)
	}
	val inst = instructions[i]
	var all = Interval()
	val cmp_sym = if (inst.greater == 1L) '>' else '<'
	//println("\t${cmp_sym}${inst.cmp_to}")
	if (inst.check_condition(range.lower) != inst.check_condition(range.upper)) {
		return CountResult(false, inst.cmp_to, inst.greater)
	}
	if (!inst.check_condition(range.lower)) {
		all += range
	}
	val prev = (range - inst.summand) * inst.acc_factor
	if (inst.check_condition(prev.lower) != inst.check_condition(prev.upper)) {
		return CountResult(false, inst.apply(inst.cmp_to), inst.greater)
	}
	if (inst.check_condition(prev.lower)) {
		all += prev
	}
	if (all.count == 0L) {
		return CountResult(0)
	}
	val res = count_starts_interval(instructions, i-1, all)
	if (res.success) {
		return res
	}

	if (prev.contains(res)) {
		return inst.apply(res)
	}
	if (range.contains(res)) {
		return res
	}
	return count_starts_interval(instructions, i-1, range) + count_starts_interval(instructions, i-1, prev)
}


fun main(args: Array<String>) {
	var res = 2026L
	val instructions = mutableListOf<Instruction>()
	java.io.File(args[0]).forEachLine { l ->
		val inst = Instruction(l)
		instructions += inst
		res = inst.apply(res)
	}
	println(res)
	var range = Interval(2026L)
	println(count_starts_interval(instructions, instructions.size - 1, range))
	println(count_starts(instructions, instructions.size - 1, 2026L))
}
