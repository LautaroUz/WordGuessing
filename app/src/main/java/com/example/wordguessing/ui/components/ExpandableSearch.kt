package com.example.wordguessing.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.wordguessing.R
import com.example.wordguessing.ui.theme.appColors

/**
 * A magnifier button that expands into a search field. The X clears the text and collapses it.
 * It stays open while there's text in it.
 * The closed button has no background: it's only the magnifier, in the search icon color.
 */
@Composable
fun ExpandableSearch(
    query: String,
    onQueryChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    // True only when the player just opened it, so the keyboard doesn't pop up on its own later.
    var focusOnOpen by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val open = expanded || query.isNotEmpty()

    AnimatedContent(
        targetState = open,
        modifier = modifier.fillMaxWidth(),
        label = "search"
    ) { isOpen ->
        if (isOpen) {
            LaunchedEffect(focusOnOpen) {
                if (focusOnOpen) {
                    focusRequester.requestFocus()
                    focusOnOpen = false
                }
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text(label) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = {
                        onQueryChange("")
                        expanded = false
                        focusManager.clearFocus()
                    }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = stringResource(R.string.edit_clear)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        } else {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                IconButton(
                    onClick = {
                        expanded = true
                        focusOnOpen = true
                    },
                    modifier = Modifier.size(AppButtons.SquareSize)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = label,
                        tint = appColors().searchIcon,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}