package com.example.gulmadetektor.data.repository

import android.content.Context
import com.example.gulmadetektor.data.local.AppDatabase
import com.example.gulmadetektor.data.local.DetectionHistory
import kotlinx.coroutines.flow.Flow

class HistoryRepository(context: Context) {
    private val historyDao = AppDatabase.getDatabase(context).historyDao()
    
    fun getAllHistory(): Flow<List<DetectionHistory>> {
        return historyDao.getAllHistory()
    }
    
    suspend fun getHistoryById(id: Int): DetectionHistory? {
        return historyDao.getHistoryById(id)
    }
    
    suspend fun insertHistory(history: DetectionHistory) {
        historyDao.insertHistory(history)
    }
    
    suspend fun deleteHistory(history: DetectionHistory) {
        historyDao.deleteHistory(history)
    }
    
    suspend fun deleteAllHistory() {
        historyDao.deleteAllHistory()
    }
    
    suspend fun getHistoryCount(): Int {
        return historyDao.getHistoryCount()
    }
}
