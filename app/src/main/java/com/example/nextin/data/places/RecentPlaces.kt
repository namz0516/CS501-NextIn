package com.example.nextin.data.places

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.catch
import androidx.datastore.preferences.core.emptyPreferences
import java.io.IOException

private val Context.recentPlacesStore by preferencesDataStore(name = "recent_places")
class RecentPlaces(context: Context) {
    private val store = context.applicationContext.recentPlacesStore
    private val auth = FirebaseAuth.getInstance()
    private fun key(uid: String) = stringPreferencesKey("ordered_place_ids_$uid")
    private val users = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }
    private fun decode(value: String?) = value.orEmpty().split("\n").filter { it.isNotBlank() }
    val ids = store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .combine(users) { prefs, uid -> if (uid == null) emptyList() else decode(prefs[key(uid)]) }
    suspend fun record(id: String) {
        if (!id.startsWith("google-demo:")) return
        val uid = auth.currentUser?.uid ?: return
        val key = key(uid)
        store.edit { prefs -> prefs[key] = (listOf(id) + decode(prefs[key]).filterNot { it == id }).take(12).joinToString("\n") }
    }
    suspend fun clear() {
        val uid = auth.currentUser?.uid ?: return
        store.edit { it.remove(key(uid)) }
    }
}
