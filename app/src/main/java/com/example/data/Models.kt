package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// User Profile Model
@Entity(tableName = "users")
data class UserProfile(
    @PrimaryKey val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val age: Int = 0,
    val address: String = "",
    val bloodGroup: String = "",
    val photoURL: String = "",
    val profilePhotoUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationAccuracy: Float = 0f,
    val locationName: String = "",
    val locationUpdatedAt: Long = System.currentTimeMillis(),
    val role: String = "user", // "user", "pharmacy", "admin"
    val isProfileComplete: Boolean = false,
    val isGpsGranted: Boolean = false,
    val accountStatus: String = "active",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// Blood Donor Availability Listing
@Entity(tableName = "blood_listings")
data class BloodListing(
    @PrimaryKey val id: String = "",
    val donorUid: String = "",
    val donorName: String = "",
    val bloodGroup: String = "O+",
    val availabilityStatus: String = "Available", // "Available", "Unavailable", "Recently Donated"
    val lastDonationDate: String = "",
    val note: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationName: String = "",
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Blood Request
@Entity(tableName = "blood_requests")
data class BloodRequest(
    @PrimaryKey val id: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val patientName: String = "",
    val bloodGroup: String = "O+",
    val units: Int = 1,
    val hospitalName: String = "",
    val hospitalAddress: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val requiredDate: String = "",
    val requiredTime: String = "",
    val isEmergency: Boolean = false,
    val contactNumber: String = "",
    val message: String = "",
    val status: String = "Pending", // "Pending", "Accepted", "Declined", "Cancelled", "Completed"
    val acceptedDonorUid: String? = null,
    val acceptedDonorName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// Pharmacy Directory
@Entity(tableName = "pharmacies")
data class Pharmacy(
    @PrimaryKey val id: String = "",
    val ownerUid: String = "",
    val pharmacyName: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val address: String = "",
    val openTime: String = "08:00",
    val closeTime: String = "22:00",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val licenseNumber: String = "",
    val verificationStatus: String = "Verified", // "Pending", "Verified", "Rejected"
    val rating: Float = 4.8f,
    val createdAt: Long = System.currentTimeMillis()
)

// Medicine Inventory
@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey val id: String = "",
    val pharmacyId: String = "",
    val pharmacyName: String = "",
    val medicineName: String = "",
    val brand: String = "",
    val strength: String = "500mg",
    val stockQuantity: Int = 50,
    val price: Double = 0.0,
    val isPrescriptionRequired: Boolean = false,
    val expiryDate: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Medicine Request / Order
@Entity(tableName = "medicine_requests")
data class MedicineRequest(
    @PrimaryKey val id: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val medicineId: String = "",
    val medicineName: String = "",
    val pharmacyId: String = "",
    val pharmacyName: String = "",
    val quantity: Int = 1,
    val contactNumber: String = "",
    val notes: String = "",
    val status: String = "Pending", // "Pending", "Accepted", "Declined", "Cancelled", "Completed"
    val createdAt: Long = System.currentTimeMillis()
)

// Surplus Food Listing
@Entity(tableName = "food_listings")
data class FoodListing(
    @PrimaryKey val id: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val organizationName: String = "",
    val organizationType: String = "Community / Individual", // "NGO / Charity", "Restaurant / Hotel", "Wedding / Event", "Community / Individual"
    val foodName: String = "",
    val totalQuantity: Int = 10,
    val remainingQuantity: Int = 10,
    val isVeg: Boolean = true,
    val photoUrl: String = "",
    val preparedTime: String = "",
    val safePickupTimeMillis: Long = System.currentTimeMillis() + 14400000, // Default 4 hours from now
    val safePickupTimeFormatted: String = "",
    val description: String = "",
    val contactPreference: String = "Phone & In-App",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val locationName: String = "",
    val phone: String = "",
    val status: String = "Available", // "Available", "Fully Claimed", "Expired"
    val createdAt: Long = System.currentTimeMillis()
)

// Food Claim
@Entity(tableName = "food_claims")
data class FoodClaim(
    @PrimaryKey val id: String = "",
    val listingId: String = "",
    val foodName: String = "",
    val ownerUid: String = "",
    val claimerUid: String = "",
    val claimerName: String = "",
    val quantityClaimed: Int = 1,
    val claimerPhone: String = "",
    val pickupNotes: String = "",
    val status: String = "Pending", // "Pending", "Accepted", "Rejected", "Completed"
    val createdAt: Long = System.currentTimeMillis()
)

// User Notification
@Entity(tableName = "notifications")
data class NalamNotification(
    @PrimaryKey val id: String = "",
    val userUid: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "system", // "blood", "medicine", "food", "system"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
