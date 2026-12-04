package com.example.service

import com.example.data.entity.UniversityProfileEntity
import com.example.data.model.ChallengeCategory

object UniversityMatchingEngine {

    data class UniversityMatch(
        val university: UniversityProfileEntity,
        val matchScore: Int, // 0 to 100%
        val matchedDisciplines: List<String>,
        val matchedExpertise: List<String>,
        val proximityBonus: Int,
        val explanation: String
    )

    // District proximity lookup for Jharkhand
    private val neighboringDistricts = mapOf(
        "Ranchi" to listOf("Ramgarh", "Khunti", "Gumla", "Lohardaga", "Purulia", "Bokaro"),
        "Gumla" to listOf("Ranchi", "Khunti", "Simdega", "Lohardaga", "Latehar"),
        "Dhanbad" to listOf("Bokaro", "Giridih", "Jamtara", "Purulia"),
        "East Singhbhum" to listOf("Saraikela Kharsawan", "West Singhbhum"),
        "Hazaribagh" to listOf("Ramgarh", "Bokaro", "Chatra", "Koderma", "Giridih"),
        "Deoghar" to listOf("Dumka", "Giridih", "Jamtara", "Banka")
    )

    fun calculateMatch(
        challengeCategory: ChallengeCategory,
        requiredDisciplines: String,
        requiredTechnologies: String,
        district: String,
        universities: List<UniversityProfileEntity>
    ): List<UniversityMatch> {
        val reqDisciplineTokens = requiredDisciplines.split(",", ";", "/").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val reqTechTokens = requiredTechnologies.split(",", ";", "/").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

        return universities.map { uni ->
            val uniDepts = uni.departments.split(",", ";", "/").map { it.trim().lowercase() }
            val uniExpertise = uni.keyExpertise.split(",", ";", "/").map { it.trim().lowercase() }

            // 1. Department / Discipline Overlap (Max 40 points)
            val matchedDepts = mutableListOf<String>()
            var deptPoints = 0
            for (req in reqDisciplineTokens) {
                val match = uniDepts.firstOrNull { dept -> dept.contains(req) || req.contains(dept) }
                if (match != null) {
                    matchedDepts.add(req.replaceFirstChar { it.uppercase() })
                    deptPoints += 15
                }
            }
            // Category specific alignment bonus
            if (challengeCategory == ChallengeCategory.AGRICULTURE && uni.departments.contains("Agriculture", ignoreCase = true)) {
                deptPoints += 15
            }
            deptPoints = deptPoints.coerceAtMost(40)

            // 2. Technology & Expertise Overlap (Max 40 points)
            val matchedTech = mutableListOf<String>()
            var techPoints = 0
            for (req in reqTechTokens) {
                val match = uniExpertise.firstOrNull { exp -> exp.contains(req) || req.contains(exp) }
                if (match != null) {
                    matchedTech.add(req.replaceFirstChar { it.uppercase() })
                    techPoints += 12
                }
            }
            techPoints = (techPoints + 10).coerceAtMost(40) // Base tech competence

            // 3. Proximity Bonus (Max 20 points)
            val proximityBonus = when {
                uni.district.equals(district, ignoreCase = true) -> 20
                neighboringDistricts[district]?.any { it.equals(uni.district, ignoreCase = true) } == true -> 10
                else -> 4
            }

            val totalScore = (deptPoints + techPoints + proximityBonus).coerceIn(45, 98)

            val matchedStr = (matchedDepts + matchedTech).distinct().take(3).joinToString(", ")
            val proxStr = if (proximityBonus >= 15) "+${proximityBonus}% Same District (${uni.district})"
                          else if (proximityBonus >= 10) "+${proximityBonus}% Proximity (${uni.district})"
                          else "+${proximityBonus}% Statewide"

            val explanation = if (matchedStr.isNotEmpty()) {
                "Matched: $matchedStr · $proxStr"
            } else {
                "General STEM / Innovation alignment · $proxStr"
            }

            UniversityMatch(
                university = uni,
                matchScore = totalScore,
                matchedDisciplines = matchedDepts,
                matchedExpertise = matchedTech,
                proximityBonus = proximityBonus,
                explanation = explanation
            )
        }.sortedByDescending { it.matchScore }
    }
}
