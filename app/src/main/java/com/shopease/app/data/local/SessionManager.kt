package com.shopease.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.shopease.app.data.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

// Keeps the logged-in user on the device, so the app opens straight to Home next time.
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    val currentUser: Flow<User?> = context.sessionDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            val id = prefs[KEY_ID] ?: return@map null
            User(
                id = id,
                fullName = prefs[KEY_NAME].orEmpty(),
                email = prefs[KEY_EMAIL].orEmpty(),
                imageUrl = prefs[KEY_IMAGE],
                isLocalAccount = prefs[KEY_LOCAL] ?: true
            )
        }

    suspend fun saveUser(user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ID] = user.id
            prefs[KEY_NAME] = user.fullName
            prefs[KEY_EMAIL] = user.email
            prefs[KEY_LOCAL] = user.isLocalAccount
            val image = user.imageUrl
            if (image != null) prefs[KEY_IMAGE] = image else prefs.remove(KEY_IMAGE)
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_ID = intPreferencesKey("user_id")
        val KEY_NAME = stringPreferencesKey("full_name")
        val KEY_EMAIL = stringPreferencesKey("email")
        val KEY_IMAGE = stringPreferencesKey("image_url")
        val KEY_LOCAL = booleanPreferencesKey("is_local_account")
    }
}