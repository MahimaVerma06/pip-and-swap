package com.pipandswap.app.data

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class Profile(
    val name: String,
    val email: String,
    val games: Int,
    val wins: Int,
    val totalNet: Int,
    val bestNet: Int,
)

/**
 * v1 account storage: everything stays on this device (SharedPreferences).
 * Passwords are never stored, only a salted PBKDF2 hash.
 * To move to real cloud accounts later, replace this class with a Firebase Auth
 * + Firestore implementation that keeps the same public functions.
 */
class ProfileStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pipandswap", Context.MODE_PRIVATE)

    private fun users(): JSONObject = JSONObject(prefs.getString("users", "{}") ?: "{}")
    private fun saveUsers(u: JSONObject) = prefs.edit().putString("users", u.toString()).apply()

    fun current(): Profile? {
        val email = prefs.getString("session", null) ?: return null
        val u = users().optJSONObject(email) ?: return null
        return Profile(
            u.optString("name"), email, u.optInt("games"), u.optInt("wins"),
            u.optInt("totalNet"), u.optInt("bestNet"),
        )
    }

    /** Returns null on success, or a message to show the user. */
    fun signUp(name: String, emailRaw: String, password: String): String? {
        val email = emailRaw.trim().lowercase()
        if (name.trim().length < 2) return "Please enter your name"
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) return "Please enter a valid email"
        if (password.length < 8) return "Password needs at least 8 characters"
        val all = users()
        if (all.has(email)) return "An account with this email already exists"
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val u = JSONObject()
            .put("name", name.trim())
            .put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .put("hash", hash(password, salt))
        all.put(email, u)
        saveUsers(all)
        prefs.edit().putString("session", email).apply()
        return null
    }

    fun signIn(emailRaw: String, password: String): String? {
        val email = emailRaw.trim().lowercase()
        val u = users().optJSONObject(email) ?: return "Email or password is incorrect"
        val salt = Base64.decode(u.optString("salt"), Base64.NO_WRAP)
        if (hash(password, salt) != u.optString("hash")) return "Email or password is incorrect"
        prefs.edit().putString("session", email).apply()
        return null
    }

    fun signOut() = prefs.edit().remove("session").apply()

    /** App stores require that an account created in the app can be deleted in the app. */
    fun deleteAccount() {
        val email = prefs.getString("session", null) ?: return
        val all = users()
        all.remove(email)
        saveUsers(all)
        signOut()
    }

    fun recordGame(net: Int, won: Boolean) {
        val email = prefs.getString("session", null) ?: return
        val all = users()
        val u = all.optJSONObject(email) ?: return
        val games = u.optInt("games")
        u.put("games", games + 1)
        u.put("wins", u.optInt("wins") + if (won) 1 else 0)
        u.put("totalNet", u.optInt("totalNet") + net)
        u.put("bestNet", if (games == 0) net else maxOf(u.optInt("bestNet"), net))
        saveUsers(all)
    }

    // Kids Zone keeps no personal data: just stars and stickers on this device.
    fun kidsStars(): Int = prefs.getInt("kidsStars", 0)

    fun kidsStickers(): List<String> {
        val arr = JSONArray(prefs.getString("kidsStickers", "[]") ?: "[]")
        return List(arr.length()) { arr.getString(it) }
    }

    fun addKidsReward(stars: Int, sticker: String) {
        val list = kidsStickers().toMutableList()
        if (sticker !in list) list.add(sticker)
        prefs.edit()
            .putInt("kidsStars", kidsStars() + stars)
            .putString("kidsStickers", JSONArray(list).toString())
            .apply()
    }

    private fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 100_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
