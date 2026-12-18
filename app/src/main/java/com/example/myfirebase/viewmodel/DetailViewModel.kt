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
import kotlinx.coroutines.flow.first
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

    private val idSiswa: Long = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusDetail by mutableStateOf<StatusDetailSiswa>(StatusDetailSiswa.Loading)
        private set

    init {
        getDetailSiswa()
    }

    fun getDetailSiswa() {
        viewModelScope.launch {
            statusDetail = StatusDetailSiswa.Loading
            statusDetail = try {
                val data = repositorySiswa.getDataSiswa().first().firstOrNull { it.id == idSiswa }
                if (data != null) StatusDetailSiswa.Success(data) else StatusDetailSiswa.Error
            } catch (e: Exception) {
                StatusDetailSiswa.Error
            }
        }
    }

    suspend fun deleteSiswa() {
        repositorySiswa.deleteSiswa(idSiswa)
    }
}
