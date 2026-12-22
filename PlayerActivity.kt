package com.example.veloplay // Apne package name ke hisaab se badal lein

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var speedBadge: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var isHolding2x = false

    private val holdRunnable = Runnable {
        isHolding2x = true
        player?.setPlaybackSpeed(2.0f)
        speedBadge.visibility = View.VISIBLE
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        speedBadge = findViewById(R.id.speedBadge)

        val videoUriString = intent.getStringExtra("VIDEO_URI") ?: return
        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            exo.setMediaItem(MediaItem.fromUri(Uri.parse(videoUriString)))
            exo.prepare()
            exo.play()
        }

        // Press & Hold par 2x speed logic
        playerView.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // 0.35 second tak hold karne par 2x chalu hoga
                    handler.postDelayed(holdRunnable, 350)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    handler.removeCallbacks(holdRunnable)
                    if (isHolding2x) {
                        isHolding2x = false
                        player?.setPlaybackSpeed(1.0f)
                        speedBadge.visibility = View.GONE
                    }
                }
            }
            false // Taaki normal tap controls bhi kaam karte rahein
        }
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(holdRunnable)
        player?.release()
        player = null
    }
}
