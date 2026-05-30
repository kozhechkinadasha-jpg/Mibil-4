package com.example.kozhechkinadariaandreevna

import android.content.Context
import androidx.work.Data
import androidx.work.Worker
import androidx.work.WorkerParameters

class LabWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        return when (inputData.getString(KEY_MODE)) {
            MODE_SEQ -> {
                val n = inputData.getInt(KEY_N, 0)
                try {
                    Thread.sleep(400)
                } catch (_: InterruptedException) {
                    return Result.failure()
                }
                val line = applicationContext.getString(R.string.task_done_line, n)
                // В цепочке WorkManager мержит output в input следующего воркера — KEY_N в output затирал бы номер задачи.
                Result.success(Data.Builder().putString(KEY_LINE, line).build())
            }
            MODE_PAR -> {
                val name = inputData.getString(KEY_NAME) ?: return Result.failure()
                try {
                    Thread.sleep(if (name == "A") 500 else 300)
                } catch (_: InterruptedException) {
                    return Result.failure()
                }
                val line = applicationContext.getString(R.string.parallel_line, name)
                Result.success(
                    Data.Builder()
                        .putString(KEY_LINE, line)
                        .putString(KEY_NAME, name)
                        .build()
                )
            }
            else -> Result.failure()
        }
    }

    companion object {
        const val KEY_MODE = "mode"
        const val MODE_SEQ = "seq"
        const val MODE_PAR = "par"
        const val KEY_N = "n"
        const val KEY_NAME = "name"
        const val KEY_LINE = "line"
    }
}
