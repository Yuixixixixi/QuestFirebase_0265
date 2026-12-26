package com.example.myfirebase.repositori

import com.example.myfirebase.modeldata.Siswa
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun hapusSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("siswa")

    override suspend fun getDataSiswa(): List<Siswa> {
        return try {
            collection.get().await().documents.mapNotNull { doc ->
                val rawId = doc.get("id")
                val idLong = when (rawId) {
                    is Long -> rawId
                    is Number -> rawId.toLong()
                    is String -> rawId.toLongOrNull() ?: 0L
                    else -> 0L
                }
                Siswa(
                    id = idLong,
                    nama = doc.getString("nama") ?: "",
                    alamat = doc.getString("alamat") ?: "",
                    telpon = doc.getString("telpon") ?: ""
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val docId = if (siswa.id != 0L) siswa.id else System.currentTimeMillis()
        val data = hashMapOf(
            "id" to docId,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        collection.document(docId.toString()).set(data).await()
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? {
        return try {
            val snap = collection.whereEqualTo("id", id).get().await()
            val doc = snap.documents.firstOrNull() ?: collection.document(id.toString()).get().await()
            if (!doc.exists()) return null
            Siswa(
                id = (doc.get("id") as? Number)?.toLong() ?: id,
                nama = doc.getString("nama") ?: "",
                alamat = doc.getString("alamat") ?: "",
                telpon = doc.getString("telpon") ?: ""
            )
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val data = hashMapOf(
            "id" to id,
            "nama" to siswa.nama,
            "alamat" to siswa.alamat,
            "telpon" to siswa.telpon
        )
        val query = collection.whereEqualTo("id", id).get().await()
        if (query.documents.isNotEmpty()) {
            query.documents.forEach { doc ->
                doc.reference.set(data, SetOptions.merge()).await()
            }
        } else {
            collection.document(id.toString()).set(data, SetOptions.merge()).await()
        }
    }

    override suspend fun hapusSatuSiswa(id: Long) {
        val query = collection.whereEqualTo("id", id).get().await()
        if (query.documents.isNotEmpty()) {
            query.documents.forEach { doc ->
                doc.reference.delete().await()
            }
        } else {
            collection.document(id.toString()).delete().await()
        }
    }
}