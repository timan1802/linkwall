package dev.linkwall.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import dev.linkwall.video.SavedVideo

private val ThumbnailWidth = 72.dp
private val SelectionBorder = 2.dp

/** 가로로 넘기며 영상 하나를 고른다. */
@Composable
fun VideoRow(videos: List<SavedVideo>, selectedName: String?, onSelect: (SavedVideo) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(videos, key = { it.name }) { video ->
            val isSelected = video.name == selectedName
            val outline = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
            Thumbnail(
                video,
                Modifier
                    .width(ThumbnailWidth)
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(video) }
                    .border(SelectionBorder, outline, MaterialTheme.shapes.medium)
                    .padding(SelectionBorder * 2)
                    .aspectRatio(VIDEO_ASPECT_RATIO)
                    .clip(MaterialTheme.shapes.small),
            )
        }
    }
}
