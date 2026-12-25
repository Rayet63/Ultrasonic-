/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.ui.utils

fun String.resize(
    width: Int? = null,
    height: Int? = null,
): String {
    if (width == null && height == null) return this

    // i.ytimg.com handling (YouTube video thumbnails)
    // These URLs use a filename-based quality system:
    // We use maxresdefault (1280x720) for the large player thumbnail (width >= 1200) for the best quality,
    // and hqdefault (480x360) for lists and grids to ensure extremely fast loading and absolute reliability.
    if (this.contains("i.ytimg.com")) {
        val targetQuality = if (width != null && width >= 1200) "maxresdefault.jpg" else "hqdefault.jpg"
        return this.replace(
            Regex("(default|mqdefault|hqdefault|sddefault|maxresdefault)\\.jpg"),
            targetQuality
        )
    }

    // googleusercontent.com handling (includes lh3-lh6, yt3, etc.)
    if (this.contains("googleusercontent.com") && this.contains("=w")) {
        val baseUrl = this.split("=w")[0]
        val w = width ?: 0
        val h = height ?: width ?: 0
        // Reverting to l90-rj (JPEG) for better compatibility while keeping high resolution
        return "$baseUrl=w$w-h$h-p-l90-rj"
    }

    // yt3.ggpht.com handling (avatars)
    if (this.contains("yt3.ggpht.com")) {
        // Correctly strip any existing size parameter (=s... or -s...) before appending the new one
        val baseUrl = this.split("=")[0].split("-s")[0]
        return "$baseUrl=s${width ?: height}"
    }

    // Fallback for other lh3-style URLs that might not have =w yet
    "https://lh\\d\\.googleusercontent\\.com/.*".toRegex().matchEntire(this)?.let {
        val w = width ?: 0
        val h = height ?: width ?: 0
        return "${this.split("=")[0]}=w$w-h$h-p-l90-rj"
    }

    // Generic fallback (e.g. lh3.googleusercontent.com without "=w", or
    // other CDN artwork URLs): rewrite an existing size token when present,
    // otherwise return unchanged. Never invents query params the host may
    // reject.
    val w = width ?: height
    if (w != null) {
        Regex("=w\\d+").replaceFirst(this, "=w$w").let { if (it != this) return it }
        Regex("=s\\d+").replaceFirst(this, "=s$w").let { if (it != this) return it }
        Regex("-w\\d+").replaceFirst(this, "-w$w").let { if (it != this) return it }
        Regex("([?&]w=)\\d+").replaceFirst(this, "\${1}$w").let { if (it != this) return it }
        Regex("([?&]width=)\\d+").replaceFirst(this, "\${1}$w").let { if (it != this) return it }
        Regex("/w\\d+/").replaceFirst(this, "/w$w/").let { if (it != this) return it }
        Regex("-(w\\d+)-(h\\d+)").replaceFirst(this, "-w$w-h$w").let { if (it != this) return it }
    }

    return this
}
