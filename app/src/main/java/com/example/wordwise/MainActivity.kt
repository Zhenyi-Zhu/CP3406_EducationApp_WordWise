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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.IOException
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton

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
                Button(onClick = { navController.navigate("lookup") }) {
                    Text("Look up a word")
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
            val difficultWords = reviewModel.difficultWords.collectAsState(initial = null).value

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Statistics", style = MaterialTheme.typography.headlineLarge)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard("Total reviews", count, Modifier.weight(1f))
                    StatCard("Difficult words", difficultWords?.size, Modifier.weight(1f))
                }

                Text("Words to practise", style = MaterialTheme.typography.titleLarge)

                when {
                    difficultWords == null -> Text("Loading words…")

                    difficultWords.isEmpty() -> {
                        Text("Words you rate Again or Hard will appear here.")
                        Button(
                            onClick = {
                                navController.navigate("practice") {
                                    launchSingleTop = true
                                }
                            }
                        ) {
                            Text("Start practice")
                        }
                    }

                    else -> {
                        Text("You rated these words Again or Hard on your last review.")

                        difficultWords.forEach { word ->
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !reviewModel.isSaving,
                                onClick = {
                                    reviewModel.selectDifficultWord(word)
                                    navController.navigate("difficultPractice") {
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Text("Practise $word")
                            }
                        }
                    }
                }
            }
        }

        composable("difficultPractice") {
            val selectedWord = reviewModel.selectedDifficultWord.collectAsState().value
            val savedWords = reviewModel.vocabulary.practiceWords
                .collectAsState(initial = null).value

            if (selectedWord == null) {
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else if (savedWords == null) {
                Text("Loading word…", modifier = Modifier.padding(24.dp))
            } else {
                val definition = starterWords
                    .firstOrNull { it.word == selectedWord }?.definition
                    ?: savedWords.firstOrNull { it.word == selectedWord }?.definition

                if (definition == null) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("This word is no longer available to practise.")
                        Button(onClick = { navController.popBackStack() }) {
                            Text("Back to statistics")
                        }
                    }
                } else {
                    VocabularyCard(
                        word = selectedWord,
                        definition = definition,
                        isSaving = reviewModel.isSaving,
                        saveError = reviewModel.saveError,
                        onRate = { rating ->
                            reviewModel.rateDifficultWord(selectedWord, rating)
                        },
                        onNextWord = { navController.popBackStack() },
                        nextButtonText = "Back to statistics"
                    )
                }
            }
        }

        composable("lookup") {
            LookupScreen(reviewModel.vocabulary)
        }

        composable("settings") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Settings", style = MaterialTheme.typography.headlineLarge)
                Text("Online dictionary lookup", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Allow WordWise to send the word you enter to Free Dictionary API " +
                            "when it is not saved on this device. Saved words work offline."
                )
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onSurface
                ) {
                    Switch(
                        checked = reviewModel.onlineLookupEnabled,
                        onCheckedChange = reviewModel::setOnlineLookup,
                        modifier = Modifier.semantics {
                            contentDescription = "Allow online dictionary lookup"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: Int?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {},
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = value?.toString() ?: "…",
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}

@Composable
private fun LookupScreen(repository: VocabularyRepository) {
    var input by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<DictionaryWord?>(null) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Look up a word", style = MaterialTheme.typography.headlineLarge)

        OutlinedTextField(
            value = input,
            onValueChange = {
                input = it
                result = null
                message = ""
            },
            label = { Text("English word") },
            singleLine = true,
            enabled = !busy
        )

        Button(
            enabled = input.isNotBlank() && !busy,
            onClick = {
                if (!busy) {
                    busy = true
                    result = null
                    message = "Looking up word…"
                    scope.launch {
                        try {
                            result = repository.lookup(input)
                            message = ""
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: IllegalArgumentException) {
                            message = error.message ?: "Enter one English word."
                        } catch (error: IllegalStateException) {
                            message = error.message ?: "Lookup is unavailable."
                        } catch (error: NoSuchElementException) {
                            message = error.message ?: "Word not found."
                        } catch (_: IOException) {
                            message = "Could not reach the dictionary. Check your connection."
                        } catch (_: org.json.JSONException) {
                            message = "The dictionary returned an unreadable response."
                        } catch (_: android.database.sqlite.SQLiteException) {
                            message = "Could not read or save this word on the device."
                        } finally {
                            busy = false
                        }
                    }
                }
            }
        ) {
            Text("Search")
        }

        if (message.isNotEmpty()) Text(message)

        result?.let { entry ->
            Text(entry.word, style = MaterialTheme.typography.headlineMedium)
            Text(entry.definition)
            Text("Source: Free Dictionary API", style = MaterialTheme.typography.bodySmall)

            Button(
                enabled = !busy && !entry.inPractice,
                onClick = {
                    if (!busy) {
                        busy = true
                        scope.launch {
                            try {
                                repository.addToPractice(entry.word)
                                result = entry.copy(inPractice = true)
                                message = ""
                            } catch (_: android.database.sqlite.SQLiteException) {
                                message = "Could not add this word. Please try again."
                            } finally {
                                busy = false
                            }
                        }
                    }
                }
            ) {
                Text(if (entry.inPractice) "Added to practice" else "Add to practice")
            }
        }
    }
}

@Composable
private fun PracticeScreen(reviewModel: ReviewViewModel) {
    val savedWords = reviewModel.vocabulary.practiceWords
        .collectAsState(initial = null).value

    if (savedWords == null) {
        Text("Loading words…", modifier = Modifier.padding(24.dp))
        return
    }

    val words = remember(savedWords) {
        (starterWords + savedWords.map { VocabularyWord(it.word, it.definition) })
            .distinctBy { it.word }
    }

    val index = reviewModel.wordIndex.collectAsState().value
    val currentWord = words[index % words.size]

    VocabularyCard(
        word = currentWord.word,
        definition = currentWord.definition,
        isSaving = reviewModel.isSaving,
        saveError = reviewModel.saveError,
        onRate = { rating ->
            reviewModel.rateWord(index, currentWord.word, rating, words.size)
        },
        onNextWord = {
            reviewModel.skipWord(index, words.size)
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
    onNextWord: () -> Unit,
    nextButtonText: String = "Next word"
) {
    var revealed by rememberSaveable(word) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Vocabulary practice",
            style = MaterialTheme.typography.titleLarge
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = word,
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = if (revealed) definition
                    else "Can you recall the meaning of this word?",
                    style = MaterialTheme.typography.bodyLarge
                )

                Button(
                    onClick = { revealed = !revealed },
                    enabled = !isSaving
                ) {
                    Text(if (revealed) "Hide definition" else "Show definition")
                }
            }
        }

        if (revealed) {
            Text(
                text = "How well did you remember this word?",
                style = MaterialTheme.typography.titleMedium
            )

            RecallRating.entries.chunked(2).forEach { rowRatings ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowRatings.forEach { rating ->
                        OutlinedButton(
                            onClick = { onRate(rating) },
                            enabled = !isSaving,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(rating.name)
                        }
                    }
                }
            }
        }

        if (saveError != null) {
            Text(saveError, color = MaterialTheme.colorScheme.error)
        }

        TextButton(onClick = onNextWord, enabled = !isSaving) {
            Text(nextButtonText)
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