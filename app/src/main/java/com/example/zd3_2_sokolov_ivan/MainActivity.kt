package com.example.zd3_2_sokolov_ivan

import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.os.Bundle
import android.os.CountDownTimer
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rootLayout = findViewById<android.view.View>(R.id.main_root)
        val matrix = ColorMatrix().apply { setSaturation(0f) }
        rootLayout.background?.colorFilter = ColorMatrixColorFilter(matrix)

        val timer = object : CountDownTimer(3000, 1000) {
            override fun onTick(millisUntilFinished: Long) {}
            override fun onFinish() {
                startActivity(Intent(this@MainActivity, SignInActivity::class.java))
                finish()
            }
        }
        timer.start()
    }
}
