package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.launch

sealed interface StatusHomeSiswa {
    data class Success(val siswa: List<Siswa>) : StatusHomeSiswa
    object Error : StatusHomeSiswa
    object Loading : StatusHomeSiswa
}

class HomeViewModel(private val repositorySiswa: RepositorySiswa) : ViewModel() {

    var statusHome: StatusHomeSiswa by mutableStateOf(StatusHomeSiswa.Loading)
        private set

    init {
        getSiswa()
    }

    fun getSiswa() {
        viewModelScope.launch {
            statusHome = StatusHomeSiswa.Loading
            statusHome = try {
                StatusHomeSiswa.Success(repositorySiswa.getDataSiswa())
            } catch (_: Exception) {
                StatusHomeSiswa.Error
            }
        }
    }
}
