package `in`.nijatva.rss.data

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * A feed item, as much of one as a reader needs: a title, a link, and a date if the feed has one.
 *
 * The network is used only when the user presses refresh — never on a timer, never in the
 * background. That is what "on-demand" means in this suite's policy, and it is why this app
 * declares INTERNET at all.
 */
data class Item(val title: String, val link: String, val published: String)

data class Feed(val title: String, val items: List<Item>)

object Feeds {

    private const val TIMEOUT_MS = 15_000

    /** Fetches and parses. Returns a Result so the screen can show a real reason. */
    fun fetch(url: String): Result<Feed> = try {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "NijatvaRSS/0.1")
        }
        try {
            if (connection.responseCode !in 200..299) {
                Result.failure(IllegalStateException("HTTP ${connection.responseCode}"))
            } else {
                connection.inputStream.use { Result.success(parse(it)) }
            }
        } finally {
            connection.disconnect()
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** RSS 2.0 and Atom, which between them cover almost every feed that matters. */
    fun parse(stream: InputStream): Feed {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(stream, null)
        }

        var feedTitle = ""
        val items = mutableListOf<Item>()
        var inItem = false
        var title = ""
        var link = ""
        var published = ""

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            val name = parser.name?.lowercase().orEmpty()
            when (event) {
                XmlPullParser.START_TAG -> when (name) {
                    "item", "entry" -> { inItem = true; title = ""; link = ""; published = "" }
                    "link" -> if (inItem) {
                        // Atom puts the url in an attribute; RSS puts it in the text.
                        link = parser.getAttributeValue(null, "href") ?: parser.nextText().trim()
                    }
                }
                XmlPullParser.TEXT -> Unit
                XmlPullParser.END_TAG -> when (name) {
                    "title" -> {
                        val text = parser.text?.trim().orEmpty()
                        if (inItem) title = text else if (feedTitle.isEmpty()) feedTitle = text
                    }
                    "pubdate", "published", "updated" -> if (inItem) published = parser.text?.trim().orEmpty()
                    "item", "entry" -> {
                        if (title.isNotBlank() || link.isNotBlank()) {
                            items.add(Item(title, link, published))
                        }
                        inItem = false
                    }
                }
            }
            event = parser.next()
        }
        return Feed(feedTitle, items)
    }
}
