package com.example.kozhechkinadariaandreevna

import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.kozhechkinadariaandreevna.databinding.ActivitySecondBinding
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class SecondActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySecondBinding
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val wm = WorkManager.getInstance(this)

        wm.getWorkInfosForUniqueWorkLiveData(UNIQUE_SEQ).observe(this) { infos: List<WorkInfo> ->
            val text = infos
                .filter { wi -> wi.state == WorkInfo.State.SUCCEEDED }
                .sortedBy { wi ->
                    wi.tags.firstOrNull { tag -> tag.startsWith(TAG_SEQ_ORDER) }
                        ?.removePrefix(TAG_SEQ_ORDER)?.toIntOrNull() ?: 0
                }
                .joinToString("\n") { wi -> wi.outputData.getString(LabWorker.KEY_LINE).orEmpty() }
            binding.textSequentialResult.text = text
        }

        wm.getWorkInfosForUniqueWorkLiveData(UNIQUE_PAR).observe(this) { infos: List<WorkInfo> ->
            val successful = infos.filter { wi -> wi.state == WorkInfo.State.SUCCEEDED }
            if (successful.size >= 2) {
                binding.textParallelResult.text = successful
                    .sortedBy { wi -> wi.outputData.getString(LabWorker.KEY_NAME).orEmpty() }
                    .joinToString("\n") { wi -> wi.outputData.getString(LabWorker.KEY_LINE).orEmpty() }
            }
        }

        binding.buttonSequential.setOnClickListener {
            val w1 = OneTimeWorkRequestBuilder<LabWorker>()
                .setInputData(seqInput(1))
                .addTag("$TAG_SEQ_ORDER$1")
                .build()
            val w2 = OneTimeWorkRequestBuilder<LabWorker>()
                .setInputData(seqInput(2))
                .addTag("$TAG_SEQ_ORDER$2")
                .build()
            val w3 = OneTimeWorkRequestBuilder<LabWorker>()
                .setInputData(seqInput(3))
                .addTag("$TAG_SEQ_ORDER$3")
                .build()
            wm.beginUniqueWork(UNIQUE_SEQ, ExistingWorkPolicy.REPLACE, w1)
                .then(w2)
                .then(w3)
                .enqueue()
        }

        binding.buttonParallel.setOnClickListener {
            val wa = OneTimeWorkRequestBuilder<LabWorker>()
                .setInputData(parInput("A"))
                .build()
            val wb = OneTimeWorkRequestBuilder<LabWorker>()
                .setInputData(parInput("B"))
                .build()
            wm.enqueueUniqueWork(UNIQUE_PAR, ExistingWorkPolicy.REPLACE, listOf(wa, wb))
        }

        binding.buttonLoadDog.setOnClickListener { loadRandomDogImage() }
    }

    private fun loadRandomDogImage() {
        binding.buttonLoadDog.isEnabled = false
        thread {
            try {
                val mediaUrl = fetchMediaUrl()
                val conn = (URL(mediaUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 15_000
                }
                try {
                    conn.connect()
                    conn.inputStream.use { stream ->
                        val bmp = BitmapFactory.decodeStream(stream)
                        mainHandler.post {
                            binding.buttonLoadDog.isEnabled = true
                            if (bmp != null) binding.imageDog.setImageBitmap(bmp)
                            else Toast.makeText(this, R.string.dog_decode_error, Toast.LENGTH_SHORT).show()
                        }
                    }
                } finally {
                    conn.disconnect()
                }
            } catch (_: Exception) {
                mainHandler.post {
                    binding.buttonLoadDog.isEnabled = true
                    Toast.makeText(this, R.string.dog_network_error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun seqInput(n: Int): Data =
        Data.Builder()
            .putString(LabWorker.KEY_MODE, LabWorker.MODE_SEQ)
            .putInt(LabWorker.KEY_N, n)
            .build()

    private fun parInput(name: String): Data =
        Data.Builder()
            .putString(LabWorker.KEY_MODE, LabWorker.MODE_PAR)
            .putString(LabWorker.KEY_NAME, name)
            .build()

    private fun fetchMediaUrl(): String {
        val conn = (URL(WOOF_JSON).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
        }
        return try {
            conn.connect()
            val json = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(json).getString("url")
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val WOOF_JSON = "https://random.dog/woof.json"
        private const val UNIQUE_SEQ = "lab_seq_three"
        private const val UNIQUE_PAR = "lab_par_two"
        private const val TAG_SEQ_ORDER = "seq_order:"
    }
}