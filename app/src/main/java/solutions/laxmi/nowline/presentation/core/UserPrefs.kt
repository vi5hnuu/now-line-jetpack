package solutions.laxmi.nowline.presentation.core

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

object UserPrefs {
    private val Context.dataStore by preferencesDataStore("user_prefs")
    private val BIRTHDAY = stringPreferencesKey("birthday")

    suspend fun saveBirthday(context: Context, date: String) {
        context.dataStore.edit { it[BIRTHDAY] = date }
    }

    suspend fun getBirthday(context: Context): String? {
        return context.dataStore.data.first()[BIRTHDAY]
    }
}
