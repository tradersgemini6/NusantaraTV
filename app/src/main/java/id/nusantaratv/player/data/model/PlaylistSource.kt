package id.nusantaratv.player.data.model

data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val isDefault: Boolean = false,
) {
    companion object {
        const val DEFAULT_ID = "iptv_org_indonesia"
        const val DEFAULT_NAME = "IPTV-Org Indonesia (Publik)"
        const val DEFAULT_URL = "https://iptv-org.github.io/iptv/countries/id.m3u"

        val DEFAULT = PlaylistSource(
            id = DEFAULT_ID,
            name = DEFAULT_NAME,
            url = DEFAULT_URL,
            isDefault = true,
        )
    }
}
