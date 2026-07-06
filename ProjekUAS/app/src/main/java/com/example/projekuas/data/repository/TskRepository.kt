package com.example.projekuas.data.repository

import android.content.Context
import com.example.projekuas.data.model.TskDataResponse
import com.google.gson.Gson
import java.io.InputStreamReader

class TskRepository(private val context: Context) {
    fun getTskData(): TskDataResponse? {
        return try {
            val inputStream = context.assets.open("tsk_data.json")
            val reader = InputStreamReader(inputStream)
            val data = Gson().fromJson(reader, TskDataResponse::class.java)
            reader.close()
            data
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
