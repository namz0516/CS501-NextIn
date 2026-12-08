package com.example.nextin.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.sp
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.google.android.libraries.places.api.model.PhotoMetadata

@Composable
internal fun PhotoAttribution(metadata: PhotoMetadata) {
    val attribution = remember(metadata) {
        val linkStyles = TextLinkStyles(style = SpanStyle(textDecoration = TextDecoration.Underline))
        buildAnnotatedString {
            val providerAttribution = metadata.attributions.orEmpty()
            if (providerAttribution.isNotBlank()) {
                append(AnnotatedString.fromHtml(providerAttribution, linkStyles))
            }
            for (author in metadata.authorAttributions?.asList().orEmpty()) {
                if (length > 0) append("\n")
                val profile = author.uri
                if (profile.isNullOrBlank()) {
                    append(author.name)
                } else {
                    withLink(LinkAnnotation.Url(profile, linkStyles)) {
                        append(author.name)
                    }
                }
            }
        }
    }
    if (attribution.isNotBlank()) {
        Text(attribution, style = Label.copy(fontSize = 10.sp), color = NextIn.colors.muted)
    }
}
