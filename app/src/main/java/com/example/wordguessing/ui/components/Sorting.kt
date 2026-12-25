package com.example.wordguessing.ui.components

import java.text.Collator

/**
 * Sorts text the way the current language does, so accented letters and ñ land where a reader
 * expects them (Á next to A, Ñ after N) instead of after Z.
 */
fun alphabeticalComparator(): Comparator<String> {
    val collator = Collator.getInstance()
    return Comparator { a, b -> collator.compare(a, b) }
}