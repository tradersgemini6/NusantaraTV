package id.nusantaratv.player.data.parser

import id.nusantaratv.player.data.model.TvChannel
import org.json.JSONObject
import java.security.MessageDigest

object M3uParser {

    private val ATTR_REGEX = Regex("""([a-zA-Z0-9_-]+)="([^"]*)"""")
    private val QUALITY_REGEX = Regex("""\b(2160p|1080p|720p|576[pi]|480p|360p|240p)\b""", RegexOption.IGNORE_CASE)

    private val NATIONAL_PRIORITY_KEYWORDS = listOf(
        "tvri nasional", "tvri hd", "tvri world", "tvri sport", "tvri",
        "rcti", "mnctv", "gtv", "inews",
        "sctv", "indosiar", "moji",
        "trans tv", "trans7", "trans 7",
        "antv", "tvone", "tv one",
        "metro tv", "metrotv",
        "kompas tv", "kompastv",
        "cnn indonesia", "cnbc indonesia",
        "btv", "beritasatu", "berita satu", "bn channel",
        "rtv", "mdtv", "net tv",
        "daai tv", "nusantara tv", "garuda tv",
        "jawa pos tv", "jak tv", "sin po",
    )

    private val NEWS_KEYWORDS = listOf(
        "news", "berita", "cnn", "cnbc", "metro tv", "kompas", "tvone", "tv one",
        "btv", "inews", "bn channel", "idx", "sin po", "elshinta"
    )

    private val RELIGIOUS_KEYWORDS = listOf(
        "religi", "islam", "muslim", "quran", "rodja", "yufid", "surau", "wesal",
        "ashil", "tvmu", "tv9", "nabawi", "daai", "dhamma", "dmi", "fajar",
        "i am channel", "hope", "life", "katolik", "kristen", "mta", "fatwa", "tawaf"
    )

    private val SPORTS_KEYWORDS = listOf("sport", "bola", "olahraga")
    private val BUSINESS_KEYWORDS = listOf("business", "bisnis", "cnbc", "idx", "ekonomi")
    private val EDUCATION_KEYWORDS = listOf("education", "pendidikan", "edukasi", "knowledge", "kampus", "ugtv")
    private val ENTERTAINMENT_KEYWORDS = listOf("entertainment", "hiburan", "music", "musik", "lifestyle", "cooking", "kuliner", "showbiz", "movie", "film", "kids", "anak", "anime")

    fun parse(content: String): List<TvChannel> {
        val channels = mutableListOf<TvChannel>()
        val seenUrls = mutableSetOf<String>()
        val lines = content.lineSequence().map { it.trim() }.toList()

        var pendingName: String? = null
        var pendingTvgId: String? = null
        var pendingLogo: String? = null
        var pendingGroup: String? = null
        var pendingUserAgent: String? = null
        var pendingReferrer: String? = null

        fun resetPending() {
            pendingName = null
            pendingTvgId = null
            pendingLogo = null
            pendingGroup = null
            pendingUserAgent = null
            pendingReferrer = null
        }

        for (line in lines) {
            if (line.isEmpty() || line.startsWith("#EXTM3U")) continue

            when {
                line.startsWith("#EXTINF:") -> {
                    resetPending()
                    val commaIdx = findHeaderCommaIndex(line)
                    val meta = if (commaIdx >= 0) line.substring(0, commaIdx) else line
                    val rawTitle = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                        line.substring(commaIdx + 1).trim()
                    } else {
                        ""
                    }

                    val attrs = mutableMapOf<String, String>()
                    ATTR_REGEX.findAll(meta).forEach { match ->
                        attrs[match.groupValues[1].lowercase()] = match.groupValues[2].trim()
                    }

                    pendingTvgId = attrs["tvg-id"]?.takeIf { it.isNotBlank() }
                    pendingLogo = attrs["tvg-logo"]?.takeIf { it.isNotBlank() }
                    pendingGroup = attrs["group-title"]?.takeIf { it.isNotBlank() }
                    pendingUserAgent = attrs["http-user-agent"]?.takeIf { it.isNotBlank() }
                    pendingReferrer = attrs["http-referrer"]?.takeIf { it.isNotBlank() }
                        ?: attrs["http-referer"]?.takeIf { it.isNotBlank() }

                    pendingName = rawTitle.ifBlank { attrs["tvg-name"].orEmpty() }
                }

                line.startsWith("#EXTVLCOPT:") -> {
                    val opt = line.removePrefix("#EXTVLCOPT:").trim()
                    when {
                        opt.startsWith("http-user-agent=", ignoreCase = true) -> {
                            pendingUserAgent = opt.substringAfter("=").trim().takeIf { it.isNotBlank() }
                        }
                        opt.startsWith("http-referrer=", ignoreCase = true) ||
                            opt.startsWith("http-referer=", ignoreCase = true) -> {
                            pendingReferrer = opt.substringAfter("=").trim().takeIf { it.isNotBlank() }
                        }
                    }
                }

                line.startsWith("#EXTHTTP:") -> {
                    val rawJson = line.removePrefix("#EXTHTTP:").trim()
                    runCatching {
                        val obj = JSONObject(rawJson)
                        obj.keys().forEach { key ->
                            val value = obj.optString(key).takeIf { it.isNotBlank() }
                            if (key.equals("user-agent", ignoreCase = true) && value != null) {
                                pendingUserAgent = value
                            } else if (
                                (key.equals("referer", ignoreCase = true) ||
                                    key.equals("referrer", ignoreCase = true)) &&
                                value != null
                            ) {
                                pendingReferrer = value
                            }
                        }
                    }
                }

                line.startsWith("#") -> {
                    // Ignore other M3U directives
                }

                line.startsWith("http://", ignoreCase = true) ||
                    line.startsWith("https://", ignoreCase = true) -> {
                    val url = line
                    val rawName = pendingName?.takeIf { it.isNotBlank() } ?: "Saluran TV"
                    if (seenUrls.add(url)) {
                        channels.add(
                            buildChannel(
                                rawName = rawName,
                                tvgId = pendingTvgId,
                                logoUrl = pendingLogo,
                                rawGroup = pendingGroup,
                                streamUrl = url,
                                userAgent = pendingUserAgent,
                                referrer = pendingReferrer,
                            )
                        )
                    }
                    resetPending()
                }
            }
        }

        return channels.sortedWith(
            compareByDescending<TvChannel> { it.isNationalPriority }
                .thenBy { if (it.isGeoBlocked) 1 else 0 }
                .thenBy { priorityRank(it.name) }
                .thenBy { it.name.lowercase() }
        )
    }

    private fun findHeaderCommaIndex(line: String): Int {
        var inQuotes = false
        for (i in line.indices) {
            val c = line[i]
            if (c == '"') inQuotes = !inQuotes
            else if (c == ',' && !inQuotes) return i
        }
        return -1
    }

    private fun buildChannel(
        rawName: String,
        tvgId: String?,
        logoUrl: String?,
        rawGroup: String?,
        streamUrl: String,
        userAgent: String?,
        referrer: String?,
    ): TvChannel {
        val isGeoBlocked = rawName.contains("[Geo-blocked]", ignoreCase = true)
        val isNot247 = rawName.contains("[Not 24/7]", ignoreCase = true)
        val qualityMatch = QUALITY_REGEX.find(rawName)
        val quality = qualityMatch?.groupValues?.get(1)?.uppercase()
            ?: when {
                rawName.contains("FHD", ignoreCase = true) -> "1080P"
                rawName.contains("HD", ignoreCase = true) -> "HD"
                else -> null
            }

        val cleanName = rawName
            .replace(Regex("""\[Geo-blocked]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\[Not 24/7]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\(\s*(2160p|1080p|720p|576[pi]|480p|360p|240p)\s*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\(\s*Indonesia\s*\)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
            .ifBlank { rawName.trim() }

        val lowerName = cleanName.lowercase()
        val isNational = NATIONAL_PRIORITY_KEYWORDS.any { key ->
            lowerName == key || lowerName.startsWith("$key ") || lowerName.contains(" $key")
        } && !isRegionalTvri(lowerName)

        val category = resolveCategory(cleanName, rawGroup, isNational)
        val stableId = (tvgId?.takeIf { it.isNotBlank() } ?: cleanName) + "|" + shortHash(streamUrl)

        return TvChannel(
            id = stableId,
            name = cleanName,
            logoUrl = logoUrl,
            category = category,
            streamUrl = streamUrl,
            userAgent = userAgent,
            referrer = referrer,
            quality = quality,
            isGeoBlocked = isGeoBlocked,
            isNot247 = isNot247,
            isNationalPriority = isNational,
        )
    }

    private fun isRegionalTvri(lowerName: String): Boolean {
        if (!lowerName.startsWith("tvri ")) return false
        val nationalTvri = setOf("tvri hd", "tvri nasional", "tvri world", "tvri sport", "tvri kanal 3", "tvri budaya")
        return lowerName !in nationalTvri
    }

    private fun priorityRank(name: String): Int {
        val lower = name.lowercase()
        val idx = NATIONAL_PRIORITY_KEYWORDS.indexOfFirst { key ->
            lower == key || lower.startsWith("$key ")
        }
        return if (idx >= 0) idx else 999
    }

    private fun resolveCategory(name: String, rawGroup: String?, isNational: Boolean): String {
        val lowerName = name.lowercase()
        val group = rawGroup.orEmpty().lowercase()

        return when {
            group.contains("sport") || SPORTS_KEYWORDS.any { lowerName.contains(it) } -> "Olahraga"
            group.contains("business") || BUSINESS_KEYWORDS.any { lowerName.contains(it) } -> "Bisnis"
            group.contains("news") || group.contains("legislative") || NEWS_KEYWORDS.any { lowerName.contains(it) } -> "Berita"
            group.contains("religious") || RELIGIOUS_KEYWORDS.any { lowerName.contains(it) } -> "Religi"
            group.contains("education") || EDUCATION_KEYWORDS.any { lowerName.contains(it) } -> "Pendidikan"
            group.contains("entertainment") || group.contains("music") || group.contains("lifestyle") ||
                group.contains("cooking") || group.contains("movie") || group.contains("kids") ||
                group.contains("culture") || ENTERTAINMENT_KEYWORDS.any { lowerName.contains(it) } -> "Hiburan"
            isNational -> "Nasional"
            isRegionalTvri(lowerName) -> "Daerah"
            group.isBlank() || group == "undefined" || group == "general" -> "Daerah"
            else -> "Lainnya"
        }
    }

    private fun shortHash(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(input.toByteArray())
        return bytes.take(4).joinToString("") { "%02x".format(it) }
    }
}
