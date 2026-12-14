package com.hisms.app.data

/**
 * Message search. It works on the text of every message, offline.
 * Normalisation keeps the length of the text (one character in, one character out),
 * so the positions found in the normalised text are valid in the original text.
 */
object SearchEngine {
    enum class Filter(val label: String) {
        ALL("همه"), INCOMING("دریافتی"), OUTGOING("ارسالی"),
        LINKS("لینک"), CODES("کد تأیید"), PHONES("شماره تلفن")
    }

    enum class Period(val label: String) {
        ANY("هر زمان"), TODAY("امروز"), WEEK("هفته‌ی اخیر"), MONTH("ماه اخیر")
    }

    /** One result: the message, a short snippet around the match, and the highlighted parts of the snippet. */
    data class Hit(val message: SmsMessage, val snippet: String, val highlights: List<IntRange>)

    private val linkPattern = Regex("https?://|www\\.|t\\.me/|\\.(ir|com|org|net)\\b")
    private val phonePattern = Regex("\\+?\\d[\\d\\- ]{7,}\\d")
    private const val MAX_RESULTS = 300

    fun normalize(text: String): String = buildString(text.length) {
        for (c in text) {
            append(
                when (c) {
                    'ي' -> 'ی'
                    'ك' -> 'ک'
                    '\u200c' -> ' '
                    in '٠'..'٩' -> '0' + (c - '٠')
                    in '۰'..'۹' -> '0' + (c - '۰')
                    else -> c.lowercaseChar()
                }
            )
        }
    }

    private fun matchesFilter(message: SmsMessage, filter: Filter): Boolean {
        val text = normalize(message.body)
        return when (filter) {
            Filter.ALL -> true
            Filter.INCOMING -> message.isIncoming
            Filter.OUTGOING -> !message.isIncoming
            Filter.LINKS -> linkPattern.containsMatchIn(text)
            Filter.CODES -> Categorizer.extractOtp(message.body) != null
            Filter.PHONES -> phonePattern.containsMatchIn(text)
        }
    }

    private fun since(period: Period, now: Long): Long = when (period) {
        Period.ANY -> 0L
        Period.TODAY -> {
            val cal = java.util.Calendar.getInstance()
            cal.timeInMillis = now
            cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
            cal.set(java.util.Calendar.MINUTE, 0)
            cal.set(java.util.Calendar.SECOND, 0)
            cal.set(java.util.Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }
        Period.WEEK -> now - 7L * 24 * 3600 * 1000
        Period.MONTH -> now - 30L * 24 * 3600 * 1000
    }

    /** Finds messages for the query, the filter and the period. Newest first. */
    fun run(messages: List<SmsMessage>, query: String, filter: Filter, period: Period): List<Hit> {
        val q = normalize(query.trim())
        // With nothing typed and no filter, there is nothing to show.
        if (q.isEmpty() && filter == Filter.ALL && period == Period.ANY) return emptyList()
        val from = since(period, System.currentTimeMillis())
        val out = ArrayList<Hit>()
        for (m in messages.sortedByDescending { it.timestamp }) {
            if (m.timestamp < from) continue
            if (!matchesFilter(m, filter)) continue
            if (q.isEmpty()) {
                out.add(Hit(m, m.body.take(120), emptyList()))
            } else {
                val at = normalize(m.body).indexOf(q)
                if (at >= 0) out.add(makeHit(m, at, q.length))
            }
            if (out.size >= MAX_RESULTS) break
        }
        return out
    }

    private fun makeHit(m: SmsMessage, at: Int, len: Int): Hit {
        val start = maxOf(0, at - 40)
        val end = minOf(m.body.length, at + len + 60)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < m.body.length) "…" else ""
        val snippet = prefix + m.body.substring(start, end).replace('\n', ' ') + suffix
        val mark = at - start + prefix.length
        return Hit(m, snippet, listOf(mark until mark + len))
    }
}
