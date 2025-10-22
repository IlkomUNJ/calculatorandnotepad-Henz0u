package com.example.greetingcard

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

fun AnnotatedString.stylesToString(): String {
    if (this.spanStyles.isEmpty()) return ""

    return this.spanStyles.joinToString("|") { range ->
        val isBold = range.item.fontWeight == FontWeight.Bold
        val isItalic = range.item.fontStyle == FontStyle.Italic
        val fontSize = if (range.item.fontSize.value > 0f) range.item.fontSize.value.toInt() else 0

        "${range.start},${range.end},$isBold,$isItalic,$fontSize"
    }
}

fun String.toStyledAnnotatedString(text: String): AnnotatedString {
    if (this.isEmpty() || text.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        append(text)

        val styleEntries = this@toStyledAnnotatedString.split("|")
        for (entry in styleEntries) {
            if (entry.isEmpty()) continue

            val parts = entry.split(",")
            if (parts.size != 5) continue

            try {
                val start = parts[0].toInt()
                val end = parts[1].toInt()
                val isBold = parts[2].toBoolean()
                val isItalic = parts[3].toBoolean()
                val fontSize = parts[4].toInt()

                if (start >= 0 && end <= text.length && start < end) {
                    addStyle(
                        SpanStyle(
                            fontWeight = if (isBold) FontWeight.Bold else null,
                            fontStyle = if (isItalic) FontStyle.Italic else null,
                            fontSize = if (fontSize > 0) fontSize.sp else androidx.compose.ui.unit.TextUnit.Unspecified
                        ),
                        start,
                        end
                    )
                }
            } catch (e: Exception) {
                continue
            }
        }
    }
}
