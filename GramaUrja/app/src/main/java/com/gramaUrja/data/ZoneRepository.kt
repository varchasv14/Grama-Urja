package com.gramaUrja.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ZoneRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private val zonesCollection = firestore.collection("zones")

    /** Real-time stream of all zones, ordered by name */
    fun zonesFlow(): Flow<List<Zone>> = callbackFlow {
        val query = zonesCollection.orderBy("name", Query.Direction.ASCENDING)
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val zones = snapshot.documents.map { doc ->
                    Zone.fromMap(doc.id, doc.data ?: emptyMap())
                }
                trySend(zones)
            }
        }
        awaitClose { listener.remove() }
    }

    /** Seed initial zones if Firestore is empty */
    suspend fun seedZonesIfEmpty() {
        val snapshot = zonesCollection.get().await()
        if (snapshot.isEmpty) {
            val batch = firestore.batch()
            VILLAGES.forEach { village ->
                val ref = zonesCollection.document()
                batch.set(ref, mapOf(
                    "name"           to village,
                    "status"         to "OFF",
                    "updatedAt"      to Timestamp.now(),
                    "updatedBy"      to (auth.currentUser?.uid ?: "system"),
                    "updatedByEmail" to (auth.currentUser?.email ?: "system"),
                    "village"        to village
                ))
            }
            batch.commit().await()
        }
    }

    /** Toggle power status for a zone */
    suspend fun updateZoneStatus(zoneId: String, newStatus: PowerStatus) {
        val user = auth.currentUser ?: return
        zonesCollection.document(zoneId).update(
            mapOf(
                "status"         to newStatus.name,
                "updatedAt"      to Timestamp.now(),
                "updatedBy"      to user.uid,
                "updatedByEmail" to (user.email ?: "")
            )
        ).await()
    }
}
