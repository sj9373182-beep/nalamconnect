package com.example.data

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object LocationAndSeedHelper {

    /**
     * Calculate Haversine distance in Kilometers between two lat/lng coordinates.
     */
    fun calculateDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val r = 6371.0 // Earth's mean radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val dist = r * c
        return (dist * 10).toInt() / 10.0 // Round to 1 decimal place
    }

    /**
     * Helper to get city/region label based on lat/lng in Tamil Nadu.
     */
    fun getTamilNaduCityName(lat: Double, lng: Double): String {
        return when {
            calculateDistanceKm(lat, lng, 9.9252, 78.1198) <= 25 -> "Madurai, Tamil Nadu"
            calculateDistanceKm(lat, lng, 13.0827, 80.2707) <= 30 -> "Chennai, Tamil Nadu"
            calculateDistanceKm(lat, lng, 11.0168, 76.9558) <= 25 -> "Coimbatore, Tamil Nadu"
            calculateDistanceKm(lat, lng, 10.7905, 78.7047) <= 25 -> "Trichy, Tamil Nadu"
            calculateDistanceKm(lat, lng, 11.6643, 78.1460) <= 25 -> "Salem, Tamil Nadu"
            calculateDistanceKm(lat, lng, 10.3673, 77.9803) <= 25 -> "Dindigul, Tamil Nadu"
            calculateDistanceKm(lat, lng, 10.0104, 77.4768) <= 25 -> "Theni, Tamil Nadu"
            calculateDistanceKm(lat, lng, 8.7139, 77.7567) <= 25 -> "Tirunelveli, Tamil Nadu"
            else -> "Tamil Nadu (${String.format("%.4f", lat)}, ${String.format("%.4f", lng)})"
        }
    }

    /**
     * Initial Seed Data representing Tamil Nadu community resources
     */
    fun getInitialBloodDonors(): List<BloodListing> = emptyList()

    fun getInitialBloodRequests(): List<BloodRequest> = emptyList()

    fun getInitialPharmacies(): List<Pharmacy> = listOf(
        Pharmacy(
            id = "pharm_1",
            ownerUid = "owner_sri_meds",
            pharmacyName = "Sri Medicals & Surgicals",
            ownerName = "Senthil Nathan",
            phone = "+91 452 253 1122",
            address = "45, East Veli Street, Madurai",
            openTime = "07:00",
            closeTime = "23:00",
            latitude = 9.9200,
            longitude = 78.1180,
            licenseNumber = "TN-MDU-2023-8821",
            verificationStatus = "Verified",
            rating = 4.9f
        ),
        Pharmacy(
            id = "pharm_2",
            ownerUid = "owner_apollo_pharm",
            pharmacyName = "Apollo Pharmacy 24/7",
            ownerName = "Manager Rajesh",
            phone = "+91 452 258 4400",
            address = "12, Bypass Road, Madurai",
            openTime = "00:00",
            closeTime = "23:59", // 24 hours
            latitude = 9.9280,
            longitude = 78.1090,
            licenseNumber = "TN-MDU-2021-1042",
            verificationStatus = "Verified",
            rating = 4.8f
        ),
        Pharmacy(
            id = "pharm_3",
            ownerUid = "owner_medplus",
            pharmacyName = "MedPlus Healthcare",
            ownerName = "Vijay Anand",
            phone = "+91 452 245 9900",
            address = "88, KK Nagar Main Road, Madurai",
            openTime = "08:00",
            closeTime = "22:30",
            latitude = 9.9340,
            longitude = 78.1330,
            licenseNumber = "TN-MDU-2022-5590",
            verificationStatus = "Verified",
            rating = 4.7f
        )
    )

    fun getInitialMedicines(): List<Medicine> = listOf(
        Medicine(
            id = "med_1",
            pharmacyId = "pharm_1",
            pharmacyName = "Sri Medicals & Surgicals",
            medicineName = "Paracetamol (Dolo 650)",
            brand = "Micro Labs",
            strength = "650mg",
            stockQuantity = 120,
            price = 32.50,
            isPrescriptionRequired = false,
            expiryDate = "2027-10",
            latitude = 9.9200,
            longitude = 78.1180,
            phone = "+91 452 253 1122"
        ),
        Medicine(
            id = "med_2",
            pharmacyId = "pharm_1",
            pharmacyName = "Sri Medicals & Surgicals",
            medicineName = "Amoxicillin 500mg",
            brand = "Cipla",
            strength = "500mg",
            stockQuantity = 45,
            price = 85.00,
            isPrescriptionRequired = true,
            expiryDate = "2027-06",
            latitude = 9.9200,
            longitude = 78.1180,
            phone = "+91 452 253 1122"
        ),
        Medicine(
            id = "med_3",
            pharmacyId = "pharm_2",
            pharmacyName = "Apollo Pharmacy 24/7",
            medicineName = "Paracetamol (Dolo 650)",
            brand = "Micro Labs",
            strength = "650mg",
            stockQuantity = 200,
            price = 34.00,
            isPrescriptionRequired = false,
            expiryDate = "2028-01",
            latitude = 9.9280,
            longitude = 78.1090,
            phone = "+91 452 258 4400"
        ),
        Medicine(
            id = "med_4",
            pharmacyId = "pharm_2",
            pharmacyName = "Apollo Pharmacy 24/7",
            medicineName = "Metformin 500mg",
            brand = "Sun Pharma",
            strength = "500mg",
            stockQuantity = 90,
            price = 42.00,
            isPrescriptionRequired = true,
            expiryDate = "2027-12",
            latitude = 9.9280,
            longitude = 78.1090,
            phone = "+91 452 258 4400"
        ),
        Medicine(
            id = "med_5",
            pharmacyId = "pharm_3",
            pharmacyName = "MedPlus Healthcare",
            medicineName = "Cetirizine 10mg",
            brand = "Dr. Reddy's",
            strength = "10mg",
            stockQuantity = 150,
            price = 22.00,
            isPrescriptionRequired = false,
            expiryDate = "2027-08",
            latitude = 9.9340,
            longitude = 78.1330,
            phone = "+91 452 245 9900"
        )
    )

    fun getInitialFoodListings(): List<FoodListing> = listOf(
        FoodListing(
            id = "food_1",
            ownerUid = "uid_hotel_annapoorna",
            ownerName = "Hotel Sree Annapoorna (Surplus)",
            organizationName = "Hotel Sree Annapoorna Grand",
            organizationType = "Restaurant / Hotel",
            foodName = "Fresh South Indian Meals (Sambar, Rasam, Poriyal & Rice)",
            totalQuantity = 25,
            remainingQuantity = 18,
            isVeg = true,
            photoUrl = "",
            preparedTime = "12:30 PM Today",
            safePickupTimeMillis = System.currentTimeMillis() + (3 * 3600 * 1000), // 3 hours remaining
            safePickupTimeFormatted = "In 3 hours",
            description = "Hygienically packed surplus meals from lunch wedding banquet. Clean hot containers.",
            contactPreference = "Phone & In-App",
            latitude = 9.9260,
            longitude = 78.1220,
            locationName = "Town Hall Road, Madurai",
            phone = "+91 98422 77889",
            status = "Available"
        ),
        FoodListing(
            id = "food_2",
            ownerUid = "uid_bakery_fresh",
            ownerName = "Aavin & Bakers Corner",
            organizationName = "Bakers Corner Community Trust",
            organizationType = "Bakery / Food Outlet",
            foodName = "Fresh Milk Breads & Veg Puffs",
            totalQuantity = 15,
            remainingQuantity = 10,
            isVeg = true,
            photoUrl = "",
            preparedTime = "09:00 AM Today",
            safePickupTimeMillis = System.currentTimeMillis() + (6 * 3600 * 1000),
            safePickupTimeFormatted = "In 6 hours",
            description = "Unsold morning batch bakery items, wrapped fresh for needy community organizations or individuals.",
            contactPreference = "Phone Call",
            latitude = 9.9310,
            longitude = 78.1290,
            locationName = "KK Nagar 80ft Road, Madurai",
            phone = "+91 97911 33221",
            status = "Available"
        ),
        FoodListing(
            id = "food_3",
            ownerUid = "uid_hostel_mess",
            ownerName = "Anna University Mess Community",
            organizationName = "No Food Waste NGO & Mess Union",
            organizationType = "NGO / Charity",
            foodName = "Chapati & Mixed Veg Kurma",
            totalQuantity = 30,
            remainingQuantity = 30,
            isVeg = true,
            photoUrl = "",
            preparedTime = "01:00 PM Today",
            safePickupTimeMillis = System.currentTimeMillis() + (4 * 3600 * 1000),
            safePickupTimeFormatted = "In 4 hours",
            description = "Surplus chapatis from student event. Packaged cleanly in hot boxes.",
            contactPreference = "In-App Claim",
            latitude = 9.9450,
            longitude = 78.1400,
            locationName = "Mattuthavani, Madurai",
            phone = "+91 94433 88112",
            status = "Available"
        )
    )
}
