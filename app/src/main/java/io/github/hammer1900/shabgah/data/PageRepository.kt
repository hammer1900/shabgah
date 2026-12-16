package io.github.hammer1900.shabgah.data

import android.content.Context
import android.util.LruCache
import io.github.hammer1900.shabgah.domain.QuranScript
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lazy, off-main loader/cache for per-script, per-page Quran assets (fail closed -> null). */
class PageRepository(context: Context) {
    private val assets = context.applicationContext.assets
    private val cache = LruCache<String, PageAsset>(32)
    private val mutex = Mutex()

    private fun key(script: QuranScript, page: Int): String = "${script.name}:$page"

    fun peek(script: QuranScript, page: Int): PageAsset? = cache.get(key(script, page))

    suspend fun load(script: QuranScript, page: Int): PageAsset? {
        if (page !in 1..604) return null
        val cacheKey = key(script, page)
        cache.get(cacheKey)?.let { return it }
        return withContext(Dispatchers.IO) {
            mutex.withLock {
                cache.get(cacheKey)?.let { return@withLock it }
                val raw = runCatching {
                    assets.open("quran/${script.assetDir}/pages/%03d.json".format(page))
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrNull() ?: return@withLock null
                val parsed = runCatching { PageAsset.parse(raw, script) }.getOrNull()
                    ?: return@withLock null
                if (parsed.page != page || parsed.script != script) return@withLock null
                cache.put(cacheKey, parsed)
                parsed
            }
        }
    }
}
