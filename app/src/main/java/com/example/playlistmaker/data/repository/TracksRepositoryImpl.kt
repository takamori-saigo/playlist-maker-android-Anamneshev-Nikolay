package com.example.playlistmaker.data.repository

import com.example.playlistmaker.data.db.DatabaseMock
import com.example.playlistmaker.data.network.ITunesApi
import com.example.playlistmaker.data.network.toDomain
import com.example.playlistmaker.domain.model.SearchResult
import com.example.playlistmaker.domain.model.Track
import com.example.playlistmaker.domain.repository.TracksRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

/**
 * dispatcher передаётся снаружи: по умолчанию IO, а в тестах можно подменить.
 */
class TracksRepositoryImpl(
    private val api: ITunesApi,
    private val database: DatabaseMock,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : TracksRepository {

    override suspend fun searchTracks(expression: String): SearchResult =
        withContext(dispatcher) {
            try {
                val response = api.search(expression)
                SearchResult.Success(response.results.orEmpty().mapNotNull { it.toDomain() })
            } catch (e: CancellationException) {
                // отмену корутины (например, новый ввод в поиске) не глотаем
                throw e
            } catch (e: Exception) {
                // HttpException (код ошибки сервера), IOException (нет сети), ошибки парсинга
                SearchResult.Error
            }
        }

    override fun getTrack(trackId: Long): Flow<Track?> = database.getTrack(trackId)

    override suspend fun saveTrack(track: Track) = withContext(dispatcher) {
        database.insertTrack(track)
    }

    override fun getFavoriteTracks(): Flow<List<Track>> = database.getFavoriteTracks()

    override suspend fun updateFavoriteStatus(trackId: Long, isFavorite: Boolean) =
        withContext(dispatcher) {
            database.updateFavoriteStatus(trackId, isFavorite)
        }

    override fun getHistory(): Flow<List<Track>> = database.getHistory()

    override suspend fun addToHistory(track: Track) = withContext(dispatcher) {
        database.addToHistory(track)
    }

    override suspend fun clearHistory() = withContext(dispatcher) {
        database.clearHistory()
    }
}
