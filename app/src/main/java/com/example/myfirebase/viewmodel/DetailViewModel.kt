package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import com.example.myfirebase.view.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface StatusDetailSiswa {
    data class Success(val siswa: Siswa) : StatusDetailSiswa
    object Error : StatusDetailSiswa
    object Loading : StatusDetailSiswa
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Long =
        savedStateHandle.get<Long>(DestinasiDetail.itemIdArg)
            ?: savedStateHandle.get<String>(DestinasiDetail.itemIdArg)?.toLongOrNull()
            ?: 0L

    var statusDetail: StatusDetailSiswa by mutableStateOf(StatusDetailSiswa.Loading)
        private set

    init {
        getDetailSiswa()
    }

    fun getDetailSiswa() {
        viewModelScope.launch {
            statusDetail = StatusDetailSiswa.Loading
            statusDetail = try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa != null) {
                    StatusDetailSiswa.Success(siswa)
                } else {
                    StatusDetailSiswa.Error
                }
            } catch (_: Exception) {
                StatusDetailSiswa.Error
            }
        }
    }

    suspend fun deleteSiswa() {
        try {
            repositorySiswa.hapusSatuSiswa(idSiswa)
        } catch (_: Exception) {
            // handle error
        }
    }
}
