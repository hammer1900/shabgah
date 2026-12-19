package io.github.hammer1900.shabgah.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.hammer1900.shabgah.domain.AppState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.shabgahDataStore by preferencesDataStore(name = "shabgah_state")

/**
 * App-scoped persistence for the one versioned JSON state blob.
 * Writes are serialized through a single IO consumer; each call writes one
 * complete atomic DataStore edit. Reader state is transient; the saved
 * reading position is part of the state blob.
 */
class ShabgahRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dataStore = appContext.shabgahDataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val writeQueue = Channel<AppState>(Channel.UNLIMITED)

    private val _state = MutableStateFlow<AppState?>(null)
    val state: StateFlow<AppState?> = _state

    private val _tourSeen = MutableStateFlow<Boolean?>(null)
    val tourSeen: StateFlow<Boolean?> = _tourSeen

    @Volatile
    private var canPersist: Boolean = true

    init {
        scope.launch {
            runCatching { load() }.onFailure {
                _tourSeen.value = true
                _state.value = AppState()
            }
        }
        scope.launch {
            for (next in writeQueue) {
                if (!canPersist) continue
                runCatching {
                    dataStore.edit { prefs ->
                        prefs[STATE_KEY] = StateCodec.encode(next)
                    }
                }
            }
        }
    }

    private suspend fun load() {
        val prefs = dataStore.data.first()
        val raw = prefs[STATE_KEY]
        val explicitTourSeen = prefs[TOUR_SEEN_KEY]
        if (raw == null) {
            // Fresh install: the contextual tour is still available. With an
            // existing state blob (pre-release/upgrade), never auto-tour.
            _tourSeen.value = explicitTourSeen ?: false
            _state.value = AppState()
            return
        }
        _tourSeen.value = explicitTourSeen ?: true
        try {
            _state.value = StateCodec.decode(raw)
        } catch (e: UnsupportedSchemaException) {
            // Never overwrite an unknown newer state blob.
            canPersist = false
            _state.value = AppState()
        } catch (e: CorruptStateException) {
            // Preserve the raw corrupt blob in a backup key before a fresh
            // fallback state can ever be written over the primary key.
            runCatching {
                dataStore.edit { backup ->
                    if (backup[CORRUPT_BACKUP_KEY] == null) {
                        backup[CORRUPT_BACKUP_KEY] = raw
                    }
                }
            }
            _state.value = AppState()
        }
    }

    /**
     * Updates the in-memory state immediately and queues one atomic DataStore
     * write for the whole state blob (Place + counts + night/cycle in one edit).
     */
    fun persist(next: AppState) {
        if (!canPersist) return
        _state.value = next
        writeQueue.trySend(next)
    }

    /** Marks the one-time contextual tour seen (written at tour start). */
    fun markTourSeen() {
        if (_tourSeen.value == true) return
        _tourSeen.value = true
        if (!canPersist) return
        scope.launch {
            runCatching {
                dataStore.edit { prefs -> prefs[TOUR_SEEN_KEY] = true }
            }
        }
    }

    private companion object {
        val STATE_KEY = stringPreferencesKey("state_json_v1")
        val CORRUPT_BACKUP_KEY = stringPreferencesKey("state_json_corrupt_backup")
        val TOUR_SEEN_KEY = booleanPreferencesKey("tour_seen_v1")
    }
}
