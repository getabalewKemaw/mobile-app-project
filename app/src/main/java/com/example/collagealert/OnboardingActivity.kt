package com.example.collagealert

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.collagealert.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private var currentStep = 0

    private val steps = listOf(
        OnboardingStep(
            emoji = "📢",
            title = "Real-Time Campus Alerts",
            description = "Never miss an important university update. Receive urgent notices, exam timetables, and holiday announcements instantly."
        ),
        OnboardingStep(
            emoji = "🎓",
            title = "Department Targeted Feed",
            description = "Receive announcements specifically tailored to your department—Software Engineering, CS, IT, and more."
        ),
        OnboardingStep(
            emoji = "⚡",
            title = "Offline Mode & Direct Push",
            description = "Access your cached notices offline anytime and open urgent updates directly from push notifications."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If onboarding completed, skip directly to LoginActivity
        val prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        if (prefs.getBoolean("onboarding_completed", false)) {
            navigateToLogin()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateStepUI()

        binding.nextButton.setOnClickListener {
            if (currentStep < steps.size - 1) {
                currentStep++
                updateStepUI()
            } else {
                finishOnboarding()
            }
        }

        binding.skipButton.setOnClickListener {
            finishOnboarding()
        }
    }

    private fun updateStepUI() {
        val step = steps[currentStep]
        binding.emojiTextView.text = step.emoji
        binding.onboardingTitle.text = step.title
        binding.onboardingDescription.text = step.description

        if (currentStep == steps.size - 1) {
            binding.nextButton.text = "Get Started"
            binding.skipButton.visibility = View.GONE
        } else {
            binding.nextButton.text = "Next"
            binding.skipButton.visibility = View.VISIBLE
        }

        // Update Dots Indicators
        setDotActive(binding.dot1, currentStep == 0)
        setDotActive(binding.dot2, currentStep == 1)
        setDotActive(binding.dot3, currentStep == 2)
    }

    private fun setDotActive(dot: View, isActive: Boolean) {
        val params = dot.layoutParams
        if (isActive) {
            params.width = (24 * resources.displayMetrics.density).toInt()
            dot.setBackgroundResource(R.drawable.status_badge_new)
        } else {
            params.width = (8 * resources.displayMetrics.density).toInt()
            dot.setBackgroundResource(R.drawable.status_badge_read)
        }
        dot.layoutParams = params
    }

    private fun finishOnboarding() {
        val prefs = getSharedPreferences("Settings", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("onboarding_completed", true).apply()
        navigateToLogin()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private data class OnboardingStep(
        val emoji: String,
        val title: String,
        val description: String
    )
}
