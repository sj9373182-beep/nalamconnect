package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface NalamDao {
    // User Profile
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    fun getUserProfileFlow(uid: String): Flow<UserProfile?>

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserProfile(uid: String): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(user: UserProfile)

    // Blood Listings
    @Query("SELECT * FROM blood_listings ORDER BY createdAt DESC")
    fun getAllBloodListingsFlow(): Flow<List<BloodListing>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodListings(listings: List<BloodListing>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodListing(listing: BloodListing)

    @Query("DELETE FROM blood_listings WHERE id = :id")
    suspend fun deleteBloodListing(id: String)

    // Blood Requests
    @Query("SELECT * FROM blood_requests ORDER BY isEmergency DESC, createdAt DESC")
    fun getAllBloodRequestsFlow(): Flow<List<BloodRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodRequests(requests: List<BloodRequest>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBloodRequest(request: BloodRequest)

    @Query("UPDATE blood_requests SET status = :status, acceptedDonorUid = :donorUid, acceptedDonorName = :donorName WHERE id = :requestId")
    suspend fun updateBloodRequestStatus(requestId: String, status: String, donorUid: String?, donorName: String?)

    // Pharmacies
    @Query("SELECT * FROM pharmacies ORDER BY pharmacyName ASC")
    fun getAllPharmaciesFlow(): Flow<List<Pharmacy>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPharmacies(pharmacies: List<Pharmacy>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPharmacy(pharmacy: Pharmacy)

    @Query("UPDATE pharmacies SET verificationStatus = :status WHERE id = :pharmacyId")
    suspend fun updatePharmacyStatus(pharmacyId: String, status: String)

    // Medicines
    @Query("SELECT * FROM medicines ORDER BY medicineName ASC")
    fun getAllMedicinesFlow(): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicines(medicines: List<Medicine>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    // Medicine Requests
    @Query("SELECT * FROM medicine_requests ORDER BY createdAt DESC")
    fun getAllMedicineRequestsFlow(): Flow<List<MedicineRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicineRequest(request: MedicineRequest)

    @Query("UPDATE medicine_requests SET status = :status WHERE id = :requestId")
    suspend fun updateMedicineRequestStatus(requestId: String, status: String)

    // Food Listings
    @Query("SELECT * FROM food_listings ORDER BY createdAt DESC")
    fun getAllFoodListingsFlow(): Flow<List<FoodListing>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodListings(listings: List<FoodListing>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodListing(listing: FoodListing)

    @Query("DELETE FROM food_listings WHERE id = :id")
    suspend fun deleteFoodListing(id: String)

    @Query("UPDATE food_listings SET remainingQuantity = :remaining, status = :status WHERE id = :id")
    suspend fun updateFoodQuantityAndStatus(id: String, remaining: Int, status: String)

    // Food Claims
    @Query("SELECT * FROM food_claims ORDER BY createdAt DESC")
    fun getAllFoodClaimsFlow(): Flow<List<FoodClaim>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodClaim(claim: FoodClaim)

    @Query("UPDATE food_claims SET status = :status WHERE id = :claimId")
    suspend fun updateFoodClaimStatus(claimId: String, status: String)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userUid = :uid ORDER BY timestamp DESC")
    fun getNotificationsFlow(uid: String): Flow<List<NalamNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NalamNotification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)
}

@Database(
    entities = [
        UserProfile::class,
        BloodListing::class,
        BloodRequest::class,
        Pharmacy::class,
        Medicine::class,
        MedicineRequest::class,
        FoodListing::class,
        FoodClaim::class,
        NalamNotification::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun nalamDao(): NalamDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nalamconnect_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
