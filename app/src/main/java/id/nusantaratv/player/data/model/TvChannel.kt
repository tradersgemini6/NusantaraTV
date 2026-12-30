package id.nusantaratv.player.data.model

data class StreamSource(
    val url: String,
    val userAgent: String? = null,
    val referrer: String? = null,
    val origin: String? = null,
)

data class TvChannel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val category: String,
    val streamUrl: String,
    val userAgent: String? = null,
    val referrer: String? = null,
    val origin: String? = null,
    val backupSources: List<StreamSource> = emptyList(),
    val officialWebUrl: String? = null,
    val isWebOnly: Boolean = false,
    val quality: String? = null,
    val isGeoBlocked: Boolean = false,
    val isNot247: Boolean = false,
    val isNationalPriority: Boolean = false,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
) {
    val allSources: List<StreamSource>
        get() = listOf(
            StreamSource(
                url = streamUrl,
                userAgent = userAgent,
                referrer = referrer,
                origin = origin,
            )
        ) + backupSources

    val initials: String
        get() {
            val words = name.split(" ", "-", ".", "/").filter { it.isNotBlank() }
            return when {
                words.isEmpty() -> "TV"
                words.size == 1 -> words[0].take(3).uppercase()
                else -> (words[0].take(1) + words[1].take(1) + words.getOrNull(2).orEmpty().take(1))
                    .take(3)
                    .uppercase()
            }
        }
}
