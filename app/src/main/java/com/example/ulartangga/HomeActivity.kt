package com.example.ulartangga

import android.animation.ObjectAnimator
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : ComponentActivity() {

    private var emojiAnimator: ObjectAnimator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        // Beri jarak agar konten tidak tertutup status bar / navigation bar
        val root = findViewById<View>(R.id.root_home)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<Button>(R.id.btn_start).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        findViewById<Button>(R.id.btn_rules).setOnClickListener { showRules() }
        findViewById<Button>(R.id.btn_exit).setOnClickListener { finishAffinity() }
    }

    override fun onStart() {
        super.onStart()
        // Ikon bergoyang pelan
        val emoji = findViewById<TextView>(R.id.tv_emoji)
        emojiAnimator = ObjectAnimator.ofFloat(emoji, View.ROTATION, -6f, 6f).apply {
            duration = 900
            repeatMode = ObjectAnimator.REVERSE
            repeatCount = ObjectAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            start()
        }
    }

    override fun onStop() {
        emojiAnimator?.cancel()
        super.onStop()
    }

    private fun showRules() {
        val view = layoutInflater.inflate(R.layout.dialog_cara_bermain, null)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        view.findViewById<Button>(R.id.btn_close_rules).setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}