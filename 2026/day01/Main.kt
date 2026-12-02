fun main(args: Array<String>) {
	var counts = mutableMapOf<Int,Int>()
	java.io.File(args[0]).forEachLine {line : String ->
		val id = line.toInt()
		val count = counts.getOrDefault(id, 0)
		counts.put(id, count+1)
	}
	var res_1 = 1
	var res_2 = 1
	for (i in 1..3) {
		val most_common_id : Map.Entry<Int, Int> = counts.maxBy {e -> e.value}
		res_1 *= most_common_id.key
		counts.remove(most_common_id.key);

		val least_common_id : Map.Entry<Int, Int> = counts.minBy {e -> e.value}
		res_2 *= least_common_id.key
		counts.remove(least_common_id.key);
	}
	println(res_1)
	println(res_2)
}
