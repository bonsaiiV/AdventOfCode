fun applyOp(x : Int, op : String) : Int {
	if (op == "[bksp]") {
		return x/10
	}
	if (op == "[oct]") {
		return x.toString(8).toInt()
	}
	if (op[1] == '*') {
		return x * op[2].toString().toInt()
	}
	if (op[1] == '/') {
		return x / op[2].toString().toInt()
	}
	if (op[2] == '-') {
		val a = op[1].toString()
		val b = op[4].toString()
		return x.toString().replace(a, b).toInt()
	}
	return x * 10 + op[1].toString().toInt()
}


fun main(args: Array<String>) {
	val input = java.io.File(args[0]).readText()

	var opSet = mutableSetOf<String>()

	for ((i, op) in input.split(' ').withIndex()) {
		opSet.add(op.replace("\\s".toRegex(), ""))
	}

	var valArr = Array<MutableSet<Int>>(4) {_ -> mutableSetOf<Int>()}
	valArr[0].add(0)

	for (i in 1..3) {
		for (curVal in valArr[i-1]) {
			valArr[i].add(curVal)
			for (op in opSet) {
				val tmp = applyOp(curVal, op)
				valArr[i].add(tmp)
			}
		}
	}
	var res1 = 0
	for (curVal in valArr[3]) {
		res1 += curVal
	}

	var allVals = mutableSetOf(0)
	var newVals = mutableSetOf(0)
	while (newVals.size > 0) {
		var prevNewVals = newVals.toSet()
		newVals = mutableSetOf<Int>()
		for (curVal in prevNewVals) {
			for (op in opSet) {
				val newVal = applyOp(curVal, op)
				if (!allVals.contains(newVal) && newVal < 10000) {
					allVals.add(newVal)
					newVals.add(newVal)
				}
			}
		}
	}

	var res2 = 0
	for (curVal in allVals) {
		res2 += curVal
	}
	println(res1)
	println(res2)
}
