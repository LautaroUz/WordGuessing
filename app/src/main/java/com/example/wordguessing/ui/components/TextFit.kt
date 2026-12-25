package com.example.wordguessing.ui.components

import androidx.compose.ui.text.TextLayoutResult

/** True if a line ends in the middle of a word (a word too long for the width gets cut up). */
fun TextLayoutResult.splitsAWord(text: String): Boolean {
    for (line in 0 until lineCount - 1) {
        val end = getLineEnd(line)
        if (end in 1 until text.length) {
            val before = text[end - 1]
            val after = text[end]
            if (!before.isWhitespace() && !after.isWhitespace() && before != '-') return true
        }
    }
    return false
}