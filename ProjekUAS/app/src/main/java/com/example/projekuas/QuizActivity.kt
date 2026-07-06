package com.example.projekuas

import android.content.res.ColorStateList
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.projekuas.data.local.AppDatabase
import com.example.projekuas.data.local.Vocabulary
import com.example.projekuas.databinding.ActivityQuizBinding
import kotlinx.coroutines.launch

class QuizActivity : AppCompatActivity() {
    private lateinit var binding: ActivityQuizBinding
    private var vocabularyList: List<Vocabulary> = listOf()
    private var currentQuestionIndex = 0
    private var score = 0
    private val totalQuestions = 55
    private lateinit var currentQuestion: Vocabulary
    private lateinit var options: List<String>
    private var quizCategory: String = "Umum"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)

        quizCategory = intent.getStringExtra("QUIZ_CATEGORY") ?: "Umum"

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Ujian: $quizCategory"
        binding.toolbar.setNavigationOnClickListener { finish() }

        loadQuizData()
    }

    private fun loadQuizData() {
        val database = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            // Get all vocab to shuffle options
            val allVocabForOptions = database.vocabularyDao().getRandomVocabulary(150)
            
            // Get specific vocab for the questions
            val allCategoryVocab = database.vocabularyDao().getAllVocabularySync().filter { it.category == quizCategory }
            
            if (allCategoryVocab.size < 4) {
                Toast.makeText(this@QuizActivity, "Kosakata kategori $quizCategory tidak cukup!", Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }
            
            // Adjust totalQuestions if there's not enough data, but target 55
            val actualTotal = if (allCategoryVocab.size < totalQuestions) allCategoryVocab.size else totalQuestions
            vocabularyList = allCategoryVocab.shuffled().take(actualTotal)
            showNextQuestion(allVocabForOptions)
        }
    }

    private fun showNextQuestion(allVocab: List<Vocabulary>) {
        if (currentQuestionIndex < vocabularyList.size) {
            currentQuestion = vocabularyList[currentQuestionIndex]
            
            val otherMeanings = allVocab.filter { it.meaning != currentQuestion.meaning }
                .map { it.meaning }
                .shuffled()
                .take(3)
            
            options = (otherMeanings + currentQuestion.meaning).shuffled()

            updateUI(allVocab)
        } else {
            showResultDialog()
        }
    }

    private fun updateUI(allVocab: List<Vocabulary>) {
        binding.tvQuestionCount.text = "Soal: ${currentQuestionIndex + 1}/${vocabularyList.size}"
        binding.progressBar.progress = ((currentQuestionIndex + 1) * 100) / vocabularyList.size
        binding.tvQuestionWord.text = currentQuestion.kanji_word

        val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
        buttons.forEachIndexed { index, button ->
            button.text = options[index]
            button.isEnabled = true
            button.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary))
            button.setTextColor(ContextCompat.getColor(this, R.color.white))
            button.setOnClickListener { handleAnswer(button, options[index], allVocab) }
        }
    }

    private fun handleAnswer(selectedButton: Button, selectedAnswer: String, allVocab: List<Vocabulary>) {
        listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4).forEach { it.isEnabled = false }

        if (selectedAnswer == currentQuestion.meaning) {
            score++
            selectedButton.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.green_success))
            selectedButton.setTextColor(ContextCompat.getColor(this, R.color.white))
        } else {
            selectedButton.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.primary))
            selectedButton.setTextColor(ContextCompat.getColor(this, R.color.white))
            
            val buttons = listOf(binding.btnOption1, binding.btnOption2, binding.btnOption3, binding.btnOption4)
            val correctIndex = options.indexOf(currentQuestion.meaning)
            buttons[correctIndex].backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.green_success))
            buttons[correctIndex].setTextColor(ContextCompat.getColor(this, R.color.white))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            currentQuestionIndex++
            showNextQuestion(allVocab)
        }, 1500)
    }

    private fun showResultDialog() {
        val percentage = (score.toDouble() / totalQuestions.toDouble()) * 100
        val isPassed = percentage >= 65
        val message = if (isPassed) "Hebat! Kamu lulus simulasi ini." else "Jangan menyerah, ayo belajar lagi!"
        
        if (isPassed) {
            val sharedPref = getSharedPreferences("DokugakuPrefs", android.content.Context.MODE_PRIVATE)
            with(sharedPref.edit()) {
                putBoolean("passed_$quizCategory", true)
                apply()
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Hasil Ujian")
            .setMessage("Skor Kamu: $score / $totalQuestions (${percentage.toInt()}%)\n$message")
            .setPositiveButton("Selesai") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
}
