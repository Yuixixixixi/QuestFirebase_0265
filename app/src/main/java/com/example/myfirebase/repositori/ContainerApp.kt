package com.example.myfirebase.repositori

interface ContainerApp {
    val repositorySiswa: RepositorySiswa
}

class ContainerDataApp : ContainerApp {
    override val repositorySiswa: RepositorySiswa by lazy {
        FirebaseRepositorySiswa()
    }
}
