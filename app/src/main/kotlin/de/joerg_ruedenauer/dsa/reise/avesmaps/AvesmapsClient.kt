package de.joerg_ruedenauer.dsa.reise.avesmaps

import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/** Fehler bei der Routensuche; [message] ist ein deutscher Text für die Anzeige. */
class AvesmapsException(override val message: String) : Exception(message)

/** Die Suche wurde abgebrochen, während auf einen neuen Versuch gewartet wurde. */
class AvesmapsCancelledException : Exception()

/** Rohe HTTP-Antwort, damit sich der Client ohne Netz testen lässt. */
class HttpAnswer(val status: Int, val body: String, val retryAfter: String? = null)

/**
 * Routensuche über die Entwickler-API von avesmaps.de (`GET /api/v1/route`, Fassung 1, siehe
 * https://avesmaps.de/api/v1/openapi.json). Die Aufrufe blockieren und dürfen nicht im
 * Haupt-Thread laufen.
 *
 * Bei 429 und 503 wartet der Client die Sekunden aus `Retry-After` ab und versucht es höchstens
 * [MAX_RETRIES]-mal erneut, so wie es die Dokumentation von avesmaps.de verlangt; längere
 * Wartezeiten meldet er als Fehler, statt die Oberfläche lange zu blockieren.
 */
class AvesmapsClient(
    private val userAgent: String = DEFAULT_USER_AGENT,
    private val transport: (url: String, userAgent: String) -> HttpAnswer = ::httpGet,
    private val sleep: (millis: Long) -> Unit = Thread::sleep,
    private val now: () -> Long = System::currentTimeMillis,
) {

    /**
     * Sucht eine Route von [from] nach [to] über die erlaubten Wegarten [ways].
     * [onWait] wird vor jeder Wartepause mit den Sekunden aufgerufen; [isCancelled] wird während
     * des Wartens jede Sekunde geprüft.
     *
     * @throws AvesmapsException mit einer deutschen Meldung
     * @throws AvesmapsCancelledException wenn [isCancelled] während des Wartens true wurde
     */
    fun getRoute(
        from: String,
        to: String,
        ways: Set<Wegart>,
        onWait: (seconds: Int) -> Unit = {},
        isCancelled: () -> Boolean = { false },
    ): RouteAnswer {
        if (ways.isEmpty()) throw AvesmapsException(Messages.NO_WAYS_ALLOWED)
        val url = buildUrl(from, to, ways)
        var retries = 0
        while (true) {
            val answer = try {
                transport(url, userAgent)
            } catch (_: SocketTimeoutException) {
                throw AvesmapsException(Messages.TIMEOUT)
            } catch (_: IOException) {
                throw AvesmapsException(Messages.NO_CONNECTION)
            }
            when (answer.status) {
                HttpURLConnection.HTTP_OK -> return parseRoute(answer.body)
                HTTP_TOO_MANY_REQUESTS, HttpURLConnection.HTTP_UNAVAILABLE -> {
                    val seconds = waitSeconds(answer)
                    if (retries >= MAX_RETRIES || seconds > MAX_WAIT_SECONDS) {
                        throw AvesmapsException(Messages.busy(answer.status, seconds))
                    }
                    retries++
                    onWait(seconds)
                    repeat(seconds) {
                        if (isCancelled()) throw AvesmapsCancelledException()
                        sleep(1000)
                    }
                    if (isCancelled()) throw AvesmapsCancelledException()
                }
                else -> throw errorFor(answer, from, to)
            }
        }
    }

    /** Wartezeit in Sekunden für 429/503, oder ein Fehler, wenn ein neuer Versuch nicht hilft. */
    private fun waitSeconds(answer: HttpAnswer): Int {
        val error = readError(answer.body)
        if (answer.status == HttpURLConnection.HTTP_UNAVAILABLE && answer.retryAfter == null) {
            // ohne Retry-After und mit details.grund = zu_aufwendig hilft ein neuer Versuch nicht
            if (error?.details?.optString("grund") == "zu_aufwendig") throw AvesmapsException(Messages.TOO_COMPLEX)
            throw AvesmapsException(Messages.UNAVAILABLE)
        }
        // 429 kommt vom Webserver; fehlt Retry-After, kurz warten
        return parseRetryAfter(answer.retryAfter) ?: DEFAULT_WAIT_SECONDS
    }

    /** `Retry-After` als Sekunden oder als HTTP-Datum; null, wenn nicht lesbar. */
    private fun parseRetryAfter(value: String?): Int? {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return null
        text.toIntOrNull()?.let { return it.coerceAtLeast(1) }
        return try {
            val format = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US)
            format.timeZone = TimeZone.getTimeZone("GMT")
            val millis = format.parse(text)!!.time - now()
            ((millis + 999) / 1000).toInt().coerceAtLeast(1)
        } catch (_: ParseException) {
            null
        }
    }

    private class ApiError(val code: String, val details: JSONObject?)

    /** Fehlerformat `{ "error": { "code", "message", "details"? } }`; null, wenn der Rumpf anders aussieht. */
    private fun readError(body: String): ApiError? = try {
        val error = JSONObject(body).getJSONObject("error")
        ApiError(error.getString("code"), error.optJSONObject("details"))
    } catch (_: JSONException) {
        null
    }

    private fun errorFor(answer: HttpAnswer, from: String, to: String): AvesmapsException {
        val error = readError(answer.body)
        val message = when {
            answer.status == HttpURLConnection.HTTP_NOT_FOUND && error?.code == "place_not_found" ->
                when (error.details?.optString("feld")) {
                    "von" -> Messages.unknownStart(from)
                    "nach" -> Messages.unknownEnd(to)
                    else -> Messages.UNKNOWN_PLACE
                }
            answer.status == HttpURLConnection.HTTP_BAD_REQUEST -> Messages.INVALID_REQUEST
            answer.status == HttpURLConnection.HTTP_GONE -> Messages.API_GONE
            answer.status == HTTP_UNPROCESSABLE -> Messages.TOO_LARGE
            answer.status >= 500 -> Messages.serverError(answer.status)
            else -> Messages.unexpectedStatus(answer.status)
        }
        return AvesmapsException(message)
    }

    companion object {
        const val BASE_URL = "https://avesmaps.de/api/v1"
        const val DEFAULT_USER_AGENT = "DSA-Reise (Android; +https://github.com/JoergRue/dsa-reise)"

        const val MAX_RETRIES = 2
        const val MAX_WAIT_SECONDS = 30
        const val DEFAULT_WAIT_SECONDS = 5

        private const val HTTP_TOO_MANY_REQUESTS = 429
        private const val HTTP_UNPROCESSABLE = 422
        private const val TIMEOUT_MS = 20_000

        /** User-Agent mit Versionsnummer, wie von avesmaps.de erbeten (Werkzeug und Kontakt). */
        fun userAgent(versionName: String?): String =
            if (versionName.isNullOrEmpty()) DEFAULT_USER_AGENT
            else "DSA-Reise/$versionName (Android; +https://github.com/JoergRue/dsa-reise)"

        internal fun buildUrl(from: String, to: String, ways: Set<Wegart>): String {
            val wege = Wegart.entries.filter { it in ways }.joinToString(",") { it.apiName }
            return "$BASE_URL/route?von=${encode(from.trim())}&nach=${encode(to.trim())}&wege=${encode(wege)}"
        }

        private fun encode(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")

        private fun httpGet(url: String, userAgent: String): HttpAnswer {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = TIMEOUT_MS
                connection.readTimeout = TIMEOUT_MS
                connection.setRequestProperty("User-Agent", userAgent)
                connection.setRequestProperty("Accept", "application/json")
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                return HttpAnswer(status, body, connection.getHeaderField("Retry-After"))
            } finally {
                connection.disconnect()
            }
        }
    }
}

/** Deutsche Meldungen zur Routensuche. */
object Messages {
    const val NO_WAYS_ALLOWED = "Bitte in den Einstellungen mindestens eine Wegart (Land, Fluss oder See) erlauben."
    const val NO_CONNECTION = "Keine Verbindung zu avesmaps.de. Bitte die Internetverbindung prüfen."
    const val TIMEOUT = "avesmaps.de antwortet nicht. Bitte später erneut versuchen."
    const val UNAVAILABLE = "Die Routensuche von avesmaps.de ist gerade nicht erreichbar. Bitte später erneut versuchen."
    const val TOO_COMPLEX = "Die Reise ist für avesmaps.de zu aufwendig. Bitte in kürzeren Abschnitten suchen."
    const val TOO_LARGE = "Die Reise ist für avesmaps.de zu groß. Bitte in kürzeren Abschnitten suchen."
    const val UNKNOWN_PLACE = "Einen Ort der Route kennt avesmaps.de nicht, oder sein Name ist nicht eindeutig."
    const val INVALID_REQUEST = "avesmaps.de hat die Anfrage als ungültig abgelehnt."
    const val API_GONE = "Die Schnittstelle von avesmaps.de hat sich geändert. Bitte die App aktualisieren."
    const val UNKNOWN_CONTRACT = "avesmaps.de antwortet in einem unbekannten Format. Bitte die App aktualisieren."
    const val UNEXPECTED_ANSWER = "Unerwartete Antwort von avesmaps.de."
    const val NO_CONNECTION_BETWEEN =
        "Mit den erlaubten Wegarten gibt es keine Verbindung zwischen den Orten. In den Einstellungen lassen sich weitere Wegarten erlauben."
    const val ONLY_BLOCKED = "Die Orte sind nur über Wege verbunden, die derzeit gesperrt sind."
    const val NO_ROUTE = "avesmaps.de hat keine Route gefunden."

    fun unknownStart(name: String) = "Den Startort „${name.trim()}“ kennt avesmaps.de nicht, oder der Name ist nicht eindeutig."
    fun unknownEnd(name: String) = "Den Zielort „${name.trim()}“ kennt avesmaps.de nicht, oder der Name ist nicht eindeutig."
    fun serverError(status: Int) = "avesmaps.de meldet einen Serverfehler (HTTP $status). Bitte später erneut versuchen."
    fun unexpectedStatus(status: Int) = "Unerwartete Antwort von avesmaps.de (HTTP $status)."
    fun waiting(seconds: Int) = "avesmaps.de ist ausgelastet, neuer Versuch in $seconds s ..."

    fun busy(status: Int, seconds: Int) =
        if (status == 429) "Zu viele Anfragen an avesmaps.de. Bitte in etwa $seconds Sekunden erneut versuchen."
        else "avesmaps.de ist gerade ausgelastet. Bitte in etwa $seconds Sekunden erneut versuchen."

    fun noRoute(answer: NoRoute) = when (answer.grund) {
        "kein_zusammenhang" -> NO_CONNECTION_BETWEEN
        "gesperrt" -> ONLY_BLOCKED
        else -> NO_ROUTE
    }

    /** Bekannte Hinweise als Text; unbekannte werden übersprungen. */
    fun hints(route: Route): List<String> = route.hinweise.mapNotNull {
        when (it) {
            "querfeldein" -> "Ein Teil der Route führt querfeldein."
            "keine_freie_see" -> "Für die Seereise gibt es hier keine Schiffsverbindung."
            else -> null
        }
    }
}
