package com.romromyxc.sanzowada.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "sanzo_wardrobe_prefs")

class StorageManager(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val KEY_FACES = stringPreferencesKey("face_profiles_json")
    private val KEY_ACTIVE_FACE = stringPreferencesKey("active_face_id")
    private val KEY_OUTFITS = stringPreferencesKey("saved_outfits_json")

    val faceProfilesFlow: Flow<List<FaceProfile>> = context.dataStore.data.map { prefs ->
        prefs[KEY_FACES]?.let { runCatching { json.decodeFromString<List<FaceProfile>>(it) }.getOrNull() }
            ?: emptyList()
    }

    val activeFaceIdFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_FACE]
    }

    val savedOutfitsFlow: Flow<List<SavedOutfit>> = context.dataStore.data.map { prefs ->
        prefs[KEY_OUTFITS]?.let { runCatching { json.decodeFromString<List<SavedOutfit>>(it) }.getOrNull() }
            ?: emptyList()
    }

    suspend fun saveFaceProfile(profile: FaceProfile) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_FACES]
                ?.let { runCatching { json.decodeFromString<List<FaceProfile>>(it) }.getOrNull() }
                ?.toMutableList() ?: mutableListOf()
            current.removeAll { it.id == profile.id }
            current.add(0, profile)
            prefs[KEY_FACES] = json.encodeToString(current)
            prefs[KEY_ACTIVE_FACE] = profile.id
        }
    }

    suspend fun setActiveFace(id: String) {
        context.dataStore.edit { it[KEY_ACTIVE_FACE] = id }
    }

    suspend fun saveOutfit(outfit: SavedOutfit) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_OUTFITS]
                ?.let { runCatching { json.decodeFromString<List<SavedOutfit>>(it) }.getOrNull() }
                ?.toMutableList() ?: mutableListOf()
            current.removeAll { it.id == outfit.id }
            current.add(0, outfit)
            prefs[KEY_OUTFITS] = json.encodeToString(current)
        }
    }

    suspend fun deleteOutfit(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_OUTFITS]
                ?.let { runCatching { json.decodeFromString<List<SavedOutfit>>(it) }.getOrNull() }
                ?.toMutableList() ?: mutableListOf()
            current.removeAll { it.id == id }
            prefs[KEY_OUTFITS] = json.encodeToString(current)
        }
    }
}
