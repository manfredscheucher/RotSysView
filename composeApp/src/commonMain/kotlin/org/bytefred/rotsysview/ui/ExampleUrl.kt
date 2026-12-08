package org.bytefred.rotsysview.ui

/**
 * An example as a web address names it (the same in ArrView, PoCoView and ksat-chess):
 * `?example=<name>&number=<k>` for a bundled example, [number] the member of a set, 1-based as in the
 * toolbar's "k / m"; `?example=<family id>&n=<n>` for a generated family. [params] are its parameters
 * (`number`, `n`; decoded, as written: they may be no number); bundled names and family ids never collide.
 */
data class ExampleUrl(val name: String, val params: Map<String, String> = emptyMap()) {
    val number: String? get() = params[NUMBER_PARAM]
}

/** The member parameter of a set. */
const val NUMBER_PARAM = "number"

/** The parameter of a family ([org.bytefred.rotsysview.core.ExampleFamily]), as its dialog calls it. */
const val FAMILY_N_PARAM = "n"

/** The browser's address bar; only the query (`?...`) is read and replaced, without a reload. */
interface AddressBar {
    var search: String
}

/** The address bar on the web, null elsewhere (no links there). */
expect val platformAddressBar: AddressBar?

/** The example that [search] (`?a=b&c=d`, as `location.search`) names, or null if it has no (or an empty) `example`. */
fun parseExampleUrl(search: String): ExampleUrl? {
    val params = queryParams(search).map { (key, value) -> decode(key) to decode(value) }
    val name = params.firstOrNull { it.first == EXAMPLE_PARAM }?.second?.takeIf { it.isNotEmpty() } ?: return null
    return ExampleUrl(name, params.filter { it.first in LINK_PARAMS }.distinctBy { it.first }.toMap())
}

/**
 * [search] with `example`, `number` and `n` replaced by [url] (removed if null); the other parameters
 * stay as they are, in their order.
 */
fun withExampleUrl(search: String, url: ExampleUrl?): String {
    val kept = queryParams(search).filter { (key, _) -> decode(key) != EXAMPLE_PARAM && decode(key) !in LINK_PARAMS }
        .map { (key, value) -> if (value == null) key else "$key=$value" }
    val added = url?.let { u -> listOf("$EXAMPLE_PARAM=${encode(u.name)}") + u.params.map { (k, v) -> "${encode(k)}=${encode(v)}" } }.orEmpty()
    val all = kept + added
    return if (all.isEmpty()) "" else all.joinToString("&", prefix = "?")
}

private const val EXAMPLE_PARAM = "example"

/** The parameters of a link besides `example` (a link replaces them all). */
private val LINK_PARAMS = setOf(NUMBER_PARAM, FAMILY_N_PARAM)

private const val HEX_DIGITS = "0123456789abcdefABCDEF"

/** The raw (still encoded) key-value pairs of [search]; a value is null without "=". */
private fun queryParams(search: String): List<Pair<String, String?>> =
    search.removePrefix("?").split('&').filter { it.isNotEmpty() }.map { p ->
        val eq = p.indexOf('=')
        if (eq < 0) p to null else p.substring(0, eq) to p.substring(eq + 1)
    }

/** Decodes a query component as URLSearchParams does: "+" is a space, "%xx" a UTF-8 byte. */
private fun decode(s: String?): String {
    if (s == null) return ""
    val bytes = ArrayList<Byte>()
    var k = 0
    while (k < s.length) {
        val c = s[k]
        val hex = if (c == '%' && k + 2 < s.length) s.substring(k + 1, k + 3).takeIf { h -> h.all { it in HEX_DIGITS } }?.toInt(16) else null
        when {
            hex != null -> { bytes += hex.toByte(); k += 3 }
            c == '+' -> { bytes += ' '.code.toByte(); k++ }
            else -> { bytes.addAll(c.toString().encodeToByteArray().toList()); k++ }
        }
    }
    return bytes.toByteArray().decodeToString()
}

/** Encodes a query component: letters, digits and `-._~` stay, everything else is "%XX" of its UTF-8 bytes. */
private fun encode(s: String): String = buildString {
    for (b in s.encodeToByteArray()) {
        val c = (b.toInt() and 0xFF).toChar()
        if (c.isLetterOrDigit() && c.code < 128 || c in "-._~") append(c)
        else append('%').append((b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
    }
}
