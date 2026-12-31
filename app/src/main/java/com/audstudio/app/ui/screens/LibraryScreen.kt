package com.audstudio.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.audstudio.app.model.LocalSong
import com.audstudio.app.model.StreamingTrackInfo
import com.audstudio.app.ui.components.SectionLabel
import com.audstudio.app.ui.components.StudioCard
import com.audstudio.app.ui.theme.AudColors

@Composable
fun LibraryScreen(
    songs: List<LocalSong>,
    currentSongId: Long?,
    isPlaying: Boolean,
    hasAudioPermission: Boolean,
    streaming: StreamingTrackInfo,
    onRequestAudioPermission: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onPlaySong: (LocalSong) -> Unit,
    onPickFile: () -> Unit,
    onEnableStreamingAccess: () -> Unit,
    onStreamPlayPause: () -> Unit,
    onStreamNext: () -> Unit,
    onStreamPrev: () -> Unit,
    onOpenStreamingApp: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filtered = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs
        else songs.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.album.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Streaming App Live Bridge Card
        item {
            StudioCard(highlighted = streaming.isPlaying) {
                SectionLabel(
                    title = "Streaming App Sync",
                    trailing = when {
                        !streaming.hasListenerAccess -> "PERMISSION NEEDED"
                        streaming.packageName.isNotBlank() && streaming.isPlaying -> "LIVE · ${streaming.appLabel.uppercase()}"
                        streaming.packageName.isNotBlank() -> streaming.appLabel.uppercase()
                        else -> "READY"
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (!streaming.hasListenerAccess) {
                    Text(
                        text = "Connect Spotify, YouTube Music, Apple Music, JioSaavn, Gaana, Wynk, or Amazon Music so audstudio shows the live song and controls playback with V1.2 DSP enhancement.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = AudColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AudColors.PureWhite)
                            .clickable { onEnableStreamingAccess() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ENABLE STREAMING APP SYNC",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AudColors.VoidBlack
                        )
                    }
                } else if (streaming.packageName.isBlank()) {
                    Text(
                        text = "Streaming sync is active. Start any song in Spotify, YouTube Music, JioSaavn, Apple Music, or another music app to mirror controls here.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = AudColors.TextMuted
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = streaming.title.ifBlank { "Active Session" },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = AudColors.PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = listOfNotNull(
                                    streaming.artist.takeIf { it.isNotBlank() },
                                    streaming.appLabel.takeIf { it.isNotBlank() }
                                ).joinToString(" · "),
                                fontSize = 11.sp,
                                color = AudColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open streaming app",
                            tint = AudColors.PureWhite,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onOpenStreamingApp(streaming.packageName) }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AudColors.SurfaceElevated)
                                .border(1.dp, AudColors.HairlineStrong, CircleShape)
                                .clickable { onStreamPrev() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, "Previous", tint = AudColors.PureWhite, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AudColors.PureWhite)
                                .clickable { onStreamPlayPause() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (streaming.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or pause stream",
                                tint = AudColors.VoidBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AudColors.SurfaceElevated)
                                .border(1.dp, AudColors.HairlineStrong, CircleShape)
                                .clickable { onStreamNext() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.SkipNext, "Next", tint = AudColors.PureWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }

        // Device Songs Header & Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PHONE SONGS (${filtered.size})",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = AudColors.TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Rescan songs",
                        tint = AudColors.PureWhite,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onRefreshLibrary() }
                    )
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = "Open file picker",
                        tint = AudColors.PureWhite,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onPickFile() }
                    )
                }
            }
        }

        if (!hasAudioPermission) {
            item {
                StudioCard {
                    Text(
                        text = "Allow Audio Library Access",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = AudColors.PureWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Grant access to list and play every MP3, FLAC, WAV, AAC & M4A song on your phone directly inside audstudio's V1.2 DSP engine.",
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = AudColors.TextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(AudColors.PureWhite)
                            .clickable { onRequestAudioPermission() }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "SCAN ALL PHONE SONGS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AudColors.VoidBlack
                        )
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search songs, artists or albums…", color = AudColors.TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AudColors.PureWhite,
                        unfocusedBorderColor = AudColors.Hairline,
                        focusedTextColor = AudColors.PureWhite,
                        unfocusedTextColor = AudColors.PureWhite,
                        cursorColor = AudColors.PureWhite,
                        focusedContainerColor = AudColors.SurfaceCard,
                        unfocusedContainerColor = AudColors.SurfaceCard
                    )
                )
            }

            if (filtered.isEmpty()) {
                item {
                    StudioCard {
                        Text(
                            text = if (songs.isEmpty()) "No local songs found on this phone. Tap the folder icon above to browse files or use a streaming app."
                            else "No songs match \"$searchQuery\".",
                            fontSize = 12.sp,
                            color = AudColors.TextMuted
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { song ->
                    val active = song.id == currentSongId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) AudColors.PureWhite else AudColors.SurfaceCard)
                            .border(
                                1.dp,
                                if (active) AudColors.PureWhite else AudColors.Hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onPlaySong(song) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) AudColors.VoidBlack else AudColors.SurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (active && isPlaying) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = AudColors.PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) AudColors.VoidBlack else AudColors.PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist,
                                fontSize = 11.sp,
                                color = if (active) AudColors.VoidBlack.copy(alpha = 0.72f) else AudColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = formatDuration(song.durationMs),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = if (active) AudColors.VoidBlack.copy(alpha = 0.75f) else AudColors.TextMuted
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

private fun formatDuration(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    return String.format("%d:%02d", sec / 60L, sec % 60L)
}
