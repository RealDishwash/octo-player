package app.winters.octo.ui.nav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.winters.octo.design.OctoIcons
import app.winters.octo.playback.NowPlaying
import app.winters.octo.player.LiveStopIcon
import app.winters.octo.player.fractionAt
import app.winters.octo.player.rememberPositionMs
import app.winters.octo.ui.common.Artwork
import app.winters.octo.ui.common.isOutsideLibrary

// How much room Material You's bar takes above the gesture area: the mini
// player and Android's navigation bar. Pages and notes keep clear of it.
private val MiniPlayerHeight = 80.dp
val MaterialBarRoom = MiniPlayerHeight + 64.dp

// Material You's bar: a mini player on a tonal card while something plays,
// over Android's own navigation bar, whose pill marks the tab in front. The
// mini player opens the full player; its buttons play, pause and skip.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MaterialBottomBar(
    selected: Int,
    now: NowPlaying,
    positionMs: () -> Long,
    playerShown: Boolean,
    actions: BarActions,
    artModifier: Modifier,
    artShape: Shape,
    modifier: Modifier = Modifier,
    marks: Map<Int, String> = emptyMap(),
) {
    Column(modifier.fillMaxWidth()) {
        if (playerShown) {
            MiniPlayer(now, positionMs, actions, artModifier, artShape)
        }
        ShortNavigationBar {
            tabs.forEachIndexed { index, tab ->
                val label = stringResource(tab.label)
                val mark = marks[index]?.takeIf { index != selected }
                ShortNavigationBarItem(
                    selected = index == selected,
                    onClick = { actions.onSelect(index) },
                    icon = {
                        BadgedBox(badge = { if (mark != null) Badge() }) {
                            Icon(
                                painterResource(if (index == selected) tab.selectedIcon else tab.icon),
                                contentDescription = if (mark != null) "$label, $mark" else null,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    },
                    label = { Text(label) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MiniPlayer(
    now: NowPlaying,
    positionMs: () -> Long,
    actions: BarActions,
    artModifier: Modifier,
    artShape: Shape,
) {
    val position = rememberPositionMs(now, positionMs, everyMs = RingStepMs)
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        // The song on top, its progress in a line of its own beneath, so the
        // line never runs over the cover or the words.
        Column(
            Modifier
                .clickable(role = Role.Button, onClickLabel = "Open player", onClick = actions.onOpenPlayer)
                .semantics { contentDescription = nowPlayingWords(now) },
        ) {
            Row(
                Modifier
                    .padding(start = 8.dp, end = 4.dp, top = 6.dp)
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Artwork(now.artwork, 40.dp, artModifier, shape = artShape, outside = isOutsideLibrary(now.trackId))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        now.title.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        now.starting ?: now.artist.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val live = now.live
                if (live == null) {
                    IconButton(onClick = actions.onPlayPause) {
                        Icon(painterResource(if (now.isPlaying) OctoIcons.Pause else OctoIcons.Play), if (now.isPlaying) "Pause" else "Play", Modifier.size(24.dp))
                    }
                    IconButton(onClick = actions.onNext) {
                        Icon(painterResource(OctoIcons.Next), "Next", Modifier.size(24.dp))
                    }
                } else {
                    IconButton(onClick = actions.onPlayPause) {
                        Icon(painterResource(if (now.playWhenReady) LiveStopIcon else OctoIcons.Play), if (now.playWhenReady) "Stop" else "Play", Modifier.size(24.dp))
                    }
                }
            }
            if (now.live == null) {
                // Expressive's wavy line while the song plays, flat while paused.
                LinearWavyProgressIndicator(
                    progress = { now.fractionAt(position.longValue) },
                    amplitude = { if (now.isPlaying) 1f else 0f },
                    stopSize = 0.dp,
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 8.dp),
                )
            }
        }
    }
}
