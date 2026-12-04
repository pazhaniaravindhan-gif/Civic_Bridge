package com.example.data.model

enum class Role(val displayName: String, val description: String) {
    CITIZEN("Citizen Reporter", "Report societal issues and track community progress"),
    STUDENT("Student Innovator", "Join multidisciplinary university project teams"),
    FACULTY_MENTOR("Faculty Mentor", "Guide student teams and validate milestones"),
    UNIVERSITY_HEI("University / HEI Admin", "Manage university department participation and labs"),
    NGO_COMMUNITY("NGO / Community Org", "Field verification and community coordination"),
    CSR_DONOR("CSR / Impact Funder", "Fund projects and track milestone deliverables"),
    INDUSTRY_ADMIN("Industry & CSR Admin", "Manage CSR funding, corporate grants, technology licensing & industry problem statements"),
    GOVT_DEPARTMENT("Government Department", "Validate societal challenges and scale solutions"),
    PLATFORM_ADMIN("Statewide Administrator", "Statewide governance, AI audits, and system configuration")
}

enum class ChallengeCategory(val displayName: String, val code: String) {
    AGRICULTURE("Agriculture & Agritech", "AGRI"),
    WATER("Water & Sanitation", "WATER"),
    HEALTHCARE("Healthcare & Telemedicine", "HEALTH"),
    EDUCATION("Education & Vernacular EdTech", "EDU"),
    ENERGY("Clean & Renewable Energy", "ENERGY"),
    SANITATION("Sanitation & Waste Management", "SAN"),
    RURAL_LIVELIHOODS("Forestry & Tribal Livelihoods", "LIVELIHOOD"),
    ENVIRONMENT("Environment & Climate", "ENV"),
    INFRASTRUCTURE("Rural Infrastructure & Roads", "INFRA"),
    DISASTER_MANAGEMENT("Disaster & Flood Resilience", "DISASTER"),
    SKILL_DEVELOPMENT("Skill Dev & Handicrafts", "SKILL"),
    OTHER("Other", "OTHER")
}

enum class PriorityLevel(val displayName: String, val minScore: Int) {
    LOW("Low Priority", 0),
    MEDIUM("Medium Priority", 35),
    HIGH("High Priority", 65),
    CRITICAL("Critical Emergency", 85)
}

enum class ChallengeStatus(val displayName: String, val stepOrder: Int) {
    REPORTED("Grassroots Reported", 1),
    SUBMITTED("Submitted", 1),
    AI_CLASSIFIED("AI Classified & Scored", 2),
    UNDER_REVIEW("Under Department Review", 2),
    VALIDATED("Validated by Govt", 3),
    ADMIN_VALIDATED("Validated by Dept", 3),
    UNIVERSITY_ASSIGNED("Assigned to University", 4),
    MATCHED_TO_UNIVERSITY("Matched to Universities", 4),
    TEAM_FORMED("Innovation Team Formed", 5),
    SOLUTION_DEVELOPMENT("Multidisciplinary Solution", 5),
    PROTOTYPE("Bench Prototype", 6),
    IN_PROGRESS("Field Solution Active", 6),
    PILOT("Community Pilot Testing", 7),
    PILOT_TESTING("Community Pilot Testing", 7),
    IMPLEMENTED("Implemented in Field", 8),
    IMPACT_VERIFIED("Efficacy Verified & Resolved", 9),
    VERIFIED_RESOLVED("Efficacy Verified & Resolved", 9),
    REJECTED_OR_DUPLICATE("Closed / Duplicate", 10)
}

enum class ProjectStatus(val displayName: String) {
    FORMING_TEAM("Forming Team"),
    IN_PROGRESS("In Progress"),
    ACTIVE_DEVELOPMENT("Active Development"),
    PILOT_DEPLOYED("Pilot Deployed in Field"),
    COMPLETED("Completed & Handed Over"),
    SCALED_STATEWIDE("Scaled Statewide")
}

enum class MilestoneStatus(val displayName: String) {
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    SUBMITTED_FOR_REVIEW("Submitted for Review"),
    APPROVED("Approved"),
    COMPLETED("Completed")
}

enum class NotificationType(val displayName: String) {
    CHALLENGE_SUBMITTED("Problem Submitted"),
    CHALLENGE_VALIDATED("Problem Validated"),
    CHALLENGE_STATUS_UPDATE("Status Update"),
    UNIVERSITY_MATCHED("University Matched"),
    UNIVERSITY_MATCH("University Match"),
    TEAM_INVITATION("Team Invitation"),
    PROJECT_CREATED("Project Created"),
    MILESTONE_DUE("Milestone Deadline"),
    MILESTONE_DEADLINE("Milestone Deadline"),
    VERIFICATION_COMPLETE("Verification Completed"),
    OFFLINE_SYNC_SUCCESS("Offline Sync Complete"),
    GENERAL_ANNOUNCEMENT("State Announcement")
}

enum class VerificationStatus(val displayName: String) {
    UNVERIFIED("Unverified"),
    PENDING("Verification Pending"),
    VERIFIED("Verified"),
    VERIFIED_SUCCESS("Solution Verified in Field"),
    REVISION_REQUESTED("Revision Requested"),
    REJECTED("Rejected")
}

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी")
}
