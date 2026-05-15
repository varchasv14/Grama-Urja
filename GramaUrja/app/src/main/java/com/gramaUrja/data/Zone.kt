package com.gramaUrja.data

import com.google.firebase.Timestamp

data class Zone(
    val id: String = "",
    val name: String = "",
    val status: PowerStatus = PowerStatus.UNKNOWN,
    val updatedAt: Timestamp? = null,
    val updatedBy: String = "",
    val updatedByEmail: String = "",
    val village: String = ""
) {
    // Firestore needs a no-arg constructor
    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Zone {
            val statusStr = map["status"] as? String ?: "UNKNOWN"
            return Zone(
                id = id,
                name = map["name"] as? String ?: "",
                status = when (statusStr) {
                    "ON"  -> PowerStatus.ON
                    "OFF" -> PowerStatus.OFF
                    else  -> PowerStatus.UNKNOWN
                },
                updatedAt = map["updatedAt"] as? Timestamp,
                updatedBy = map["updatedBy"] as? String ?: "",
                updatedByEmail = map["updatedByEmail"] as? String ?: "",
                village = map["village"] as? String ?: ""
            )
        }
    }
}

enum class PowerStatus { ON, OFF, UNKNOWN }

val VILLAGES = listOf(
    "Rampur", "Dholakpur", "Kishanpur", "Sonpur", "Gopalganj"
)

data class CropPumpTime(val crop: String, val hoursPerAcre: Double)

val CROP_PUMP_TIMES = listOf(
    CropPumpTime("Rice (Paddy)", 4.0),
    CropPumpTime("Wheat", 2.0),
    CropPumpTime("Sugarcane", 3.0),
    CropPumpTime("Cotton", 1.5),
    CropPumpTime("Vegetables", 1.0)
)
