package com.example.myapp012arandomapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp012arandomapp.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var secretNumber = 0
    private var attempts = 0
    private var maxNumber = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        maxNumber = savedInstanceState?.getInt("maxNumber", 10) ?: 10
        binding.difficulty.check(
            when (maxNumber) {
                50 -> R.id.difficulty50
                100 -> R.id.difficulty100
                else -> R.id.difficulty10
            }
        )
        if (savedInstanceState == null) {
            startRound()
        } else {
            secretNumber = savedInstanceState.getInt("secretNumber")
            attempts = savedInstanceState.getInt("attempts")
            updateRoundDisplay()
        }
        binding.btnCheck.setOnClickListener { checkGuess() }
        binding.btnNewGame.setOnClickListener { startRound() }
        binding.difficulty.setOnCheckedChangeListener { _, checkedId ->
            val selectedMax = when (checkedId) {
                R.id.difficulty50 -> 50
                R.id.difficulty100 -> 100
                else -> 10
            }
            if (selectedMax != maxNumber) {
                maxNumber = selectedMax
                startRound()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("secretNumber", secretNumber)
        outState.putInt("attempts", attempts)
        outState.putInt("maxNumber", maxNumber)
    }

    private fun checkGuess() {
        val guess = binding.etGuess.text.toString().trim().toIntOrNull()
        if (guess == null || guess !in 1..maxNumber) {
            Toast.makeText(this, getString(R.string.invalid_guess, maxNumber), Toast.LENGTH_SHORT).show()
            return
        }

        attempts++
        val message = when {
            guess == secretNumber -> getString(R.string.correct_guess, attempts)
            guess < secretNumber -> getString(R.string.guess_higher)
            else -> getString(R.string.guess_lower)
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        if (guess == secretNumber) {
            startRound()
        } else {
            binding.etGuess.text.clear()
            updateRoundDisplay()
        }
    }

    private fun startRound() {
        secretNumber = Random.nextInt(1, maxNumber + 1)
        attempts = 0
        binding.etGuess.text.clear()
        updateRoundDisplay()
    }

    private fun updateRoundDisplay() {
        binding.gamePrompt.text = getString(R.string.game_prompt, maxNumber)
        binding.attemptCount.text = getString(R.string.attempt_count, attempts)
    }
}
