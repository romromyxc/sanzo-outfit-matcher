package com.romromyxc.sanzowada.data

import kotlinx.serialization.Serializable

@Serializable
data class WadaColor(
    val name: String,
    val combinations: List<Int>,
    val swatch: Int,
    val cmyk: List<Int>,
    val lab: List<Double>,
    val rgb: List<Int>,
    val hex: String
)

data class WadaCombination(
    val id: Int,
    val colors: List<WadaColor>,
    val faceScore: Int = 0,
    val harmonyLabel: String = ""
)

@Serializable
data class FaceProfile(
    val id: String,
    val name: String,
    val hex: String,
    val l: Double,
    val a: Double,
    val b: Double,
    val undertone: String, // "Warm", "Cool", "Neutral"
    val depth: String      // "Light", "Medium", "Deep"
)

@Serializable
data class SavedOutfit(
    val id: String,
    val title: String,
    val combinationId: Int,
    val colorHexes: List<String>,
    val colorNames: List<String>,
    val roleLabels: List<String>, // e.g., ["Top / Shirt", "Bottom", "Dupatta / Accent"]
    val faceProfileId: String?,
    val faceProfileName: String?,
    val faceHex: String?,
    val harmonyLabel: String,
    val occasion: String,         // "Daily", "Office", "Festive", "Party"
    val notes: String = "",
    val savedAt: Long = System.currentTimeMillis()
)
