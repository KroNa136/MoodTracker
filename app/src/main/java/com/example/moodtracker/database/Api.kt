package com.example.moodtracker.database

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.moodtracker.R
import com.example.moodtracker.dataclasses.Entry
import com.example.moodtracker.dataclasses.User
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class Api(private val context: Context) {
    companion object {
        const val USER_NAME_PREFS_KEY = "user_name"
        const val USER_EMAIL_PREFS_KEY = "user_email"
    }
    private val userIdPrefsKey = "user_id"
    private val accessTokenPrefsKey = "access_token"
    private val MODE_PRIVATE: Int = 0
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(context.getString(
        R.string.shared_preferences_name), MODE_PRIVATE)

    private var userId = sharedPreferences.getString(userIdPrefsKey, null)
    private var accessToken = sharedPreferences.getString(accessTokenPrefsKey, null)

    private val serverUrl = "http://192.168.0.110:5151/"

    private val emptyUUID = "00000000-0000-0000-0000-000000000000"
    private val emptyTimestamp = "1970-01-01T00:00:00.000Z"

    // ==================== USERS ====================

    // Create
    @Throws(IOException::class)
    fun createUser(name: String, email: String, password: String): Boolean {
        val urlString = serverUrl + "Users/Create"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")

            val json = JSONObject().apply {
                put("id", emptyUUID)
                put("name", name)
                put("email", email)
                put("password", password)
                put("entries", JSONArray())
            }

            connection.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // Edit
    @Throws(IOException::class)
    fun editUser(name: String, email: String, password: String): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Users/Edit?id=$userId"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "PUT"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val json = JSONObject().apply {
                put("id", userId)
                put("name", name)
                put("email", email)
                put("password", password)
                put("entries", JSONArray())
            }

            connection.outputStream.use {
                val jsonString = json.toString()
                it.write(jsonString.toByteArray(Charsets.UTF_8))
            }

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // Delete
    @Throws(IOException::class)
    fun deleteUser(): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Users/Delete?id=$userId"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // Login
    @Throws(IOException::class)
    fun login(email: String, password: String): Boolean {
        val loginUrlString = serverUrl + "Users/Login?email=$email&password=$password"
        val loginUrl = URL(loginUrlString)
        val loginConnection = loginUrl.openConnection() as HttpURLConnection

        val getAccessTokenUrlString = serverUrl + "Users/GetAccessToken?email=$email&password=$password"
        val getAccessTokenUrl = URL(getAccessTokenUrlString)
        val getAccessTokenConnection = getAccessTokenUrl.openConnection() as HttpURLConnection

        return try {
            loginConnection.requestMethod = "GET"
            loginConnection.connectTimeout = 5000
            loginConnection.readTimeout = 5000

            getAccessTokenConnection.requestMethod = "GET"
            getAccessTokenConnection.connectTimeout = 5000
            getAccessTokenConnection.readTimeout = 5000

            if (loginConnection.responseCode != HttpURLConnection.HTTP_OK ||
                getAccessTokenConnection.responseCode != HttpURLConnection.HTTP_OK) {
                false
            } else {
                val userJson = loginConnection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val user = parseUserFromJson(userJson)

                val token = getAccessTokenConnection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                saveUserData(user.id, user.name, user.email, token)
                true
            }
        } finally {
            loginConnection.disconnect()
            getAccessTokenConnection.disconnect()
        }
    }

    // Logout
    fun logout() {
        sharedPreferences.edit(true) {
            remove(userIdPrefsKey)
            remove(USER_NAME_PREFS_KEY)
            remove(USER_EMAIL_PREFS_KEY)
            remove(accessTokenPrefsKey)
        }
    }

    private fun saveUserData(id: String, name: String, email: String, token: String) {
        userId = id
        accessToken = token

        sharedPreferences.edit(true) {
            putString(userIdPrefsKey, id)
            putString(USER_NAME_PREFS_KEY, name)
            putString(USER_EMAIL_PREFS_KEY, email)
            putString(accessTokenPrefsKey, token)
        }
    }

    // VerifyAccessToken
    @Throws(IOException::class)
    fun verifyAccessToken(): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Users/VerifyAccessToken"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // GetRecommendationType
    @Throws(IOException::class)
    fun getRecommendationType(): String {
        if (accessToken == null)
            return ""

        val urlString = serverUrl + "Users/GetRecommendationType?id=$userId"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val responseText = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            responseText
        } finally {
            connection.disconnect()
        }
    }

    // ==================== ENTRIES ====================

    // GetAllFromUser
    @Throws(IOException::class)
    fun getAllEntriesFromUser(): Array<Entry> {
        if (accessToken == null)
            return emptyArray()

        val urlString = serverUrl + "Entries/GetAllFromUser?id=$userId"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val responseText = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parseEntriesFromJson(responseText)
        } finally {
            connection.disconnect()
        }
    }

    // GetAllFromUserForToday
    @Throws(IOException::class)
    fun getAllEntriesFromUserForToday(): Array<Entry> {
        if (accessToken == null)
            return emptyArray()

        val urlString = serverUrl + "Entries/GetAllFromUserForToday?id=$userId"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val responseText = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parseEntriesFromJson(responseText)
        } finally {
            connection.disconnect()
        }
    }


    // Get
    @Throws(IOException::class)
    fun getEntry(id: String): Entry? {
        if (accessToken == null)
            return null

        val urlString = serverUrl + "Entries/Get?id=$id"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val responseText = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parseEntryFromJson(responseText)
        } finally {
            connection.disconnect()
        }
    }

    // Create
    @Throws(IOException::class)
    fun createEntry(mood: Int, note: String?): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Entries/Create"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val json = JSONObject().apply {
                put("id", emptyUUID)
                put("authorId", userId)
                put("publicationTimestamp", emptyTimestamp)
                put("mood", mood)
                put("note", if (note == null || note.isEmpty()) null else note)
                put("author", null)
            }

            connection.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // Edit
    @Throws(IOException::class)
    fun editEntry(id: String, publicationTimestamp: String, mood: Int, note: String?): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Entries/Edit?id=$id"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "PUT"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            val json = JSONObject().apply {
                put("id", id)
                put("authorId", userId)
                put("publicationTimestamp", publicationTimestamp)
                put("mood", mood)
                put("note", note)
                put("author", null)
            }

            connection.outputStream.use {
                it.write(json.toString().toByteArray(Charsets.UTF_8))
            }

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // Delete
    @Throws(IOException::class)
    fun deleteEntry(id: String): Boolean {
        if (accessToken == null)
            return false

        val urlString = serverUrl + "Entries/Delete?id=$id"
        val url = URL(urlString)
        val connection = url.openConnection() as HttpURLConnection

        return try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.setRequestProperty("Authorization", "Bearer $accessToken")

            connection.responseCode == HttpURLConnection.HTTP_OK
        } finally {
            connection.disconnect()
        }
    }

    // ==================== JSON PARSING ====================

    private fun parseUserFromJson(json: String): User {
        val jsonObject = JSONObject(json)

        return User(
            id = jsonObject.getString("id"),
            name = jsonObject.getString("name"),
            email = jsonObject.getString("email"),
            password = jsonObject.getString("password"),
        )
    }

    private fun parseEntriesFromJson(json: String): Array<Entry> {
        val jsonArray = JSONArray(json)
        val result = mutableListOf<Entry>()

        for (i in 0 until jsonArray.length()) {
            val objString = jsonArray.getJSONObject(i).toString()
            val entry = parseEntryFromJson(objString)
            result.add(entry)
        }

        return result.toTypedArray()
    }

    private fun parseEntryFromJson(json: String): Entry {
        val jsonObject = JSONObject(json)

        return Entry(
            id = jsonObject.getString("id"),
            authorId = jsonObject.getString("authorId"),
            publicationTimestamp = jsonObject.getString("publicationTimestamp"),
            mood = jsonObject.getInt("mood"),
            note = if (jsonObject.has("note") && !jsonObject.isNull("note"))
                jsonObject.getString("note")
            else
                null
        )
    }
}