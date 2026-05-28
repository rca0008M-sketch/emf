package com.example.data

import kotlinx.coroutines.flow.Flow

class SourceRepository(private val sourceDao: SourceDao) {
    val allSources: Flow<List<EmfSource>> = sourceDao.getAllSources()

    suspend fun insert(source: EmfSource) {
        sourceDao.insertSource(source)
    }

    suspend fun deleteById(id: String) {
        sourceDao.deleteSourceById(id)
    }
}
