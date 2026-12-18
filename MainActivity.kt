package com.masterjob.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.*
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private external fun nativeLoadModel(path: String, contextSize: Int): String
    private external fun nativeGenerate(prompt: String, maxTokens: Int): String
    private external fun nativeRelease()
    companion object { init { System.loadLibrary("masterjob") } }
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var status: TextView
    private lateinit var output: TextView
    private lateinit var input: EditText
    private lateinit var tts: TextToSpeech
    private var modelReady = false
    private var selectedVoice: String = "default"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(22, 28, 22, 20)
            setBackgroundColor(0xFFF7F8FC.toInt())
        }
        val title = TextView(this).apply { text = "Master job"; textSize = 27f; setTextColor(0xFF18243A.toInt()) }
        status = TextView(this).apply { text = "Offline AI အသုံးပြုရန် GGUF Model ရွေးပါ"; textSize = 14f; setPadding(0,12,0,12) }
        val pick = Button(this).apply { text = "GGUF Model ရွေးရန်"; setOnClickListener { chooseModel() } }
        input = EditText(this).apply { hint = "မေးခွန်းရေးပါ…"; minLines = 2; gravity = Gravity.TOP }
        val send = Button(this).apply { text = "AI ကိုမေးရန်"; setOnClickListener { askAI() } }
        output = TextView(this).apply { text = "အဖြေများ ဒီနေရာမှာ ပေါ်ပါမယ်။"; textSize = 16f; setTextIsSelectable(true); setPadding(0,16,0,16) }
        val speak = Button(this).apply { text = "အဖြေဖတ်ပြရန်"; setOnClickListener { if (output.text.isNotBlank()) tts.speak(output.text, TextToSpeech.QUEUE_FLUSH, null, "masterjob") } }
        val voice = Button(this).apply { text = "မြန်မာအသံ ရွေးချယ်ရန်"; setOnClickListener { showVoices() } }
        root.addView(title); root.addView(status); root.addView(pick)
        root.addView(input, LinearLayout.LayoutParams(-1, -2))
        root.addView(send); root.addView(output, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(speak); root.addView(voice)
        setContentView(root)
    }

    private fun chooseModel() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) }
        startActivityForResult(i, 20)
    }
    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 20 && resultCode == Activity.RESULT_OK) {
            val uri = data?.data ?: return
            status.text = "Model ကို App ထဲသို့ ကူးယူနေသည်…"
            worker.execute {
                try {
                    val target = File(filesDir, "model.gguf")
                    contentResolver.openInputStream(uri)!!.use { src -> target.outputStream().use { dst -> src.copyTo(dst) } }
                    val result = nativeLoadModel(target.absolutePath, 2048)
                    runOnUiThread { modelReady = result == "OK"; status.text = if (modelReady) "Model အသင့်ဖြစ်ပါပြီ — Offline AI" else "Model Load မအောင်မြင်: $result" }
                } catch (e: Exception) { runOnUiThread { status.text = "ဖိုင်ဖတ်မရပါ: ${e.message}" } }
            }
        }
    }
    private fun askAI() {
        val prompt = input.text.toString().trim()
        if (prompt.isEmpty()) return
        if (!modelReady) { status.text = "အရင် GGUF Model ရွေးပါ"; return }
        status.text = "AI စဉ်းစားနေသည်…"
        worker.execute {
            try {
                val answer = nativeGenerate(prompt, 384)
                runOnUiThread { output.text = answer; status.text = "ပြီးပါပြီ — Offline" }
            } catch (e: Exception) { runOnUiThread { status.text = "AI အမှား: ${e.message}" } }
        }
    }
    private fun showVoices() {
        val voices = tts.voices?.toList()?.sortedBy { it.name } ?: emptyList()
        if (voices.isEmpty()) { status.text = "ဖုန်းတွင် TTS Voice မတွေ့ပါ"; return }
        val labels = voices.map { "${it.name} (${it.locale})" }.toTypedArray()
        AlertDialog.Builder(this).setTitle("ဖုန်းတွင် ရရှိနိုင်သော TTS အသံများ")
            .setItems(labels) { _, which ->
                tts.voice = voices[which]
                selectedVoice = voices[which].name
                status.text = "ရွေးထားသောအသံ: $selectedVoice"
            }.setNegativeButton("ပိတ်", null).show()
    }
    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.forLanguageTag("my-MM"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED)
                statusOrLater("မြန်မာ TTS မရှိပါ။ Android Settings မှ Burmese voice pack ထည့်ကြည့်ပါ။")
        }
    }
    private fun statusOrLater(s: String) { if (::status.isInitialized) status.text = s }
    override fun onDestroy() { if (::tts.isInitialized) tts.shutdown(); if (modelReady) nativeRelease(); worker.shutdown(); super.onDestroy() }
}
