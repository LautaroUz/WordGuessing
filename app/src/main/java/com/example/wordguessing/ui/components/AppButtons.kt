package com.example.wordguessing.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.ui.theme.appColors

/**
 * The look of every button in the app. To restyle all of them, change the values here
 * or the composables below.
 *
 * The width is always set by the caller, with `Modifier.fillMaxWidth()` or `widthIn(...)`.
 */
object AppButtons {
    /** Fully rounded ends. */
    val Shape = RoundedCornerShape(50)

    /** Corners of the small square buttons (settings, help, back). */
    val SquareShape = RoundedCornerShape(14.dp)

    val Height = 56.dp

    /** Big enough to tap comfortably (the recommended minimum is 48 dp). */
    val SquareSize = 48.dp

    /** The thickness of the outline of secondary buttons. Its color is `buttonBorder`. */
    val BorderWidth = 1.5.dp
}

/**
 * The main action of a screen: filled. [icon] is optional and goes before the text.
 * [containerColor] and [contentColor] are only for the screens with their own fixed palette.
 * Leave them out to follow the theme.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = AppButtons.Height,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    icon: ImageVector? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = AppButtons.Shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        modifier = modifier.height(height)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = textStyle, textAlign = TextAlign.Center)
    }
}

/**
 * A secondary action: outlined, with a clear border. [icon] is optional and goes before the text.
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = AppButtons.Height,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    icon: ImageVector? = null
) {
    val border = appColors().buttonBorder
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = AppButtons.Shape,
        border = BorderStroke(
            width = AppButtons.BorderWidth,
            color = if (enabled) border else border.copy(alpha = 0.3f)
        ),
        modifier = modifier.height(height)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = textStyle, textAlign = TextAlign.Center)
    }
}

/** An action that throws something away (like leaving the game): filled in the danger color. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = AppButtons.Height,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    icon: ImageVector? = null
) {
    val colors = appColors()
    PrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        height = height,
        textStyle = textStyle,
        icon = icon,
        containerColor = colors.danger,
        contentColor = colors.onDanger
    )
}

/**
 * A small square button with an icon or a symbol inside, for the screen corners.
 * It's transparent: only the icon shows, in [contentColor]. By default, that is the text color
 * of the screen it's on, so it always contrasts with the background and follows the theme.
 * [contentDescription] is what screen readers say, since the content has no text.
 */
@Composable
fun SquareButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Transparent,
    contentColor: Color = Color.Unspecified,
    content: @Composable () -> Unit
) {
    val tint = if (contentColor != Color.Unspecified) contentColor else LocalContentColor.current
    FilledTonalIconButton(
        onClick = onClick,
        shape = AppButtons.SquareShape,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = tint
        ),
        modifier = modifier
            .size(AppButtons.SquareSize)
            .semantics { this.contentDescription = contentDescription },
        content = content
    )
}

/**
 * The back button: a small transparent square with an arrow, for the top left of a screen.
 * With [asClose] true it shows an X instead, for when the button only cancels something
 * (like a selection) without leaving the screen.
 */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    asClose: Boolean = false
) {
    SquareButton(
        onClick = onClick,
        contentDescription = stringResource(
            if (asClose) R.string.edit_cancel_selection else R.string.edit_back
        ),
        modifier = modifier
    ) {
        Icon(
            imageVector = if (asClose) Icons.Default.Close
            else Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = null
        )
    }
}

/**
 * The exit button for the top left corner of the game screens: a transparent square with an
 * icon in [contentColor]. The Turn intro and the pause screen pass their own reds, chosen to
 * read well on their fixed backgrounds.
 */
@Composable
fun ExitButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = appColors().danger
) {
    SquareButton(
        onClick = onClick,
        contentDescription = stringResource(R.string.welcome_exit),
        modifier = modifier,
        contentColor = contentColor
    ) {
        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
    }
}

/**
 * A round 48 dp button with a short text inside, like "+" or "−".
 * [contentDescription] is what screen readers say.
 */
@Composable
fun RoundButton(
    text: String,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = modifier
            .size(AppButtons.SquareSize)
            .semantics { this.contentDescription = contentDescription }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}