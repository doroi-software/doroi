import java.io.File

class DoroiError(message: String) : Exception(message)

class Doroi(private val out: (String) -> Unit = ::println) {
    private val vars = mutableMapOf<String, Any>()

    fun run(source: String) {
        source.lines().forEachIndexed { i, raw ->
            try {
                runLine(raw)
            } catch (e: DoroiError) {
                out("Line ${i + 1}: ${e.message}")
                return
            }
        }
    }

    private fun runLine(raw: String) {
        val tokens = lex(raw)
        if (tokens.isEmpty()) return
        if (raw.first().isWhitespace()) throw DoroiError("unexpected indentation")
        when {
            tokens[0] == "say" -> out(eval(tokens.drop(1)).toString())
            tokens.size > 1 && tokens[1] == "=" && isName(tokens[0]) ->
                vars[tokens[0]] = eval(tokens.drop(2))
            else -> throw DoroiError("I don't understand '${raw.trim()}'")
        }
    }

    // Lexer: split a line into words, numbers, text and symbols
    private fun lex(line: String): List<String> {
        val pattern = Regex("""\s+|#.*|("[^"]*"|\d+|[\p{L}_][\p{L}\p{M}\p{N}_]*|[=+])|(.)""")
        return pattern.findAll(line).mapNotNull { m ->
            if (m.groups[2] != null) throw DoroiError("unexpected character '${m.value}'")
            m.groups[1]?.value
        }.toList()
    }

    private fun isName(t: String) = (t[0].isLetter() || t[0] == '_') && t != "say"

    // value (+ value)*
    private fun eval(tokens: List<String>): Any {
        if (tokens.size % 2 == 0) throw DoroiError("a value is missing")
        var result = value(tokens[0])
        for (i in 1 until tokens.size step 2) {
            if (tokens[i] != "+") throw DoroiError("expected '+'")
            val next = value(tokens[i + 1])
            val left = result
            result = if (left is Long && next is Long) left + next else "$left$next"
        }
        return result
    }

    private fun value(t: String): Any = when {
        t.startsWith("\"") -> t.substring(1, t.length - 1)
        t[0].isDigit() -> t.toLongOrNull() ?: throw DoroiError("number is too big")
        isName(t) -> vars[t] ?: throw DoroiError("'$t' has no value yet")
        else -> throw DoroiError("unexpected '$t'")
    }
}

fun main(args: Array<String>) {
    if (args.isEmpty()) println("Usage: doroi file.drx")
    else Doroi().run(File(args[0]).readText())
}
