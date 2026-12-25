package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class CatalogCategory(val label: String) {
    ALL("All"),
    ORIGINALS("Originals"),
    MOVIES("Movies"),
    SERIES("Web Series"),
    INTERNATIONAL("Global"),
    SCI_FI("Sci-Fi"),
}

data class StreamTitle(
    val id: String,
    val title: String,
    val tagline: String,
    val category: CatalogCategory,
    val genre: String,
    val year: String,
    val durationLabel: String,
    val qualityBadge: String,
    val rating: String,
    val language: String,
    val streamUrl: String,
    @DrawableRes val artworkRes: Int,
    val isFeatured: Boolean = false,
    val sampleSrt: String,
    val episodes: List<EpisodeItem> = emptyList(),
)

data class EpisodeItem(
    val number: Int,
    val title: String,
    val durationLabel: String,
    val streamUrl: String,
)

data class ShortDramaItem(
    val id: String,
    val seriesTitle: String,
    val episodeLabel: String,
    val genre: String,
    val synopsis: String,
    val viewsLabel: String,
    val likesCount: Int,
    val streamUrl: String,
    @DrawableRes val posterRes: Int,
    val sampleSrt: String,
)

data class AudioPresetDef(
    val name: String,
    val bands: List<Int>,
    val bassBoost: Int,
    val virtualizer: Int,
)

object CuratedCatalog {
    private val sampleSrtSciFi = """
1
00:00:01,000 --> 00:00:05,500
[Ambient synth swells across the coastal horizon]

2
00:00:06,200 --> 00:00:11,000
Signal locked. Sector Seven is coming online right now.

3
00:00:12,000 --> 00:00:17,000
Wait—look at the sky reflection on the upper harbor deck.

4
00:00:18,500 --> 00:00:24,000
We only have one window before the grid resets at dawn.

5
00:00:25,000 --> 00:00:31,000
Try swiping horizontally to seek, or pinch to zoom in 4K.

6
00:00:32,000 --> 00:00:38,000
You can also drag subtitle size and height from the Captions menu.

7
00:00:40,000 --> 00:00:46,500
Hardware decoding active. Frame pacing locked smoothly.
""".trimIndent()

    private val sampleSrtNoir = """
1
00:00:01,500 --> 00:00:06,000
Midnight rain erases footprints—never secrets.

2
00:00:07,000 --> 00:00:12,500
The informant waited under the third amber lamp on Mercer Street.

3
00:00:14,000 --> 00:00:19,000
"You shouldn't have brought the case file back into the city."

4
00:00:20,500 --> 00:00:26,000
Every camera along the pier went dark twelve minutes ago.

5
00:00:27,500 --> 00:00:34,000
Tip: Enable Night Mode for warm low-light viewing comfort.
""".trimIndent()

    private val sampleSrtShort = """
1
00:00:00,800 --> 00:00:04,500
"You signed the merger without telling anyone in the boardroom?"

2
00:00:05,000 --> 00:00:09,500
"Because the real owner of this tower just walked inside."

3
00:00:10,200 --> 00:00:15,000
[City lights shimmer behind the glass terrace]

4
00:00:16,000 --> 00:00:21,500
Swipe up for the next bite-sized episode.
""".trimIndent()

    // Public, freely streamable sample MP4 videos hosted on Google Cloud Video Bucket
    val streams: List<StreamTitle> = listOf(
        StreamTitle(
            id = "stream_horizon_zero",
            title = "Harbor After Rain",
            tagline = "When the coastal grid goes quiet, one engineer traces a ghost transmission across the neon skyline.",
            category = CatalogCategory.ORIGINALS,
            genre = "Sci-Fi Thriller",
            year = "2026",
            durationLabel = "10 min",
            qualityBadge = "4K HDR",
            rating = "8.9",
            language = "English • Hindi",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            artworkRes = R.drawable.img_hero_cinema,
            isFeatured = true,
            sampleSrt = sampleSrtSciFi,
            episodes = listOf(
                EpisodeItem(1, "Signal at Dusk", "12:14", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"),
                EpisodeItem(2, "Glass Harbor", "10:56", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
                EpisodeItem(3, "Static Echo", "14:48", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"),
            ),
        ),
        StreamTitle(
            id = "stream_mercer_noir",
            title = "The Amber Streetlamp",
            tagline = "A retired archivist returns to the rain-soaked quarter after an anonymous reel surfaces.",
            category = CatalogCategory.MOVIES,
            genre = "Neo-Noir Mystery",
            year = "2026",
            durationLabel = "14 min",
            qualityBadge = "UHD",
            rating = "8.6",
            language = "Hindi • Tamil • Eng",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            artworkRes = R.drawable.img_poster_thriller,
            sampleSrt = sampleSrtNoir,
        ),
        StreamTitle(
            id = "stream_midnight_terrace",
            title = "Crown of Glass",
            tagline = "Old rivalries ignite during a private rooftop gala overlooking the skyline.",
            category = CatalogCategory.SERIES,
            genre = "Drama • Suspense",
            year = "2025",
            durationLabel = "11 min",
            qualityBadge = "HD 60fps",
            rating = "8.4",
            language = "Hindi • Telugu",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            artworkRes = R.drawable.img_reel_drama,
            sampleSrt = sampleSrtShort,
            episodes = listOf(
                EpisodeItem(1, "The Invitation", "09:56", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"),
                EpisodeItem(2, "Silent Bid", "10:53", "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"),
            ),
        ),
        StreamTitle(
            id = "stream_aurora_pulse",
            title = "Sonic Refraction",
            tagline = "An intimate visual studio session exploring spatial sound, acoustics, and analog synths.",
            category = CatalogCategory.SCI_FI,
            genre = "Music Documentary",
            year = "2026",
            durationLabel = "09 min",
            qualityBadge = "Dolby Mix",
            rating = "9.1",
            language = "Instrumental",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            artworkRes = R.drawable.img_album_nova,
            sampleSrt = sampleSrtSciFi,
        ),
        StreamTitle(
            id = "stream_seoul_drift",
            title = "Velocity Drift",
            tagline = "Cross-country mountain passes captured in crisp high-frame-rate cinema optics.",
            category = CatalogCategory.INTERNATIONAL,
            genre = "Action • Auto",
            year = "2025",
            durationLabel = "01 min",
            qualityBadge = "4K",
            rating = "8.2",
            language = "Korean • Dubbed",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            artworkRes = R.drawable.img_hero_cinema,
            sampleSrt = sampleSrtNoir,
        ),
        StreamTitle(
            id = "stream_last_route",
            title = "Night Express",
            tagline = "Three strangers share the final coastal train as an unexpected storm halts the line.",
            category = CatalogCategory.INTERNATIONAL,
            genre = "Turkish • Drama",
            year = "2026",
            durationLabel = "01 min",
            qualityBadge = "HDR10",
            rating = "8.7",
            language = "Turkish • Hindi",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            artworkRes = R.drawable.img_poster_thriller,
            sampleSrt = sampleSrtShort,
        ),
    )

    val shortDramas: List<ShortDramaItem> = listOf(
        ShortDramaItem(
            id = "short_1",
            seriesTitle = "Hidden Heir",
            episodeLabel = "EP 01 • 60s",
            genre = "Billionaire Drama",
            synopsis = "Nobody at the rooftop launch knew the quiet intern held the controlling share.",
            viewsLabel = "1.4M",
            likesCount = 92400,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            posterRes = R.drawable.img_reel_drama,
            sampleSrt = sampleSrtShort,
        ),
        ShortDramaItem(
            id = "short_2",
            seriesTitle = "Time Ledger",
            episodeLabel = "EP 04 • 60s",
            genre = "Time Travel",
            synopsis = "A pocket watch strikes midnight backwards—giving him one minute to rewrite the verdict.",
            viewsLabel = "980K",
            likesCount = 67800,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            posterRes = R.drawable.img_poster_thriller,
            sampleSrt = sampleSrtNoir,
        ),
        ShortDramaItem(
            id = "short_3",
            seriesTitle = "Neon Protocol",
            episodeLabel = "EP 02 • 60s",
            genre = "Cyber Suspense",
            synopsis = "Her phone receives a voice memo sent from the roof tower twenty minutes in the future.",
            viewsLabel = "2.1M",
            likesCount = 141200,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            posterRes = R.drawable.img_hero_cinema,
            sampleSrt = sampleSrtSciFi,
        ),
        ShortDramaItem(
            id = "short_4",
            seriesTitle = "Echo Chamber",
            episodeLabel = "EP 07 • 60s",
            genre = "Music Mystery",
            synopsis = "Inside the midnight vinyl session, one reversed track reveals a forgotten melody.",
            viewsLabel = "712K",
            likesCount = 48300,
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
            posterRes = R.drawable.img_album_nova,
            sampleSrt = sampleSrtShort,
        ),
    )

    val builtInAudioPresets: List<AudioPresetDef> = listOf(
        AudioPresetDef("Flat", listOf(0, 0, 0, 0, 0), bassBoost = 0, virtualizer = 0),
        AudioPresetDef("Cinema", listOf(300, 150, 0, 200, 400), bassBoost = 420, virtualizer = 360),
        AudioPresetDef("Bass Punch", listOf(600, 420, 80, -60, 180), bassBoost = 820, virtualizer = 220),
        AudioPresetDef("Vocal Clear", listOf(-120, 140, 480, 380, 120), bassBoost = 120, virtualizer = 180),
        AudioPresetDef("Night Whisper", listOf(220, 120, 260, -100, -180), bassBoost = 240, virtualizer = 140),
        AudioPresetDef("Rock", listOf(480, 260, -120, 280, 520), bassBoost = 540, virtualizer = 310),
        AudioPresetDef("Electronic", listOf(540, 180, -80, 320, 560), bassBoost = 720, virtualizer = 480),
    )

    val demoStreamAudioTracks = listOf(
        StreamAudioTrack(
            id = "track_sample_1",
            title = "Midnight Skyline Score",
            artist = "NovaPlay Studio Sessions",
            album = "Harbor After Rain OST",
            durationLabel = "09:56",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            artworkRes = R.drawable.img_album_nova,
        ),
        StreamAudioTrack(
            id = "track_sample_2",
            title = "Amber Rain Nocturne",
            artist = "Kenji & Strings",
            album = "Neo-Noir Suite",
            durationLabel = "10:53",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            artworkRes = R.drawable.img_poster_thriller,
        ),
        StreamAudioTrack(
            id = "track_sample_3",
            title = "Horizon Pulse (Mix)",
            artist = "Aria Lin",
            album = "Coastal Echoes",
            durationLabel = "12:14",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            artworkRes = R.drawable.img_hero_cinema,
        ),
    )
}

data class StreamAudioTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationLabel: String,
    val streamUrl: String,
    @DrawableRes val artworkRes: Int,
)
