package com.example.service

import com.example.data.entity.ChallengeEntity

object DuplicateDetectionEngine {

    data class DuplicateResult(
        val isDuplicateSuspected: Boolean,
        val candidateChallenge: ChallengeEntity?,
        val similarityScore: Double, // 0.0 to 1.0
        val reason: String
    )

    fun checkDuplicate(
        title: String,
        description: String,
        district: String,
        existingChallenges: List<ChallengeEntity>
    ): DuplicateResult {
        val inputTokens = tokenize("$title $description")
        if (inputTokens.isEmpty()) return DuplicateResult(false, null, 0.0, "")

        var bestMatch: ChallengeEntity? = null
        var maxSimilarity = 0.0

        for (ch in existingChallenges) {
            // Stronger check within the same district
            val isSameDistrict = ch.district.equals(district, ignoreCase = true)
            val existingTokens = tokenize("${ch.title} ${ch.description}")
            val jaccard = computeJaccard(inputTokens, existingTokens)

            val districtWeight = if (isSameDistrict) 1.2 else 0.8
            val weightedScore = (jaccard * districtWeight).coerceAtMost(1.0)

            if (weightedScore > maxSimilarity) {
                maxSimilarity = weightedScore
                bestMatch = ch
            }
        }

        return if (maxSimilarity >= 0.40 && bestMatch != null) {
            DuplicateResult(
                isDuplicateSuspected = true,
                candidateChallenge = bestMatch,
                similarityScore = maxSimilarity,
                reason = "Potential match with '${bestMatch.title}' in ${bestMatch.district} (${(maxSimilarity * 100).toInt()}% text similarity)"
            )
        } else {
            DuplicateResult(false, null, maxSimilarity, "")
        }
    }

    private fun tokenize(text: String): Set<String> {
        val stopWords = setOf("the", "a", "an", "in", "on", "at", "to", "for", "of", "and", "is", "are", "with", "this", "that", "district", "village", "jharkhand", "problem", "issue")
        return text.lowercase()
            .split(Regex("[^a-zA-Z0-9]+"))
            .filter { it.length > 2 && it !in stopWords }
            .toSet()
    }

    private fun computeJaccard(setA: Set<String>, setB: Set<String>): Double {
        if (setA.isEmpty() || setB.isEmpty()) return 0.0
        val intersection = setA.intersect(setB).size
        val union = setA.union(setB).size
        return if (union == 0) 0.0 else intersection.toDouble() / union.toDouble()
    }
}
