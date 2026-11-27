package com.romromyxc.sanzowada.color

import android.graphics.Color
import androidx.core.graphics.ColorUtils
import com.romromyxc.sanzowada.data.FaceProfile
import com.romromyxc.sanzowada.data.WadaColor
import com.romromyxc.sanzowada.data.WadaCombination
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

object ColorMath {

    fun rgbToLab(r: Int, g: Int, b: Int): DoubleArray {
        val lab = DoubleArray(3)
        ColorUtils.RGBToLAB(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255), lab)
        return lab
    }

    fun rgbToHex(r: Int, g: Int, b: Int): String {
        return String.format("#%02X%02X%02X", r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
    }

    fun deltaE(lab1: DoubleArray, lab2: List<Double>): Double {
        val dl = lab1[0] - lab2[0]
        val da = lab1[1] - lab2[1]
        val db = lab1[2] - lab2[2]
        return sqrt(dl.pow(2) + da.pow(2) + db.pow(2))
    }

    fun findNearestWadaColor(r: Int, g: Int, b: Int, catalog: List<WadaColor>): WadaColor {
        val targetLab = rgbToLab(r, g, b)
        return catalog.minByOrNull { deltaE(targetLab, it.lab) } ?: catalog.first()
    }

    fun classifyFaceTone(id: String, name: String, r: Int, g: Int, b: Int): FaceProfile {
        val lab = rgbToLab(r, g, b)
        val l = lab[0]
        val a = lab[1]
        val bVal = lab[2]

        val undertone = when {
            bVal - a > 9.0 -> "Warm"
            bVal - a < 3.5 -> "Cool"
            else -> "Neutral"
        }

        val depth = when {
            l >= 68.0 -> "Light"
            l >= 48.0 -> "Medium"
            else -> "Deep"
        }

        return FaceProfile(
            id = id,
            name = name,
            hex = rgbToHex(r, g, b),
            l = l,
            a = a,
            b = bVal,
            undertone = undertone,
            depth = depth
        )
    }

    fun scoreCombinationForFace(combo: WadaCombination, face: FaceProfile?): WadaCombination {
        if (face == null) return combo.copy(faceScore = 80, harmonyLabel = "Classic Wada")

        var undertoneMatches = 0
        var bestContrast = 0.0

        for (c in combo.colors) {
            val cA = c.lab[1]
            val cB = c.lab[2]
            val cL = c.lab[0]

            val isWarmColor = (cB - cA) > 6.0
            val isCoolColor = (cB - cA) < 2.0

            when (face.undertone) {
                "Warm" -> if (isWarmColor) undertoneMatches++
                "Cool" -> if (isCoolColor) undertoneMatches++
                "Neutral" -> undertoneMatches++
            }

            val contrast = abs(face.l - cL)
            if (contrast > bestContrast) bestContrast = contrast
        }

        val undertoneRatio = undertoneMatches.toDouble() / combo.colors.size
        val contrastScore = (bestContrast.coerceAtMost(45.0) / 45.0)
        val total = ((undertoneRatio * 60.0) + (contrastScore * 40.0)).roundToInt().coerceIn(45, 99)

        val label = when {
            total >= 86 -> "Best Face Match ($total%)"
            total >= 72 -> "${face.undertone} Harmony ($total%)"
            else -> "Bold Contrast ($total%)"
        }

        return combo.copy(faceScore = total, harmonyLabel = label)
    }
}
