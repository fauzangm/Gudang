package id.nocturne.offlinefirst.core.data.repository

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
}

/** Bungkus pemanggilan repository menjadi [Resource] (dipakai di use case). */
suspend fun <T> resourceOf(block: suspend () -> T): Resource<T> =
    try {
        Resource.Success(block())
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan")
    }
