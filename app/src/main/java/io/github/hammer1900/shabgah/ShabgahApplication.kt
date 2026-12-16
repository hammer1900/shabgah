package io.github.hammer1900.shabgah

import android.app.Application
import io.github.hammer1900.shabgah.data.PageRepository
import io.github.hammer1900.shabgah.data.ShabgahRepository

class ShabgahApplication : Application() {
    val repository: ShabgahRepository by lazy { ShabgahRepository(this) }
    val pageRepository: PageRepository by lazy { PageRepository(this) }
}
