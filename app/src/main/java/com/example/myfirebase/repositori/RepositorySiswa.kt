package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    fun getDataSiswa(): Flow<List<Siswa>>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun deleteSiswa(id: Long)
}

class FirebaseRepositorySiswa(
    private val firestore: FirebaseFirestore
) : RepositorySiswa {

    override fun getDataSiswa(): Flow<List<Siswa>> = callbackFlow {
        val subscription = firestore.collection("Siswa")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val listSiswa = snapshot.documents.mapNotNull { doc ->
                        val id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L
                        val nama = doc.getString("nama") ?: ""
                        val alamat = doc.getString("alamat") ?: ""
                        val telpon = doc.getString("telpon") ?: ""
                        Siswa(id = id, nama = nama, alamat = alamat, telpon = telpon)
                    }
                    trySend(listSiswa)
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val documentId = siswa.id.toString()
        val data = mapOf(
            "id" to siswa.id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        firestore.collection("Siswa").document(documentId).set(data).await()
    }

    override suspend fun deleteSiswa(id: Long) {
        firestore.collection("Siswa").document(id.toString()).delete().await()
    }
}
