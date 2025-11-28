package com.example.labexam03

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat


class MainActivity : AppCompatActivity() {

    private var navigated = false
    private lateinit var entranceSet: AnimatorSet
    private var logoFloatAnim: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val root: View = findViewById(R.id.main)
        val logo: ImageView = findViewById(R.id.imageView)
        val title: TextView = findViewById(R.id.tvTitle)
        val tagline: TextView = findViewById(R.id.tvTagline)

        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        startEntranceAnimations(logo, title, tagline)

        root.setOnClickListener {
            if (navigated) return@setOnClickListener
            navigated = true

            // Stop any running anims so exit is clean
            if (this::entranceSet.isInitialized) entranceSet.cancel()
            logoFloatAnim?.cancel()

            startExitAnimations(logo, title, tagline) {
                startActivity(Intent(this, LoginActivity::class.java))

            }
        }
    }

    private fun startEntranceAnimations(logo: ImageView, title: TextView, tagline: TextView) {
        // Initial states
        logo.apply {
            alpha = 0f
            scaleX = 0.3f
            scaleY = 0.3f
            translationY = -100f
        }
        title.apply {
            alpha = 0f
            translationY = 40f // "from below"
        }
        tagline.apply {
            alpha = 0f
            translationY = 40f // "from below"
        }

        // 1) Logo in
        val logoIn = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.3f, 1.1f, 1f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.3f, 1.1f, 1f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, -100f, 0f)
            )
            duration = 1000
            interpolator = OvershootInterpolator(1.2f)
        }

        // 2) Title up from below
        val titleIn = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(title, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(title, View.TRANSLATION_Y, 40f, 0f)
            )
            duration = 700
            interpolator = AccelerateDecelerateInterpolator()
        }

        // 3) Tagline up from below
        val taglineIn = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(tagline, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(tagline, View.TRANSLATION_Y, 40f, 0f)
            )
            duration = 600
            interpolator = AccelerateDecelerateInterpolator()
        }

        // 4) Logo move (a quick friendly nudge after tagline)
        val logoKick = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 0f, -14f, 0f)
            )
            duration = 450
            interpolator = AccelerateDecelerateInterpolator()
        }

        // Sequence: logo -> title -> tagline -> logo move
        entranceSet = AnimatorSet().apply {
            playSequentially(logoIn, titleIn, taglineIn, logoKick)
            start()
        }

        // After entrance finishes, start a subtle infinite float on the logo
        entranceSet.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) {
                logoFloatAnim = ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 0f, -10f, 0f).apply {
                    duration = 2200
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                logoFloatAnim?.start()
            }
            override fun onAnimationCancel(animation: Animator) {}
            override fun onAnimationRepeat(animation: Animator) {}
        })
    }

    private fun startExitAnimations(
        logo: ImageView,
        title: TextView,
        tagline: TextView,
        onComplete: () -> Unit
    ) {
        val exitSet = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 1f, 0.85f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1f, 0.85f),
                ObjectAnimator.ofFloat(logo, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(title, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(title, View.TRANSLATION_Y, 0f, -30f),
                ObjectAnimator.ofFloat(tagline, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(tagline, View.TRANSLATION_Y, 0f, -30f)
            )
            duration = 450
            interpolator = AccelerateDecelerateInterpolator()
        }
        exitSet.addListener(object : Animator.AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) { onComplete() }
            override fun onAnimationCancel(animation: Animator) { onComplete() }
            override fun onAnimationRepeat(animation: Animator) {}
        })
        exitSet.start()
    }
}
