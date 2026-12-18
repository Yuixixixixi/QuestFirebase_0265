package com.example.myfirebase.repositori

import com.google.firebase.firestore.FirebaseFirestore

interface ContainerApp {
    val repositorySiswa: RepositorySiswa
}

class ContainerDataApp : ContainerApp {
    override val repositorySiswa: RepositorySiswa by lazy {
        FirebaseRepositorySiswa(FirebaseFirestore.getInstance())
    }
}
