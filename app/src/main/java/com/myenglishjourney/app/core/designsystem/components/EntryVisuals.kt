package com.myenglishjourney.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myenglishjourney.app.R
import com.myenglishjourney.app.core.designsystem.IconSize
import com.myenglishjourney.app.core.designsystem.Spacing
import com.myenglishjourney.app.core.util.TimeFormat
import com.myenglishjourney.app.core.util.labelRes
import com.myenglishjourney.app.domain.model.Entry
import com.myenglishjourney.app.domain.model.EntryType
import com.myenglishjourney.app.domain.model.ReviewStatus
import com.myenglishjourney.app.domain.model.SessionKind

/**
 * Fixed hue per entry type. Independent from the user accent so types remain
 * recognizable no matter which accent is selected.
 */
fun entryTypeColor(type: EntryType): Color = when (type) {
    EntryType.VOCABULARY -> Color(0xFF35D9C6)
    EntryType.GRAMMAR -> Color(0xFF9F7BFF)
    EntryType.NOTE -> Color(0xFFFFB454)
    EntryType.ARTICLE -> Color(0xFF5B9DFF)
    EntryType.FACT -> Color(0xFF58D68D)
    EntryType.HISTORY -> Color(0xFFFF6E96)
    EntryType.DISCOVERY -> Color(0xFF39C7F5)
    EntryType.OTHER -> Color(0xFF9AA8C7)
}

fun sessionKindColor(kind: SessionKind): Color = when (kind) {
    SessionKind.READING -> Color(0xFF5B9DFF)
    SessionKind.VOCABULARY -> Color(0xFF35D9C6)
    SessionKind.GRAMMAR -> Color(0xFF9F7BFF)
    SessionKind.LISTENING -> Color(0xFFFF6E96)
    SessionKind.WRITING -> Color(0xFFFFB454)
    SessionKind.REVIEW -> Color(0xFF39C7F5)
    SessionKind.OTHER -> Color(0xFF9AA8C7)
}

fun sessionKindIcon(kind: SessionKind): ImageVector = when (kind) {
    SessionKind.READING -> Icons.Rounded.Menu
    SessionKind.VOCABULARY -> Icons.Rounded.Create
    SessionKind.GRAMMAR -> Icons.Rounded.Build
    SessionKind.LISTENING -> Icons.Rounded.PlayArrow
    SessionKind.WRITING -> Icons.Rounded.Edit
    SessionKind.REVIEW -> Icons.Rounded.Refresh
    SessionKind.OTHER -> Icons.Rounded.MoreVert
}

fun reviewStatusColor(status: ReviewStatus): Color = when (status) {
    ReviewStatus.NEW -> Color(0xFF5B9DFF)
    ReviewStatus.LEARNING -> Color(0xFFFFB454)
    ReviewStatus.FAMILIAR -> Color(0xFF39C7F5)
    ReviewStatus.MASTERED -> Color(0xFF58D68D)
}

/**
 * Darkens a fixed hue slightly in light theme so icon and label colors keep
 * readable contrast on light surfaces. In dark theme the hue is used as is.
 */
@Composable
fun Color.mejAdaptedForTheme(): Color {
    val lightTheme = MaterialTheme.colorScheme.background.luminance() > 0.5f
    return if (lightTheme) lerp(this, Color.Black, 0.30f) else this
}

private fun entryTypeIconRes(type: EntryType): Int = when (type) {
    EntryType.VOCABULARY -> R.drawable.ic_type_vocabulary
    EntryType.GRAMMAR -> R.drawable.ic_type_grammar
    EntryType.NOTE -> R.drawable.ic_type_note
    EntryType.ARTICLE -> R.drawable.ic_type_article
    EntryType.FACT -> R.drawable.ic_type_fact
    EntryType.HISTORY -> R.drawable.ic_type_history
    EntryType.DISCOVERY -> R.drawable.ic_type_discovery
    EntryType.OTHER -> R.drawable.ic_type_other
}

/** Rounded tile with the type icon, used in lists, cards and menus. */
@Composable
fun MEJTypeIconTile(
    type: EntryType,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    val hue = entryTypeColor(type)
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = hue.copy(alpha = 0.16f),
        contentColor = hue.mejAdaptedForTheme()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painterResource(entryTypeIconRes(type)),
                contentDescription = null,
                modifier = Modifier.size(IconSize.md)
            )
        }
    }
}

/** Compact pill that identifies an entry type or a session kind. */
@Composable
fun EntryTypeBadge(type: EntryType, modifier: Modifier = Modifier) {
    val hue = entryTypeColor(type)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = hue.copy(alpha = 0.14f),
        contentColor = hue.mejAdaptedForTheme()
    ) {
        Row(
            Modifier.padding(start = Spacing.sm, end = Spacing.md, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painterResource(entryTypeIconRes(type)),
                contentDescription = null,
                modifier = Modifier.size(IconSize.sm)
            )
            Spacer(Modifier.width(Spacing.xs))
            Text(stringResource(type.labelRes()), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun SessionKindBadge(kind: SessionKind, modifier: Modifier = Modifier) {
    val hue = sessionKindColor(kind)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = hue.copy(alpha = 0.14f),
        contentColor = hue.mejAdaptedForTheme()
    ) {
        Row(
            Modifier.padding(start = Spacing.sm, end = Spacing.md, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(sessionKindIcon(kind), contentDescription = null, modifier = Modifier.size(IconSize.sm))
            Spacer(Modifier.width(Spacing.xs))
            Text(stringResource(kind.labelRes()), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun ReviewStatusBadge(status: ReviewStatus, modifier: Modifier = Modifier) {
    val hue = reviewStatusColor(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = hue.copy(alpha = 0.14f),
        contentColor = hue.mejAdaptedForTheme()
    ) {
        Text(
            stringResource(status.labelRes()),
            Modifier.padding(horizontal = Spacing.md, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

private fun entryMetaLine(entry: Entry, date: Long): String =
    listOfNotNull(entry.categoryName, TimeFormat.formatDate(date))
        .joinToString(" \u00B7 ")

/**
 * Standard entry row used by Home, Library, Search and Journal links.
 * [dateTimestamp] overrides the date shown (Home passes createdAt).
 */
@Composable
fun EntryListItem(
    entry: Entry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dateTimestamp: Long? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(Spacing.md), verticalAlignment = Alignment.CenterVertically) {
            MEJTypeIconTile(entry.type)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(
                    entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    entryMetaLine(entry, dateTimestamp ?: entry.updatedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (entry.isFavorite) {
                Spacer(Modifier.width(Spacing.sm))
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(IconSize.sm)
                )
            }
        }
    }
}

/** Vertical entry card for grid layouts. */
@Composable
fun EntryGridCard(
    entry: Entry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(Spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MEJTypeIconTile(entry.type, size = 36.dp)
                Spacer(Modifier.weight(1f))
                if (entry.isFavorite) {
                    Icon(
                        Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(IconSize.sm)
                    )
                }
            }
            Spacer(Modifier.height(Spacing.md))
            Text(
                entry.title,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(Spacing.xs))
            Text(
                entryMetaLine(entry, entry.updatedAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
