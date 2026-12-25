package com.schwarckstudio.lionfitness.domain.logic

/** Cómo acabó la app sin que nadie la cerrara. */
enum class FaultKind { Crash, Frozen, Native }

/** Dónde pasó: lo que hace falta para arreglarlo y nada de quien la usa. */
data class FaultPlace(val app: String, val android: Int, val phone: String)

object FaultReport {
    private const val MOST_FRAMES = 40
    private const val MOST_CAUSES = 5
    private const val MOST_LINES = 80

    /** El fallo y lo que lo causó. Los mensajes se quedan fuera: pueden llevar dentro una nota o el nombre de una rutina. */
    fun of(error: Throwable): String = generateSequence(error) { it.cause.takeIf { cause -> cause !== it } }.take(MOST_CAUSES).joinToString("\n") { one ->
        val frames = one.stackTrace
        val shown = frames.take(MOST_FRAMES).joinToString("\n") { "    at ${it.className}.${it.methodName}:${it.lineNumber}" }
        listOfNotNull(one.javaClass.name, shown.ifEmpty { null }, "    … ${frames.size - MOST_FRAMES} más".takeIf { frames.size > MOST_FRAMES }).joinToString("\n")
    }

    /** De lo que apunta Android cuando la app se queda parada, solo lo que hacía el hilo principal: el resto son cientos de líneas. */
    fun mainThread(trace: String): String {
        val lines = trace.lines()
        val from = lines.indexOfFirst { it.startsWith("\"main\"") }
        val part = if (from >= 0) lines.drop(from).takeWhile { it.isNotBlank() } else lines.filter { it.isNotBlank() }
        return part.filterNot { it.trimStart().startsWith("|") }.take(MOST_LINES).joinToString("\n")
    }

    /** Lo que se manda, tal cual se enseña antes. */
    fun text(kind: FaultKind, where: FaultPlace, at: String, trace: String): String = "LionFitness ${where.app}\nAndroid ${where.android}, ${where.phone}\n$at, ${kind.name}\n\n$trace"
}
