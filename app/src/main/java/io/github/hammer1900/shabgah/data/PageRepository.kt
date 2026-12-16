package io.github.hammer1900.shabgah.data

import android.content.Context
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Lazy, off-main loader/cache for per-page Quran assets (fail closed -> null). */
class PageRepository(context: Context) {
    private val assets = context.applicationContext.assets
    private val cache = LruCache<Int, PageAsset>(16)
    private val mutex = Mutex()

    fun peek(page: Int): PageAsset? = cache.get(page)

    suspend fun load(page: Int): PageAsset? {
        if (page !in 1..604) return null
        cache.get(page)?.let { return it }
        return withContext(Dispatchers.IO) {
            mutex.withLock {
                cache.get(page)?.let { return@withLock it }
                val raw = runCatching {
                    assets.open("quran/pages/%03d.json".format(page))
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrNull() ?: return@withLock null
                val parsed = runCatching { PageAsset.parse(raw) }.getOrNull()
                    ?: return@withLock null
                if (parsed.page != page) return@withLock null
                cache.put(page, parsed)
                parsed
            }
        }
    }
}
