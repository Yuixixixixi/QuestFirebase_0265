package com.example.myfirebase.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myfirebase.modeldata.Siswa
import com.example.myfirebase.repositori.RepositorySiswa
import kotlinx.coroutines.flow.catch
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
            repositorySiswa.getDataSiswa()
                .catch {
                    statusHome = StatusHomeSiswa.Error
                }
                .collect { listSiswa ->
                    statusHome = StatusHomeSiswa.Success(listSiswa)
                }
        }
    }
}
