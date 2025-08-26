package com.example.rtspvhal
import com.example.camera_android_app.R
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {
    private lateinit var playerView: PlayerView
    private lateinit var statusText: TextView
    private lateinit var player: RtspPlayer
    private lateinit var vhal: VhalController


    // Replace this with your actual RTSP stream URL
    private val rtspUrl = "rtsp://192.168.0.10:8554/cam"


    private var vhalJob: Job? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


// Find views directly (no binding)
        playerView = findViewById(R.id.player_view)
        statusText = findViewById(R.id.status_text)


// Initialize RTSP player and attach to PlayerView
        player = RtspPlayer(this)
        player.attach(playerView)


// Initialize and connect to VHAL
        vhal = VhalController(this)
        vhal.connect()


// Listen for VHAL property updates
        vhalJob = lifecycleScope.launch {
            vhal.events.collectLatest { value ->
                onVhalPropertyChanged(value.propertyId, value.value)
            }
        }


        setStatus("Waiting for VHAL...")
    }


    override fun onDestroy() {
        super.onDestroy()
        vhalJob?.cancel()
        vhal.disconnect()
        player.release()
    }


    /**
     * Handles property updates from VHAL.
     * Example: property value = 1 → start camera, else → stop.
     */
    private fun onVhalPropertyChanged(propId: Int, raw: Any?) {
        if (propId != VhalController.PROPERTY_ID) return


        val shouldShow = when (raw) {
            is Int -> raw == 1
            is Boolean -> raw
            is Float -> raw > 0.5f
            else -> false
        }


        if (shouldShow) {
            player.play(rtspUrl)
            setStatus("VHAL[$propId]=${'$'}raw → PLAYING")
        } else {
            player.stop()
            setStatus("VHAL[$propId]=${'$'}raw → STOPPED")
        }
    }


    private fun setStatus(text: String) {
        statusText.text = text
    }
}