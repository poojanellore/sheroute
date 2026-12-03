package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.EmergencyContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val isLoggedIn: Boolean,
    val userName: String,
    val userEmailOrPhone: String,
    val rememberMe: Boolean,
    val contactsJson: String
)

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL_OR_PHONE = stringPreferencesKey("user_email_or_phone")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val CONTACTS_JSON = stringPreferencesKey("contacts_json")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { preferences ->
        UserPreferences(
            isLoggedIn = preferences[PreferencesKeys.IS_LOGGED_IN] ?: false,
            userName = preferences[PreferencesKeys.USER_NAME] ?: "Priya",
            userEmailOrPhone = preferences[PreferencesKeys.USER_EMAIL_OR_PHONE] ?: "",
            rememberMe = preferences[PreferencesKeys.REMEMBER_ME] ?: true,
            contactsJson = preferences[PreferencesKeys.CONTACTS_JSON] ?: ""
        )
    }

    suspend fun saveLoginState(isLoggedIn: Boolean, userName: String, emailOrPhone: String, rememberMe: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = isLoggedIn
            preferences[PreferencesKeys.USER_NAME] = userName.ifBlank { "Priya" }
            preferences[PreferencesKeys.USER_EMAIL_OR_PHONE] = emailOrPhone
            preferences[PreferencesKeys.REMEMBER_ME] = rememberMe
        }
    }

    suspend fun clearLoginState() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_LOGGED_IN] = false
        }
    }

    suspend fun updateUserName(newName: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USER_NAME] = newName
        }
    }

    suspend fun saveContactsJson(contactsJson: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CONTACTS_JSON] = contactsJson
        }
    }
}

fun serializeContacts(contacts: List<EmergencyContact>): String {
    val array = JSONArray()
    contacts.forEach { c ->
        val obj = JSONObject()
        obj.put("id", c.id)
        obj.put("name", c.name)
        obj.put("relationship", c.relationship)
        obj.put("phone", c.phone)
        obj.put("isPrimary", c.isPrimary)
        obj.put("autoShareOnNightTrip", c.autoShareOnNightTrip)
        array.put(obj)
    }
    return array.toString()
}

fun deserializeContacts(jsonStr: String): List<EmergencyContact> {
    if (jsonStr.isBlank()) return emptyList()
    return try {
        val array = JSONArray(jsonStr)
        val list = mutableListOf<EmergencyContact>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                EmergencyContact(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    relationship = obj.getString("relationship"),
                    phone = obj.getString("phone"),
                    isPrimary = obj.optBoolean("isPrimary", false),
                    autoShareOnNightTrip = obj.optBoolean("autoShareOnNightTrip", true)
                )
            )
        }
        list
    } catch (e: Exception) {
        emptyList()
    }
}
