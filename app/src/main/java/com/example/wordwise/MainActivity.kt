package com.example.wordwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.wordwise.ui.theme.WordWiseTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModelProvider

private data class VocabularyWord(val word: String, val definition: String)

private val starterWords = listOf(
    VocabularyWord("resilient", "Able to recover after difficulties."),
    VocabularyWord("adapt", "To adjust to a change.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val reviewModel = ViewModelProvider(this)[ReviewViewModel::class.java]
        setContent {
            WordWiseTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    WordWiseApp(
                        reviewModel = reviewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun WordWiseApp(
    reviewModel: ReviewViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("WordWise", style = MaterialTheme.typography.headlineLarge)
                Text("Recall each word before revealing its definition.")

                Button(onClick = { navController.navigate("practice") }) {
                    Text("Start practice")
                }
                Button(onClick = { navController.navigate("statistics") }) {
                    Text("Statistics")
                }
                Button(onClick = { navController.navigate("settings") }) {
                    Text("Settings")
                }
            }
        }

        composable("practice") {
            PracticeScreen(reviewModel)
        }

        composable("statistics") {
            val count = reviewModel.reviewCount.collectAsState(initial = null).value

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Statistics", style = MaterialTheme.typography.headlineLarge)
                Text(count?.let { "Total reviews: $it" } ?: "Loading reviews…")
            }
        }

        composable("settings") {
            Text(
                text = "Settings",
                modifier = Modifier.padding(24.dp),
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Composable
private fun PracticeScreen(reviewModel: ReviewViewModel) {
    val index = reviewModel.wordIndex.collectAsState().value
    val currentWord = starterWords[index]

    VocabularyCard(
        word = currentWord.word,
        definition = currentWord.definition,
        isSaving = reviewModel.isSaving,
        saveError = reviewModel.saveError,
        onRate = { rating ->
            reviewModel.rateWord(index, currentWord.word, rating, starterWords.size)
        },
        onNextWord = {
            reviewModel.skipWord(index, starterWords.size)
        }
    )
}

@Composable
fun VocabularyCard(
    modifier: Modifier = Modifier,
    word: String,
    definition: String,
    isSaving: Boolean,
    saveError: String?,
    onRate: (RecallRating) -> Unit,
    onNextWord: () -> Unit
) {

    val (revealed, setRevealed) = rememberSaveable(word) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("WordWise", style = MaterialTheme.typography.titleMedium)
        Text(word, style = MaterialTheme.typography.headlineLarge)

        if (revealed) {
            Text(definition)
        } else {
            Text("Can you recall the meaning of this word?")
        }

        Button(
            onClick = { setRevealed(!revealed) },
            enabled = !isSaving
        ) {
            Text(if (revealed) "Hide definition" else "Show definition")
        }

        if (revealed) {
            Text("How well did you remember this word?")

            RecallRating.entries.forEach { rating ->
                Button(
                    onClick = { onRate(rating) },
                    enabled = !isSaving
                ) {
                    Text(rating.name)
                }
            }
        }

        if (saveError != null) {
            Text(saveError, color = MaterialTheme.colorScheme.error)
        }

        Button(onClick = onNextWord, enabled = !isSaving) {
            Text("Next word")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VocabularyCardPreview() {
    WordWiseTheme {
        VocabularyCard(
            word = "resilient",
            definition = "Able to recover after difficulties.",
            isSaving = false,
            saveError = null,
            onRate = {},
            onNextWord = {}
        )
    }
}