package com.example.playlistmaker.domain.model

/**
 * Трек.
 * favorite — добавлен ли в «Избранное»;
 * playlistId — id плейлиста, в который добавлен трек (null — ни в какой).
 */
data class Track(
    val trackId: Long,
    val trackName: String,
    val artistName: String,
    val trackTimeMillis: Long,
    val artworkUrl100: String?,
    val collectionName: String? = null,
    val releaseDate: String? = null,
    val primaryGenreName: String? = null,
    val country: String? = null,
    val favorite: Boolean = false,
    val playlistId: Int? = null,
) {
    /** Обложка в большом разрешении для экрана трека. */
    val artworkUrl512: String?
        get() = artworkUrl100?.replaceAfterLast('/', "512x512bb.jpg")

    /** Год релиза: из "2012-05-01T07:00:00Z" берём "2012". */
    val releaseYear: String?
        get() = releaseDate?.take(4)
}
