package com.example.quizkpop

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Score(val pseudo: String, val points: Int)

// Classement local : meilleur score de chaque joueur, top 10.
class Scores(context: Context) {
    private val prefs = context.getSharedPreferences("classement", Context.MODE_PRIVATE)

    fun lire(): List<Score> {
        val a = JSONArray(prefs.getString("scores", "[]"))
        return List(a.length()) {
            val o = a.getJSONObject(it)
            Score(o.getString("p"), o.getInt("s"))
        }
    }

    fun ajouter(pseudo: String, points: Int) {
        val top = (lire() + Score(pseudo, points))
            .sortedByDescending { it.points }
            .distinctBy { it.pseudo.lowercase() }
            .take(10)
        val a = JSONArray()
        top.forEach { a.put(JSONObject().put("p", it.pseudo).put("s", it.points)) }
        prefs.edit().putString("scores", a.toString()).apply()
    }
}
