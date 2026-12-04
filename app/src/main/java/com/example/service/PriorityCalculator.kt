package com.example.service

import com.example.data.model.PriorityLevel

object PriorityCalculator {
    const val FORMULA_VERSION = "v1.2-jh-gov"

    data class PriorityResult(
        val totalScore: Int,
        val level: PriorityLevel,
        val breakdown: Map<String, Int>,
        val formulaVersion: String = FORMULA_VERSION
    )

    fun calculate(
        peopleAffected: Int,
        severity: PriorityLevel,
        urgency: PriorityLevel,
        spread: String
    ): PriorityResult {
        // 1. People Affected (0 - 35 points)
        val peopleScore = when {
            peopleAffected >= 2000 -> 35
            peopleAffected >= 500 -> 28
            peopleAffected >= 150 -> 20
            peopleAffected >= 50 -> 14
            else -> 8
        }

        // 2. Severity (0 - 25 points)
        val severityScore = when (severity) {
            PriorityLevel.CRITICAL -> 25
            PriorityLevel.HIGH -> 20
            PriorityLevel.MEDIUM -> 13
            PriorityLevel.LOW -> 6
        }

        // 3. Urgency (0 - 25 points)
        val urgencyScore = when (urgency) {
            PriorityLevel.CRITICAL -> 25
            PriorityLevel.HIGH -> 20
            PriorityLevel.MEDIUM -> 13
            PriorityLevel.LOW -> 6
        }

        // 4. Spread (0 - 15 points)
        val spreadScore = when {
            spread.contains("District", ignoreCase = true) -> 15
            spread.contains("Block", ignoreCase = true) -> 12
            spread.contains("Panchayat", ignoreCase = true) -> 8
            spread.contains("Community", ignoreCase = true) -> 10
            else -> 5 // Single village / hamlet
        }

        val total = (peopleScore + severityScore + urgencyScore + spreadScore).coerceIn(0, 100)

        val level = when {
            total >= 80 -> PriorityLevel.CRITICAL
            total >= 60 -> PriorityLevel.HIGH
            total >= 35 -> PriorityLevel.MEDIUM
            else -> PriorityLevel.LOW
        }

        val breakdown = mapOf(
            "People Affected" to peopleScore,
            "Severity" to severityScore,
            "Urgency" to urgencyScore,
            "Spread" to spreadScore
        )

        return PriorityResult(
            totalScore = total,
            level = level,
            breakdown = breakdown,
            formulaVersion = FORMULA_VERSION
        )
    }
}
