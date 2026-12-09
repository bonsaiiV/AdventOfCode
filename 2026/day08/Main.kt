import kotlin.math.abs

fun pump_password(pw: String, n: Int): String {
	var ret = pw
	for (i in 1..n) {
		ret = "${ret}${pw[2 * n - i -1]}"
	}
	return ret
}

fun get_n(pos: Long): Long {
	return kotlin.math.ceil(kotlin.math.sqrt(2*pos+0.25) - 0.5).toLong()
}

fun find_pw(initial_pw: String, p_start: Long, p_end: Long): String {
	var res = ""
	val i_pw_length = initial_pw.length
	var pw = initial_pw
	var n = 1
	while (pw.length < 2 * i_pw_length) {
		pw = pump_password(pw, n)
		n++
	}
	for (pos in p_start..p_end-1) {
		var index = pos
		while (index >= 2 * i_pw_length) {
			var n = get_n(index - i_pw_length)
			val j = (n + 1) *n / 2 - (index - i_pw_length)
			index = n + j
		}
		res = "${res}${pw[index.toInt()-1]}"
	}
	return res
}

fun main(args: Array<String>) {
	var lines = mutableListOf<String>()
	val input = java.io.File(args[0]).forEachLine { l ->
		val s = l.split(": ")
		lines.add(s[1])
	}
	val offset = lines[1].toInt()
	val length = lines[2].toInt()
	var n = 1
	var pw = lines[0]
	while (pw.length < offset + length) {
		pw = pump_password(pw, n)
		n++
	}
	println(pw.substring(offset-1, offset+length-1))
	pw = lines[0]
	val start = offset + 100000000000000
	println(find_pw(pw, start, start+length))
}
