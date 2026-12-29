package com.badboy.fightedition

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.AudioRecord
import android.media.AudioFormat
import android.media.MediaRecorder
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.os.Bundle
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlin.concurrent.thread
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {
    private var recorder: AudioRecord? = null
    private var running = AtomicBoolean(false)
    private var bass: BassBoost? = null
    private var eq: Equalizer? = null
    private var loud: LoudnessEnhancer? = null
    private lateinit var status: TextView
    private val sampleRate = 44100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12,12,12)
        window.navigationBarColor = Color.BLACK
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 20)
            setBackgroundColor(Color.rgb(13,13,15))
        }
        fun label(s: String, size: Float, color: Int = Color.WHITE) =
            TextView(this).apply { text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER }
        root.addView(label("BADBOY", 30f, Color.rgb(255,130,30)))
        root.addView(label("FIGHT EDITION  •  AUDIO LAB", 13f, Color.LTGRAY))
        status = label("READY • 3.5mm headphone supported for monitoring", 12f, Color.GREEN)
        root.addView(status)
        val scroll = ScrollView(this)
        val panel = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(0,18,0,0) }
        fun slider(title: String, max: Int, initial: Int, onChange: (Int)->Unit) {
            panel.addView(label(title, 15f, Color.rgb(255,150,55)))
            val seek = SeekBar(this).apply { this.max=max; progress=initial }
            seek.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, user: Boolean) { if(user) onChange(p) }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
            panel.addView(seek)
        }
        slider("BASS BOOST", 1000, 250) { p -> bass?.setStrength(p.toShort()) }
        slider("LOUDNESS", 1000, 150) { p -> loud?.setTargetGain(p * 10) }
        slider("EQUALIZER PRESET", 10, 5) { p ->
            eq?.let { e -> if(e.numberOfPresets > 0) e.usePreset((p.coerceAtMost(e.numberOfPresets-1)).toShort()) }
        }
        val buttons = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER }
        val start = Button(this).apply { text="START MIC" }
        val stop = Button(this).apply { text="STOP" }
        buttons.addView(start, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        buttons.addView(stop, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,1f))
        panel.addView(buttons)
        panel.addView(label("REC / ECHO: planned for next build. This starter tests mic capture and local audio effects.", 12f, Color.LTGRAY))
        panel.addView(label("IMPORTANT: Android does not let a normal app inject processed mic audio into Likee Live. This app cannot promise Likee voice effects.", 12f, Color.YELLOW))
        scroll.addView(panel); root.addView(scroll); setContentView(root)
        start.setOnClickListener { requestAndStart() }
        stop.setOnClickListener { stopAudio() }
    }

    private fun requestAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 7); return
        }
        startAudio()
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if(requestCode==7 && results.isNotEmpty() && results[0]==PackageManager.PERMISSION_GRANTED) startAudio()
    }
    private fun startAudio() {
        if(running.get()) return
        val min = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if(min <= 0) { status.text="Microphone unavailable"; return }
        val r = AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, min*2)
        if(r.state != AudioRecord.STATE_INITIALIZED) { status.text="Could not start microphone"; r.release(); return }
        recorder = r
        try {
            bass = BassBoost(0, r.audioSessionId).apply { enabled=true }
            eq = Equalizer(0, r.audioSessionId).apply { enabled=true }
            loud = LoudnessEnhancer(r.audioSessionId).apply { enabled=true }
        } catch (_: Exception) {}
        running.set(true); r.startRecording()
        status.text="MIC ACTIVE • Capturing audio (not sent to Likee)"
        thread {
            val buffer = ShortArray(min)
            while(running.get()) { if(r.read(buffer,0,buffer.size) < 0) break }
        }
    }
    private fun stopAudio() {
        running.set(false)
        try { recorder?.stop() } catch (_: Exception) {}
        recorder?.release(); recorder=null
        bass?.release(); bass=null
        eq?.release(); eq=null
        loud?.release(); loud=null
        status.text="STOPPED"
    }
    override fun onDestroy() { stopAudio(); super.onDestroy() }
}
