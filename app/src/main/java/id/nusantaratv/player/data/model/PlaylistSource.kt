package id.nusantaratv.player.data.model

data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val isDefault: Boolean = false,
) {
    companion object {
        const val DEFAULT_ID = "nusantara_verified"
        const val DEFAULT_NAME = "Nusantara TV Terverifikasi (V+A)"
        const val DEFAULT_URL = "https://raw.githubusercontent.com/tradersgemini6/NusantaraTV/main/playlist/id_verified.m3u"

        val DEFAULT = PlaylistSource(
            id = DEFAULT_ID,
            name = DEFAULT_NAME,
            url = DEFAULT_URL,
            isDefault = true,
        )

        val PRESETS = listOf(
            DEFAULT,
            PlaylistSource(
                id = "yosita_depok_verified",
                name = "IPTV Indonesia (Tes Harian Depok)",
                url = "https://raw.githubusercontent.com/yositapjani/iptv-indonesia/main/indonesia.m3u",
                isDefault = false,
            ),
            PlaylistSource(
                id = "iptv_org_indonesia",
                name = "IPTV-Org Indonesia (Semua Publik)",
                url = "https://iptv-org.github.io/iptv/countries/id.m3u",
                isDefault = false,
            ),
        )
    }
}
