package com.example.data

import android.content.Context
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        if (continuation.isActive) continuation.resume(result)
    }
    addOnFailureListener { exception ->
        if (continuation.isActive) continuation.resumeWithException(exception)
    }
    addOnCanceledListener {
        if (continuation.isActive) continuation.cancel()
    }
}

class NalamRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val dao = db.nalamDao()
    private val firebaseAuth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (_: Throwable) {
        null
    }
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (_: Throwable) {
        null
    }
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        // Seed initial data if DB is empty
        scope.launch {
            seedInitialDataIfNeeded()
        }
        listenToFirestoreRealtimeUpdates()
    }

    private fun listenToFirestoreRealtimeUpdates() {
        val fs = firestore ?: return
        
        // Listen to bloodDonors collection
        fs.collection("bloodDonors").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            scope.launch {
                val donors = snapshot.documents.mapNotNull { doc ->
                    val id = doc.getString("donorId") ?: doc.id
                    val lat = doc.getDouble("latitude") ?: 0.0
                    val lng = doc.getDouble("longitude") ?: 0.0
                    BloodListing(
                        id = id,
                        donorUid = doc.getString("userId") ?: doc.getString("donorUid") ?: "",
                        donorName = doc.getString("name") ?: doc.getString("donorName") ?: "Donor",
                        bloodGroup = doc.getString("bloodGroup") ?: "O+",
                        availabilityStatus = doc.getString("availability") ?: doc.getString("availabilityStatus") ?: "Available",
                        lastDonationDate = doc.getString("lastDonationDate") ?: "",
                        note = doc.getString("note") ?: "",
                        latitude = lat,
                        longitude = lng,
                        locationName = LocationAndSeedHelper.getTamilNaduCityName(lat, lng),
                        phone = doc.getString("phone") ?: ""
                    )
                }
                if (donors.isNotEmpty()) {
                    dao.insertBloodListings(donors)
                }
            }
        }

        // Also listen to bloodListings collection
        fs.collection("bloodListings").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            scope.launch {
                val donors = snapshot.documents.mapNotNull { doc ->
                    val lat = doc.getDouble("latitude") ?: 0.0
                    val lng = doc.getDouble("longitude") ?: 0.0
                    BloodListing(
                        id = doc.id,
                        donorUid = doc.getString("donorUid") ?: doc.getString("userId") ?: "",
                        donorName = doc.getString("donorName") ?: doc.getString("name") ?: "Donor",
                        bloodGroup = doc.getString("bloodGroup") ?: "O+",
                        availabilityStatus = doc.getString("availabilityStatus") ?: doc.getString("availability") ?: "Available",
                        lastDonationDate = doc.getString("lastDonationDate") ?: "",
                        note = doc.getString("note") ?: "",
                        latitude = lat,
                        longitude = lng,
                        locationName = LocationAndSeedHelper.getTamilNaduCityName(lat, lng),
                        phone = doc.getString("phone") ?: ""
                    )
                }
                if (donors.isNotEmpty()) {
                    dao.insertBloodListings(donors)
                }
            }
        }

        // Listen to bloodRequests collection
        fs.collection("bloodRequests").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            scope.launch {
                val requests = snapshot.documents.mapNotNull { doc ->
                    val lat = doc.getDouble("hospitalLatitude") ?: doc.getDouble("latitude") ?: 0.0
                    val lng = doc.getDouble("hospitalLongitude") ?: doc.getDouble("longitude") ?: 0.0
                    BloodRequest(
                        id = doc.getString("requestId") ?: doc.id,
                        requesterUid = doc.getString("requesterId") ?: doc.getString("requesterUid") ?: "",
                        requesterName = doc.getString("requesterName") ?: "Requester",
                        patientName = doc.getString("patientName") ?: "Patient",
                        bloodGroup = doc.getString("bloodGroup") ?: "O+",
                        units = doc.getLong("requiredUnits")?.toInt() ?: doc.getLong("units")?.toInt() ?: 1,
                        hospitalName = doc.getString("hospitalName") ?: "Hospital",
                        hospitalAddress = doc.getString("hospitalLocation") ?: doc.getString("hospitalAddress") ?: "",
                        latitude = lat,
                        longitude = lng,
                        requiredDate = doc.getString("requiredDate") ?: "Immediate",
                        requiredTime = doc.getString("requiredTime") ?: "Urgent",
                        isEmergency = doc.getBoolean("emergency") ?: doc.getBoolean("isEmergency") ?: false,
                        contactNumber = doc.getString("contactNumber") ?: "",
                        message = doc.getString("message") ?: "",
                        status = doc.getString("status") ?: "Pending",
                        acceptedDonorUid = doc.getString("acceptedDonorUid") ?: doc.getString("donorId"),
                        acceptedDonorName = doc.getString("acceptedDonorName"),
                        createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis()
                    )
                }
                if (requests.isNotEmpty()) {
                    dao.insertBloodRequests(requests)
                }
            }
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val currentBlood = dao.getAllBloodListingsFlow()
        // If initial blood donors not populated, insert initial Tamil Nadu dataset
        dao.insertBloodListings(LocationAndSeedHelper.getInitialBloodDonors())
        dao.insertBloodRequests(LocationAndSeedHelper.getInitialBloodRequests())
        dao.insertPharmacies(LocationAndSeedHelper.getInitialPharmacies())
        dao.insertMedicines(LocationAndSeedHelper.getInitialMedicines())
        dao.insertFoodListings(LocationAndSeedHelper.getInitialFoodListings())
    }

    // Current Auth User ID
    fun getCurrentUserUid(): String? {
        return firebaseAuth?.currentUser?.uid
    }

    fun getUserProfileFlow(uid: String): Flow<UserProfile?> = dao.getUserProfileFlow(uid)

    suspend fun getUserProfile(uid: String): UserProfile? {
        val local = dao.getUserProfile(uid)
        if (local != null && local.isProfileComplete) return local

        val remote = fetchUserProfileFromFirestore(uid)
        return remote ?: local
    }

    suspend fun fetchUserProfileFromFirestore(uid: String): UserProfile? = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext null
        return@withContext try {
            val snapshot = fs.collection("users").document(uid).get().awaitResult()
            if (snapshot.exists()) {
                val profile = UserProfile(
                    uid = snapshot.getString("uid") ?: uid,
                    name = snapshot.getString("name") ?: "",
                    email = snapshot.getString("email") ?: "",
                    phone = snapshot.getString("phone") ?: "",
                    age = snapshot.getLong("age")?.toInt() ?: 0,
                    bloodGroup = snapshot.getString("bloodGroup") ?: "",
                    address = snapshot.getString("address") ?: "",
                    photoURL = snapshot.getString("photoURL") ?: snapshot.getString("profilePhotoUrl") ?: "",
                    profilePhotoUrl = snapshot.getString("photoURL") ?: snapshot.getString("profilePhotoUrl") ?: "",
                    latitude = snapshot.getDouble("latitude") ?: 0.0,
                    longitude = snapshot.getDouble("longitude") ?: 0.0,
                    locationAccuracy = snapshot.getDouble("locationAccuracy")?.toFloat() ?: 0f,
                    locationName = snapshot.getString("locationName") ?: "",
                    locationUpdatedAt = snapshot.getLong("locationUpdatedAt") ?: System.currentTimeMillis(),
                    role = snapshot.getString("role") ?: "user",
                    isProfileComplete = snapshot.getBoolean("isProfileComplete") ?: false,
                    isGpsGranted = snapshot.getBoolean("isGpsGranted") ?: false,
                    createdAt = snapshot.getLong("createdAt") ?: System.currentTimeMillis(),
                    updatedAt = snapshot.getLong("updatedAt") ?: System.currentTimeMillis()
                )
                dao.insertUserProfile(profile)
                profile
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveUserProfile(user: UserProfile) = withContext(Dispatchers.IO) {
        dao.insertUserProfile(user)
        try {
            val userMap = mapOf(
                "uid" to user.uid,
                "name" to user.name,
                "email" to user.email,
                "phone" to user.phone,
                "age" to user.age,
                "bloodGroup" to user.bloodGroup,
                "address" to user.address,
                "photoURL" to user.photoURL,
                "latitude" to user.latitude,
                "longitude" to user.longitude,
                "locationAccuracy" to user.locationAccuracy,
                "locationUpdatedAt" to user.locationUpdatedAt,
                "role" to user.role,
                "createdAt" to user.createdAt,
                "updatedAt" to user.updatedAt,
                "isProfileComplete" to user.isProfileComplete,
                "isGpsGranted" to user.isGpsGranted
            )
            firestore?.collection("users")?.document(user.uid)?.set(userMap)
        } catch (_: Exception) {
            // Offline fallback
        }
    }

    suspend fun updateLocation(uid: String, lat: Double, lng: Double, accuracy: Float) = withContext(Dispatchers.IO) {
        val current = getUserProfile(uid) ?: UserProfile(uid = uid)
        val locationName = LocationAndSeedHelper.getTamilNaduCityName(lat, lng)
        val now = System.currentTimeMillis()
        val updated = current.copy(
            latitude = lat,
            longitude = lng,
            locationAccuracy = accuracy,
            locationName = locationName,
            isGpsGranted = true,
            locationUpdatedAt = now,
            updatedAt = now
        )
        dao.insertUserProfile(updated)
        try {
            firestore?.collection("users")?.document(uid)?.update(
                mapOf(
                    "latitude" to lat,
                    "longitude" to lng,
                    "locationAccuracy" to accuracy,
                    "locationName" to locationName,
                    "locationUpdatedAt" to now,
                    "updatedAt" to now
                )
            )
        } catch (_: Exception) {}
    }

    // Blood
    fun getAllBloodListingsFlow(): Flow<List<BloodListing>> = dao.getAllBloodListingsFlow()

    suspend fun addBloodListing(listing: BloodListing) {
        dao.insertBloodListing(listing)
        try {
            val map = mapOf(
                "donorId" to listing.id,
                "userId" to listing.donorUid,
                "donorUid" to listing.donorUid,
                "name" to listing.donorName,
                "donorName" to listing.donorName,
                "bloodGroup" to listing.bloodGroup,
                "availability" to listing.availabilityStatus,
                "availabilityStatus" to listing.availabilityStatus,
                "latitude" to listing.latitude,
                "longitude" to listing.longitude,
                "locationAccuracy" to 10f,
                "locationUpdatedAt" to System.currentTimeMillis(),
                "profilePhoto" to "",
                "lastDonationDate" to listing.lastDonationDate,
                "note" to listing.note,
                "phone" to listing.phone,
                "createdAt" to listing.createdAt
            )
            firestore?.collection("bloodDonors")?.document(listing.id)?.set(map)
            firestore?.collection("bloodListings")?.document(listing.id)?.set(map)
        } catch (_: Exception) {}
    }

    suspend fun deleteBloodListing(id: String) {
        dao.deleteBloodListing(id)
        try {
            firestore?.collection("bloodDonors")?.document(id)?.delete()
            firestore?.collection("bloodListings")?.document(id)?.delete()
        } catch (_: Exception) {}
    }

    fun getAllBloodRequestsFlow(): Flow<List<BloodRequest>> = dao.getAllBloodRequestsFlow()

    suspend fun addBloodRequest(request: BloodRequest) {
        dao.insertBloodRequest(request)
        try {
            val map = mapOf(
                "requestId" to request.id,
                "requesterId" to request.requesterUid,
                "requesterUid" to request.requesterUid,
                "requesterName" to request.requesterName,
                "patientName" to request.patientName,
                "donorId" to (request.acceptedDonorUid ?: ""),
                "bloodGroup" to request.bloodGroup,
                "requiredUnits" to request.units,
                "units" to request.units,
                "hospitalName" to request.hospitalName,
                "hospitalLocation" to request.hospitalAddress,
                "hospitalAddress" to request.hospitalAddress,
                "hospitalLatitude" to request.latitude,
                "hospitalLongitude" to request.longitude,
                "latitude" to request.latitude,
                "longitude" to request.longitude,
                "requiredDate" to request.requiredDate,
                "requiredTime" to request.requiredTime,
                "emergency" to request.isEmergency,
                "isEmergency" to request.isEmergency,
                "contactNumber" to request.contactNumber,
                "message" to request.message,
                "status" to request.status,
                "createdAt" to request.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            firestore?.collection("bloodRequests")?.document(request.id)?.set(map)
        } catch (_: Exception) {}

        // Send Notification to requester
        val notif = NalamNotification(
            id = "notif_${System.currentTimeMillis()}",
            userUid = request.requesterUid,
            title = if (request.isEmergency) "🚨 Emergency Blood Request Broadcasted" else "🩸 Blood Request Submitted",
            message = "Your request for ${request.bloodGroup} at ${request.hospitalName} has been broadcast to nearby donors.",
            type = "blood"
        )
        dao.insertNotification(notif)
    }

    suspend fun respondToBloodRequest(requestId: String, status: String, donorUid: String, donorName: String) {
        dao.updateBloodRequestStatus(requestId, status, donorUid, donorName)
        try {
            firestore?.collection("bloodRequests")?.document(requestId)?.update(
                mapOf(
                    "status" to status,
                    "acceptedDonorUid" to donorUid,
                    "acceptedDonorName" to donorName,
                    "donorId" to donorUid,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
        } catch (_: Exception) {}

        val notif = NalamNotification(
            id = "notif_${System.currentTimeMillis()}",
            userUid = donorUid,
            title = "Blood Request Status Updated",
            message = if (status == "Accepted") "A donor has accepted your blood request." else "Your blood request response was updated to $status.",
            type = "blood"
        )
        dao.insertNotification(notif)
    }

    // Pharmacy & Medicine
    fun getAllPharmaciesFlow(): Flow<List<Pharmacy>> = dao.getAllPharmaciesFlow()

    suspend fun registerPharmacy(pharmacy: Pharmacy) {
        dao.insertPharmacy(pharmacy)
        try {
            firestore?.collection("pharmacies")?.document(pharmacy.id)?.set(pharmacy)
        } catch (_: Exception) {}
    }

    suspend fun updatePharmacyStatus(pharmacyId: String, status: String) {
        dao.updatePharmacyStatus(pharmacyId, status)
    }

    fun getAllMedicinesFlow(): Flow<List<Medicine>> = dao.getAllMedicinesFlow()

    suspend fun addMedicine(medicine: Medicine) {
        dao.insertMedicine(medicine)
        try {
            firestore?.collection("medicines")?.document(medicine.id)?.set(medicine)
        } catch (_: Exception) {}
    }

    fun getAllMedicineRequestsFlow(): Flow<List<MedicineRequest>> = dao.getAllMedicineRequestsFlow()

    suspend fun sendMedicineRequest(request: MedicineRequest) {
        dao.insertMedicineRequest(request)
        val notif = NalamNotification(
            id = "notif_${System.currentTimeMillis()}",
            userUid = request.requesterUid,
            title = "💊 Medicine Request Sent",
            message = "Your request for ${request.medicineName} was sent to ${request.pharmacyName}.",
            type = "medicine"
        )
        dao.insertNotification(notif)
    }

    suspend fun updateMedicineRequestStatus(requestId: String, status: String) {
        dao.updateMedicineRequestStatus(requestId, status)
    }

    // Food
    fun getAllFoodListingsFlow(): Flow<List<FoodListing>> = dao.getAllFoodListingsFlow()

    suspend fun addFoodListing(listing: FoodListing) {
        dao.insertFoodListing(listing)
        try {
            firestore?.collection("foodListings")?.document(listing.id)?.set(listing)
        } catch (_: Exception) {}
    }

    suspend fun deleteFoodListing(id: String) {
        dao.deleteFoodListing(id)
        try {
            firestore?.collection("foodListings")?.document(id)?.delete()
        } catch (_: Exception) {}
    }

    fun getAllFoodClaimsFlow(): Flow<List<FoodClaim>> = dao.getAllFoodClaimsFlow()

    suspend fun createFoodClaim(listing: FoodListing, claimerUid: String, claimerName: String, quantity: Int, phone: String, notes: String): FoodClaim {
        val claim = FoodClaim(
            id = "claim_${System.currentTimeMillis()}",
            listingId = listing.id,
            foodName = listing.foodName,
            ownerUid = listing.ownerUid,
            claimerUid = claimerUid,
            claimerName = claimerName,
            quantityClaimed = quantity,
            claimerPhone = phone,
            pickupNotes = notes,
            status = "Pending",
            createdAt = System.currentTimeMillis()
        )
        dao.insertFoodClaim(claim)
        try {
            firestore?.collection("foodClaims")?.document(claim.id)?.set(claim)
        } catch (_: Exception) {}

        // Notify Food Owner
        val ownerNotif = NalamNotification(
            id = "notif_owner_${System.currentTimeMillis()}",
            userUid = listing.ownerUid,
            title = "🍱 New Food Claim Request",
            message = "$claimerName requested $quantity meals for '${listing.foodName}'.",
            type = "food"
        )
        dao.insertNotification(ownerNotif)

        // Notify Claimer
        val claimerNotif = NalamNotification(
            id = "notif_claimer_${System.currentTimeMillis()}",
            userUid = claimerUid,
            title = "✅ Food Claim Submitted",
            message = "Your claim for $quantity meals of '${listing.foodName}' is pending owner approval.",
            type = "food"
        )
        dao.insertNotification(claimerNotif)

        return claim
    }

    suspend fun claimFood(listingId: String, claimerUid: String, claimerName: String, quantity: Int, phone: String, notes: String) {
        val claim = FoodClaim(
            id = "claim_${System.currentTimeMillis()}",
            listingId = listingId,
            foodName = "Surplus Meals",
            ownerUid = "owner",
            claimerUid = claimerUid,
            claimerName = claimerName,
            quantityClaimed = quantity,
            claimerPhone = phone,
            pickupNotes = notes,
            status = "Pending"
        )
        dao.insertFoodClaim(claim)

        val notif = NalamNotification(
            id = "notif_${System.currentTimeMillis()}",
            userUid = claimerUid,
            title = "🍱 Food Claim Submitted",
            message = "You requested $quantity meals. Waiting for owner approval.",
            type = "food"
        )
        dao.insertNotification(notif)
    }

    suspend fun acceptFoodClaim(claim: FoodClaim) {
        dao.updateFoodClaimStatus(claim.id, "Accepted")
        try {
            firestore?.collection("foodClaims")?.document(claim.id)?.update("status", "Accepted")
        } catch (_: Exception) {}

        val notif = NalamNotification(
            id = "notif_acc_${System.currentTimeMillis()}",
            userUid = claim.claimerUid,
            title = "✅ Food Claim Accepted!",
            message = "Your claim for ${claim.quantityClaimed} meals of '${claim.foodName}' was accepted. You can now view contact details & navigate for pickup.",
            type = "food"
        )
        dao.insertNotification(notif)
    }

    suspend fun rejectFoodClaim(claim: FoodClaim, listing: FoodListing?) {
        dao.updateFoodClaimStatus(claim.id, "Rejected")
        try {
            firestore?.collection("foodClaims")?.document(claim.id)?.update("status", "Rejected")
        } catch (_: Exception) {}

        listing?.let {
            val restoredQty = it.remainingQuantity + claim.quantityClaimed
            val newStatus = if (restoredQty > 0) "Available" else it.status
            val updatedListing = it.copy(remainingQuantity = restoredQty, status = newStatus)
            dao.insertFoodListing(updatedListing)
            try {
                firestore?.collection("foodListings")?.document(it.id)?.set(updatedListing)
            } catch (_: Exception) {}
        }

        val notif = NalamNotification(
            id = "notif_rej_${System.currentTimeMillis()}",
            userUid = claim.claimerUid,
            title = "❌ Food Claim Declined",
            message = "Your claim for '${claim.foodName}' was declined by the donor.",
            type = "food"
        )
        dao.insertNotification(notif)
    }

    suspend fun cancelFoodClaim(claim: FoodClaim, listing: FoodListing?) {
        dao.updateFoodClaimStatus(claim.id, "Cancelled")
        try {
            firestore?.collection("foodClaims")?.document(claim.id)?.update("status", "Cancelled")
        } catch (_: Exception) {}

        listing?.let {
            val restoredQty = it.remainingQuantity + claim.quantityClaimed
            val newStatus = if (restoredQty > 0) "Available" else it.status
            val updatedListing = it.copy(remainingQuantity = restoredQty, status = newStatus)
            dao.insertFoodListing(updatedListing)
            try {
                firestore?.collection("foodListings")?.document(it.id)?.set(updatedListing)
            } catch (_: Exception) {}
        }

        val notif = NalamNotification(
            id = "notif_can_${System.currentTimeMillis()}",
            userUid = claim.ownerUid,
            title = "🍱 Claim Cancelled",
            message = "${claim.claimerName} cancelled their claim for ${claim.quantityClaimed} meals of '${claim.foodName}'.",
            type = "food"
        )
        dao.insertNotification(notif)
    }

    suspend fun markFoodClaimCollected(claim: FoodClaim) {
        dao.updateFoodClaimStatus(claim.id, "Completed")
        try {
            firestore?.collection("foodClaims")?.document(claim.id)?.update("status", "Completed")
        } catch (_: Exception) {}

        val notif = NalamNotification(
            id = "notif_comp_${System.currentTimeMillis()}",
            userUid = claim.ownerUid,
            title = "✅ Food Collected",
            message = "${claim.claimerName} collected ${claim.quantityClaimed} meals of '${claim.foodName}'. Thank you for sharing surplus food!",
            type = "food"
        )
        dao.insertNotification(notif)
    }

    suspend fun updateFoodClaimStatus(claimId: String, status: String) {
        dao.updateFoodClaimStatus(claimId, status)
    }

    // Notifications
    fun getNotificationsFlow(uid: String): Flow<List<NalamNotification>> = dao.getNotificationsFlow(uid)

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }
}
