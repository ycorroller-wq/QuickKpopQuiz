package com.example.quizkpop

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Fond = Color(0xFF211447)
private val Rose = Color(0xFFFF7AC6)
private val Menthe = Color(0xFF7CF5D4)
private val Corail = Color(0xFFFF8A80)
private val Degrade = Brush.verticalGradient(listOf(Color(0xFF6A1B9A), Color(0xFFC2185B), Color(0xFF283593)))
private val Teintes = listOf(Color(0xFFFFD54F), Color(0xFF4FC3F7), Color(0xFFFFAB91), Color(0xFFCE93D8))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scores = Scores(this)
        setContent {
            MaterialTheme(darkColorScheme(primary = Rose, background = Fond, surface = Fond)) {
                Box(Modifier.fillMaxSize().background(Degrade)) {
                    Surface(Modifier.fillMaxSize(), color = Color.Transparent, contentColor = Color.White) { App(scores) }
                }
            }
        }
    }
}

@Composable
fun App(scores: Scores) {
    var ecran by rememberSaveable { mutableStateOf("accueil") }
    var pseudo by rememberSaveable { mutableStateOf("") }
    var dernier by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(ecran != "accueil") { ecran = "accueil" }

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (ecran) {
            "accueil" -> {
                Text("Quiz K-pop", fontSize = 44.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD54F))
                Text("10 questions. Plus vous répondez vite, plus vous marquez.")
                OutlinedTextField(pseudo, { pseudo = it.take(16) }, label = { Text("Votre pseudo") },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Button({ ecran = "jeu" }, Modifier.fillMaxWidth(), enabled = pseudo.isNotBlank()) { Text("Jouer") }
                FilledTonalButton({ ecran = "classement" }, Modifier.fillMaxWidth()) { Text("Voir le classement") }
            }
            "jeu" -> Jeu { points ->
                dernier = points
                scores.ajouter(pseudo.trim(), points)
                ecran = "classement"
            }
            else -> {
                Text("Meilleurs joueurs", fontSize = 30.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD54F))
                if (dernier > 0) Text("Votre dernière partie : $dernier points", color = Menthe)
                val liste = scores.lire()
                if (liste.isEmpty()) Text("Aucun score. Jouez une partie pour ouvrir le classement.")
                liste.forEachIndexed { i, s ->
                    Row(Modifier.fillMaxWidth()) {
                        Text("${i + 1}. ${s.pseudo}", Modifier.weight(1f), fontSize = 20.sp)
                        Text("${s.points}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                }
                Button({ ecran = "accueil" }, Modifier.fillMaxWidth()) { Text("Retour à l'accueil") }
            }
        }
    }
}

@Composable
fun Jeu(fin: (Int) -> Unit) {
    val partie = remember { QUESTIONS.shuffled().take(10) }
    var n by remember { mutableIntStateOf(0) }
    var points by remember { mutableIntStateOf(0) }
    var reponse by remember { mutableStateOf<String?>(null) }
    val question = partie[n]
    val choix = remember(n) { question.choix.shuffled() }
    val debut = remember(n) { SystemClock.elapsedRealtime() }
    val bonne = question.choix.first()

    Text("Question ${n + 1} sur ${partie.size}, $points points")
    LinearProgressIndicator(progress = { (n + 1f) / partie.size }, modifier = Modifier.fillMaxWidth())
    Text(question.texte, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
    choix.forEachIndexed { i, c ->
        val couleur = when {
            reponse == null -> Teintes[i]
            c == bonne -> Menthe
            c == reponse -> Corail
            else -> Color.LightGray
        }
        Button({
            if (reponse == null) {
                reponse = c
                val secondes = ((SystemClock.elapsedRealtime() - debut) / 1000).toInt()
                if (c == bonne) points += 100 + maxOf(0, 10 - secondes) * 10
            }
        }, Modifier.fillMaxWidth().heightIn(min = 56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = couleur)) { Text(c, color = Color(0xFF1A1033), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
    if (reponse != null) {
        Button({
            if (n == partie.lastIndex) fin(points) else { reponse = null; n++ }
        }, Modifier.fillMaxWidth()) {
            Text(if (n == partie.lastIndex) "Voir mon classement" else "Question suivante")
        }
    }
}
