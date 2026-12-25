package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MediaItemEntity
import com.example.data.model.CuratedCatalog
import com.example.data.model.ShortDramaItem
import com.example.data.model.StreamAudioTrack
import com.example.data.model.StreamTitle
import com.example.ui.components.NovaArtworkImage
import com.example.ui.components.QualityBadge
import com.example.ui.theme.ElectricBlueLight
import com.example.ui.util.formatDuration

private enum class SearchScope(val label: String) {
    ALL("All"),
    LOCAL("Local"),
    MOVIES("Movies & Shows"),
    SHORTS("Fatafat"),
    MUSIC("Music"),
}

@Composable
fun SearchScreen(
    query: String,
    localVideos: List<MediaItemEntity>,
    localAudio: List<MediaItemEntity>,
    onQueryChange: (String) -> Unit,
    onPlayLocal: (MediaItemEntity) -> Unit,
    onPlayStream: (StreamTitle) -> Unit,
    onPlayShort: (ShortDramaItem) -> Unit,
    onPlayDemoAudio: (StreamAudioTrack) -> Unit,
    contentBottomPadding: PaddingValues,
) {
    var scope by remember { mutableStateOf(SearchScope.ALL) }
    val q = query.trim().lowercase()

    val matchedLocalVideos = remember(localVideos, q) {
        if (q.isEmpty()) localVideos else localVideos.filter {
            it.title.lowercase().contains(q) || it.folderName.lowercase().contains(q)
        }
    }
    val matchedLocalAudio = remember(localAudio, q) {
        if (q.isEmpty()) localAudio else localAudio.filter {
            it.title.lowercase().contains(q) || it.artistOrSubtitle.lowercase().contains(q)
        }
    }
    val matchedStreams = remember(q) {
        if (q.isEmpty()) CuratedCatalog.streams else CuratedCatalog.streams.filter {
            it.title.lowercase().contains(q) || it.genre.lowercase().contains(q) || it.language.lowercase().contains(q)
        }
    }
    val matchedShorts = remember(q) {
        if (q.isEmpty()) CuratedCatalog.shortDramas else CuratedCatalog.shortDramas.filter {
            it.seriesTitle.lowercase().contains(q) || it.genre.lowercase().contains(q)
        }
    }
    val matchedDemoAudio = remember(q) {
        if (q.isEmpty()) CuratedCatalog.demoStreamAudioTracks else CuratedCatalog.demoStreamAudioTracks.filter {
            it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("search_screen"),
        contentPadding = PaddingValues(
            top = 12.dp,
            start = 16.dp,
            end = 16.dp,
            bottom = contentBottomPadding.calculateBottomPadding() + 24.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = "Search",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search movies, folders, songs, shorts...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SearchScope.entries) { entry ->
                    FilterChip(
                        selected = scope == entry,
                        onClick = { scope = entry },
                        label = { Text(entry.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.LOCAL) {
            if (matchedLocalVideos.isNotEmpty()) {
                item { Text("Local Videos", style = MaterialTheme.typography.titleMedium, color = ElectricBlueLight) }
                items(matchedLocalVideos, key = { "lv_${it.id}" }) { vid ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayLocal(vid) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.VideoFile, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${vid.folderName} • ${if (vid.durationMs > 0) formatDuration(vid.durationMs) else vid.resolutionLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.MOVIES) {
            if (matchedStreams.isNotEmpty()) {
                item { Text("Movies & Series", style = MaterialTheme.typography.titleMedium, color = ElectricBlueLight) }
                items(matchedStreams, key = { "st_${it.id}" }) { stream ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayStream(stream) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(104.dp)
                                    .aspectRatio(16f / 10f)
                                    .clip(RoundedCornerShape(10.dp)),
                            ) {
                                NovaArtworkImage(stream.artworkRes, stream.title, Modifier.fillMaxSize())
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(stream.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${stream.genre} • ${stream.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                QualityBadge(stream.qualityBadge, highlight = stream.isFeatured)
                            }
                        }
                    }
                }
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.SHORTS) {
            if (matchedShorts.isNotEmpty()) {
                item { Text("Fatafat Shorts", style = MaterialTheme.typography.titleMedium, color = ElectricBlueLight) }
                items(matchedShorts, key = { "sh_${it.id}" }) { drama ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayShort(drama) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            ) {
                                NovaArtworkImage(drama.posterRes, drama.seriesTitle, Modifier.fillMaxSize())
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(drama.seriesTitle, style = MaterialTheme.typography.titleSmall)
                                Text("${drama.episodeLabel} • ${drama.genre}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play short", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        if (scope == SearchScope.ALL || scope == SearchScope.MUSIC) {
            if (matchedLocalAudio.isNotEmpty() || matchedDemoAudio.isNotEmpty()) {
                item { Text("Audio & Soundtracks", style = MaterialTheme.typography.titleMedium, color = ElectricBlueLight) }
                items(matchedLocalAudio, key = { "la_${it.id}" }) { track ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayLocal(track) },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Filled.MusicNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artistOrSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                items(matchedDemoAudio, key = { "da_${it.id}" }) { track ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayDemoAudio(track) },
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                            ) {
                                NovaArtworkImage(track.artworkRes, track.title, Modifier.fillMaxSize())
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.artist} • ${track.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play audio", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        val totalMatches = matchedLocalVideos.size + matchedLocalAudio.size + matchedStreams.size + matchedShorts.size + matchedDemoAudio.size
        if (totalMatches == 0) {
            item {
                Spacer(Modifier.height(24.dp))
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No matches found for \"$query\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
