package com.shaalevikas.repositories

import android.net.Uri
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.shaalevikas.firebase.FirebaseProvider
import com.shaalevikas.models.GalleryItem
import com.shaalevikas.models.Need
import com.shaalevikas.models.NotificationItem
import com.shaalevikas.models.Pledge
import com.shaalevikas.models.Supporter
import com.shaalevikas.utils.Constants
import com.shaalevikas.utils.DummyData
import kotlinx.coroutines.tasks.await
import java.util.UUID

class NeedsRepository {
    private val db = FirebaseProvider.firestore
    private val storage = FirebaseProvider.storage
    private val auth = FirebaseProvider.auth

    fun listenNeeds(onResult: (List<Need>) -> Unit, onError: (String) -> Unit): ListenerRegistration {
        return db.collection(Constants.NEEDS)
            .orderBy("deadline", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.localizedMessage ?: "Unable to load needs.")
                    onResult(DummyData.needs)
                    return@addSnapshotListener
                }
                val needs = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Need::class.java)?.copy(id = doc.id)
                }.orEmpty()
                onResult(needs.ifEmpty { DummyData.needs })
            }
    }

    suspend fun fetchNeed(id: String): Need {
        val dummy = DummyData.needs.firstOrNull { it.id == id }
        return runCatching {
            db.collection(Constants.NEEDS).document(id).get().await().toObject(Need::class.java)?.copy(id = id)
        }.getOrNull() ?: dummy ?: DummyData.needs.first()
    }

    suspend fun addNeed(need: Need): String {
        val ref = db.collection(Constants.NEEDS).document()
        ref.set(need.copy(id = ref.id)).await()
        addNotification("New Need", "A new need for ${need.title} has been posted.", "New")
        return ref.id
    }

    suspend fun updateNeed(need: Need) {
        require(need.id.isNotBlank()) { "Need id is missing." }
        val oldNeed = fetchNeed(need.id)
        db.collection(Constants.NEEDS).document(need.id).set(need).await()
        
        if (oldNeed.status != Need.STATUS_COMPLETED && need.status == Need.STATUS_COMPLETED) {
            addNotification("Project Completed", "Infrastructure work for ${need.title} is now complete!", "Completed")
            addToGallery(GalleryItem(
                beforeImage = need.beforeImageUrl,
                afterImage = need.afterImageUrl,
                description = "Completed project: ${need.title}"
            ))
        }
    }

    suspend fun deleteNeed(id: String) {
        db.collection(Constants.NEEDS).document(id).delete().await()
    }

    suspend fun markCompleted(need: Need) {
        updateNeed(need.copy(status = Need.STATUS_COMPLETED, progress = 100))
    }

    private suspend fun addToGallery(item: GalleryItem) {
        val ref = db.collection(Constants.GALLERY).document()
        db.collection(Constants.GALLERY).document(ref.id).set(item.copy(id = ref.id)).await()
    }

    private suspend fun addNotification(title: String, message: String, type: String) {
        val ref = db.collection(Constants.NOTIFICATIONS).document()
        val notification = NotificationItem(id = ref.id, title = title, message = message, type = type)
        db.collection(Constants.NOTIFICATIONS).document(ref.id).set(notification).await()
    }

    suspend fun uploadNeedImage(uri: Uri, folder: String = "needs"): String {
        val ref = storage.reference.child("$folder/${UUID.randomUUID()}.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun pledge(needId: String, name: String, supportType: String, amount: Double, quantity: Int): Pledge {
        val pledge = Pledge(
            id = db.collection(Constants.PLEDGES).document().id,
            userId = auth.currentUser?.uid.orEmpty(),
            needId = needId,
            name = name,
            supportType = supportType,
            amount = amount,
            quantity = quantity
        )
        db.collection(Constants.PLEDGES).document(pledge.id).set(pledge).await()
        db.collection(Constants.NEEDS).document(needId).update(
            mapOf(
                "currentPledged" to FieldValue.increment(amount),
                "pledgeCount" to FieldValue.increment(1)
            )
        ).await()
        addNotification("New Pledge", "$name pledged support for a school need.", "Update")
        return pledge
    }

    suspend fun fetchPledges(needId: String? = null): List<Pledge> {
        return runCatching {
            val query = if (needId.isNullOrBlank()) {
                db.collection(Constants.PLEDGES)
            } else {
                db.collection(Constants.PLEDGES).whereEqualTo("needId", needId)
            }
            query.get().await().documents.mapNotNull { it.toObject(Pledge::class.java)?.copy(id = it.id) }
        }.getOrDefault(DummyData.pledges)
    }

    suspend fun fetchGallery(): List<GalleryItem> {
        return runCatching {
            db.collection(Constants.GALLERY)
                .orderBy("completedAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull {
                    it.toObject(GalleryItem::class.java)?.copy(id = it.id)
                }
        }.getOrDefault(DummyData.gallery).ifEmpty { DummyData.gallery }
    }

    suspend fun fetchNotifications(): List<NotificationItem> {
        return runCatching {
            db.collection(Constants.NOTIFICATIONS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull { it.toObject(NotificationItem::class.java)?.copy(id = it.id) }
        }.getOrDefault(DummyData.notifications).ifEmpty { DummyData.notifications }
    }

    suspend fun fetchSupporters(): List<Supporter> {
        val pledges = fetchPledges()
        val grouped = pledges.filter { it.name.isNotBlank() }.groupBy { it.name }
        return if (grouped.isEmpty()) {
            DummyData.supporters
        } else {
            grouped.map { (name, userPledges) ->
                Supporter(
                    id = name,
                    name = name,
                    contributionDetails = userPledges.joinToString { it.supportType },
                    totalContribution = userPledges.sumOf { it.amount },
                    badge = when {
                        userPledges.sumOf { it.amount } >= 25000 -> "Gold Alumni"
                        userPledges.size >= 3 -> "Community Champion"
                        else -> "Supporter"
                    }
                )
            }.sortedByDescending { it.totalContribution }
        }
    }
}
