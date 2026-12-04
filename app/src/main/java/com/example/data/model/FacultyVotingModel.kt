package com.example.data.model

import com.example.data.entity.AiAuditLogEntity

enum class FacultyVoteDecision(val displayName: String, val shortTag: String) {
    APPROVE_FOR_GRANT("Approve for State Innovation Grant", "Grant Approved"),
    APPROVE_FOR_STUDENT_LAB("Approve for Student Capstone / Lab", "Student Lab Ready"),
    REQUEST_FIELD_DATA("Request More Field Verification", "Need Data"),
    DEFER_OR_REJECT("Defer / Not Feasible", "Deferred")
}

enum class VotingSiteStatus(val displayName: String) {
    ACTIVE_VOTING("Live Faculty Voting Active"),
    PAUSED("Voting Session Paused"),
    QUORUM_REACHED("Quorum Reached"),
    VOTING_CONCLUDED("Voting Concluded"),
    FINALIZED_SHORTLIST("Voting Finalized & Shortlisted"),
    GRANT_ALLOCATION_LOCKED("Grant Allocation Locked")
}

data class FacultyVoteRecord(
    val challengeId: String,
    val facultyId: String,
    val facultyName: String,
    val universityName: String,
    val department: String,
    val feasibilityRating: Int, // 1 to 5 stars
    val decision: FacultyVoteDecision,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class FacultyAiAnalysisResult(
    val challengeId: String,
    val technicalFeasibilityScore: Int, // 1-10
    val communityImpactScore: Int, // 1-10
    val studentSuitabilityScore: Int, // 1-10
    val commercialViabilityScore: Int, // 1-10
    val compositeReadinessScore: Int, // 0-100%
    val recommendation: String, // "Strongly Recommend for Seed Funding", etc.
    val recommendedGrantRange: String, // "₹80,000 - ₹1,50,000"
    val recommendedBudgetAmount: Double, // e.g. 120000.0
    val estimatedDurationMonths: Int, // e.g. 4
    val requiredEquipmentAndLabs: List<String>,
    val keyRiskFactors: String,
    val suggestedMilestones: List<String>,
    val votingRubricSummary: String,
    val wasFallbackUsed: Boolean,
    val auditLog: AiAuditLogEntity? = null
)
