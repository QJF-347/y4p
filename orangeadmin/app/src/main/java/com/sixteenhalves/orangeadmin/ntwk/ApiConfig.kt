package com.sixteenhalves.orangeadmin.ntwk

/** Server address shared by the Retrofit client and image URL resolution. */
object ApiConfig {
    const val BASE_URL = "https://y4p.onrender.com/"
}

/**
 * Product images come back as paths relative to the API root (e.g.
 * `/api/v1/media/<id>.png`), so they must be made absolute before Coil or the
 * POS can load them. Fully-qualified URLs are left untouched.
 */
fun absoluteMediaUrl(url: String?): String? {
    val trimmed = url?.trim().orEmpty()
    if (trimmed.isEmpty()) return null
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed
    return ApiConfig.BASE_URL.trimEnd('/') + "/" + trimmed.trimStart('/')
}
