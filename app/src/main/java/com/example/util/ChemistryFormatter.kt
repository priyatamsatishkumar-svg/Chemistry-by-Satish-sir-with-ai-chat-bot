package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.sp

object ChemistryFormatter {
    private val subscriptMap = mapOf(
        '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
        '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉'
    )

    private val superscriptMap = mapOf(
        '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
        '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
        '+' to '⁺', '-' to '⁻'
    )

    private val commonReplacements = listOf(
        "<=>" to "⇌",
        "<->" to "⇌",
        "-->" to "➔",
        "->" to "➔",
        "=>" to "➔",
        "H2O" to "H₂O",
        "H2O2" to "H₂O₂",
        "CO2" to "CO₂",
        "SO2" to "SO₂",
        "SO3" to "SO₃",
        "SO4^2-" to "SO₄²⁻",
        "SO42-" to "SO₄²⁻",
        "NO2" to "NO₂",
        "NO3-" to "NO₃⁻",
        "NH3" to "NH₃",
        "NH4+" to "NH₄⁺",
        "H2SO4" to "H₂SO₄",
        "HNO3" to "HNO₃",
        "H3PO4" to "H₃PO₄",
        "CH4" to "CH₄",
        "C2H6" to "C₂H₆",
        "C2H4" to "C₂H₄",
        "C2H2" to "C₂H₂",
        "C6H6" to "C₆H₆",
        "CH3" to "CH₃",
        "CH2" to "CH₂",
        "C2H5" to "C₂H₅",
        "Fe3+" to "Fe³⁺",
        "Fe2+" to "Fe²⁺",
        "Cu2+" to "Cu²⁺",
        "Zn2+" to "Zn²⁺",
        "Cr3+" to "Cr³⁺",
        "Mn2+" to "Mn²⁺",
        "MnO4-" to "MnO₄⁻",
        "Cr2O7^2-" to "Cr₂O₇²⁻",
        "AlCl3" to "AlCl₃",
        "PCl5" to "PCl₅",
        "PCl3" to "PCl₃",
        "SF6" to "SF₆",
        "SF4" to "SF₄",
        "IF7" to "IF₇",
        "XeF4" to "XeF₄",
        "XeF2" to "XeF₂",
        "XeOF4" to "XeOF₄",
        "ClF3" to "ClF₃",
        "BrF5" to "BrF₅",
        "BF3" to "BF₃",
        "BeCl2" to "BeCl₂",
        "KMnO4" to "KMnO₄",
        "K2Cr2O7" to "K₂Cr₂O₇",
        "NaBH4" to "NaBH₄",
        "LiAlH4" to "LiAlH₄",
        "MgBr" to "MgBr",
        "sp3d2" to "sp³d²",
        "sp3d" to "sp³d",
        "sp3" to "sp³",
        "sp2" to "sp²",
        "d2sp3" to "d²sp³",
        "dsp2" to "dsp²"
    )

    fun format(raw: String): String {
        var result = raw
        for ((pattern, replacement) in commonReplacements) {
            result = result.replace(pattern, replacement)
        }
        // Convert explicit caret superscripts like ^3+, ^2-, ^-1, ^+2
        result = Regex("\\^([0-9+-]+)").replace(result) { match ->
            match.groupValues[1].map { superscriptMap[it] ?: it }.joinToString("")
        }
        // Convert explicit underscore subscripts like _2, _4
        result = Regex("_([0-9]+)").replace(result) { match ->
            match.groupValues[1].map { subscriptMap[it] ?: it }.joinToString("")
        }
        return result
    }

    fun toAnnotatedFormula(raw: String): AnnotatedString {
        val normalized = format(raw)
        return buildAnnotatedString {
            normalized.forEach { ch ->
                when (ch) {
                    in '₀'..'₉' -> {
                        val baseDigit = ('0'.code + (ch.code - '₀'.code)).toChar()
                        pushStyle(
                            SpanStyle(
                                baselineShift = BaselineShift.Subscript,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        append(baseDigit)
                        pop()
                    }
                    '⁰', '¹', '²', '³', '⁴', '⁵', '⁶', '⁷', '⁸', '⁹', '⁺', '⁻' -> {
                        val mapped = when (ch) {
                            '⁰' -> '0'
                            '¹' -> '1'
                            '²' -> '2'
                            '³' -> '3'
                            '⁴' -> '4'
                            '⁵' -> '5'
                            '⁶' -> '6'
                            '⁷' -> '7'
                            '⁸' -> '8'
                            '⁹' -> '9'
                            '⁺' -> '+'
                            '⁻' -> '-'
                            else -> ch
                        }
                        pushStyle(
                            SpanStyle(
                                baselineShift = BaselineShift.Superscript,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        append(mapped)
                        pop()
                    }
                    else -> append(ch)
                }
            }
        }
    }
}
