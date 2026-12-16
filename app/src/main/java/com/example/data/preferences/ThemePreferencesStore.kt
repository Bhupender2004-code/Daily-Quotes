package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

private val Context.themeDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "daily_quotes_preferences")

class ThemePreferencesStore(private val dataStore: DataStore<Preferences>) {
  constructor(context: Context) : this(context.applicationContext.themeDataStore)

  private val themeModeKey = stringPreferencesKey("theme_mode")

  val themeModeFlow: Flow<ThemeMode> =
    dataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { preferences ->
        val raw = preferences[themeModeKey]
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
      }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { preferences -> preferences[themeModeKey] = mode.name }
  }
}
