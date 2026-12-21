package de.joerg_ruedenauer.dsa.reise

import java.util.zip.GZIPInputStream

/** Liest eine gzip-komprimierte Referenzdatei aus den Test-Ressourcen als Zeilen mit '|'-getrennten Feldern. */
fun readGolden(resource: String): List<List<String>> {
    val stream = Thread.currentThread().contextClassLoader!!.getResourceAsStream(resource)
        ?: error("Ressource $resource fehlt")
    return GZIPInputStream(stream).bufferedReader(Charsets.UTF_8).useLines { lines ->
        lines.filter { it.isNotBlank() }.map { it.split("|") }.toList()
    }
}
