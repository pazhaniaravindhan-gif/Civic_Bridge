package com.example.data.repository

import android.content.Context
import com.example.data.database.AppDatabase
import com.example.data.entity.AiAuditLogEntity
import com.example.data.entity.ChallengeEntity
import com.example.data.entity.CommentEntity
import com.example.data.entity.MilestoneEntity
import com.example.data.entity.NotificationEntity
import com.example.data.entity.ProjectEntity
import com.example.data.entity.UniversityProfileEntity
import com.example.data.entity.UserEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ChallengeCategory
import com.example.data.model.ChallengeStatus
import com.example.data.model.FacultyAiAnalysisResult
import com.example.data.model.FacultyVoteDecision
import com.example.data.model.FacultyVoteRecord
import com.example.data.model.MilestoneStatus
import com.example.data.model.NotificationType
import com.example.data.model.PriorityLevel
import com.example.data.model.ProjectStatus
import com.example.data.model.Role
import com.example.data.model.VerificationStatus
import com.example.data.model.VotingSiteStatus
import com.example.service.DuplicateDetectionEngine
import com.example.service.GeminiAiService
import com.example.service.PriorityCalculator
import com.example.service.UniversityMatchingEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

class AppRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val challengeDao = db.challengeDao()
    private val universityDao = db.universityDao()
    private val projectDao = db.projectDao()
    private val milestoneDao = db.milestoneDao()
    private val notificationDao = db.notificationDao()
    private val aiAuditLogDao = db.aiAuditLogDao()
    private val commentDao = db.commentDao()
    private val userDao = db.userDao()

    // Active session user
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Offline simulation toggle (for testing offline drafts & reconnect sync)
    private val _isOfflineMode = MutableStateFlow(false)
    val isOfflineMode: StateFlow<Boolean> = _isOfflineMode.asStateFlow()

    // Current app language
    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    // Sync status message
    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    // Faculty Voting & AI Analysis State
    private val _facultyVotes = MutableStateFlow<Map<String, List<FacultyVoteRecord>>>(emptyMap())
    val facultyVotes: StateFlow<Map<String, List<FacultyVoteRecord>>> = _facultyVotes.asStateFlow()

    private val _votingSiteStatus = MutableStateFlow(VotingSiteStatus.ACTIVE_VOTING)
    val votingSiteStatus: StateFlow<VotingSiteStatus> = _votingSiteStatus.asStateFlow()

    private val _facultyAiAnalysisMap = MutableStateFlow<Map<String, FacultyAiAnalysisResult>>(emptyMap())
    val facultyAiAnalysisMap: StateFlow<Map<String, FacultyAiAnalysisResult>> = _facultyAiAnalysisMap.asStateFlow()

    private val _isAnalyzingBatch = MutableStateFlow(false)
    val isAnalyzingBatch: StateFlow<Boolean> = _isAnalyzingBatch.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedDemoDataIfEmpty()
            // Set default demo user: Citizen Sunita Devi
            val defaultUser = userDao.getUserById("usr-cit-001") ?: UserEntity(
                id = "usr-cit-001",
                name = "Sunita Devi",
                email = "sunita.devi@jharkhand.in",
                phone = "9876543210",
                role = Role.CITIZEN,
                district = "Gumla",
                block = "Raidih",
                designation = "Gram Pradhan / Farmer",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            )
            _currentUser.value = defaultUser
        }
    }

    fun setOfflineMode(offline: Boolean) {
        _isOfflineMode.value = offline
        if (!offline) {
            // Auto sync when coming back online
            CoroutineScope(Dispatchers.IO).launch {
                syncOfflineDrafts()
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        val user = _currentUser.value
        if (user != null) {
            CoroutineScope(Dispatchers.IO).launch {
                val updated = user.copy(preferredLanguage = language)
                userDao.update(updated)
                _currentUser.value = updated
            }
        }
    }

    fun switchUserRole(role: Role) {
        CoroutineScope(Dispatchers.IO).launch {
            val user = when (role) {
                Role.CITIZEN -> userDao.getUserById("usr-cit-001")
                Role.UNIVERSITY_HEI, Role.FACULTY_MENTOR -> userDao.getUserById("usr-fac-001")
                Role.STUDENT -> userDao.getUserById("usr-stu-001")
                Role.INDUSTRY_ADMIN, Role.CSR_DONOR -> userDao.getUserById("usr-ind-001") ?: UserEntity(
                    id = "usr-ind-001",
                    name = "Vikram Singhania",
                    email = "vikram.singhania@tatasteel.com",
                    phone = "9876543214",
                    role = Role.INDUSTRY_ADMIN,
                    organizationName = "Tata Steel CSR & Sustainability Foundation, Jamshedpur",
                    district = "East Singhbhum",
                    designation = "VP & Head of CSR & Industrial Innovation",
                    verificationStatus = VerificationStatus.VERIFIED,
                    isDemoData = true
                )
                Role.PLATFORM_ADMIN, Role.GOVT_DEPARTMENT -> userDao.getUserById("usr-adm-001")
                else -> userDao.getUserById("usr-cit-001")
            }
            _currentUser.value = user
        }
    }

    // --- Challenge Observables & Actions ---
    val allChallenges: Flow<List<ChallengeEntity>> = challengeDao.getAllActiveChallenges()
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()
    val offlineDrafts: Flow<List<ChallengeEntity>> = challengeDao.getOfflineDraftsFlow()
    val pendingModerationChallenges: Flow<List<ChallengeEntity>> = challengeDao.getPendingModerationFlow()
    val totalChallengesCount: Flow<Int> = challengeDao.getTotalChallengesCount()
    val offlineDraftsCount: Flow<Int> = challengeDao.getOfflineDraftsCount()
    val solvedChallengesCount: Flow<Int> = challengeDao.getSolvedChallengesCount()

    fun getChallengeById(id: String): Flow<ChallengeEntity?> = challengeDao.getChallengeByIdFlow(id)
    fun getMyChallenges(citizenId: String): Flow<List<ChallengeEntity>> = challengeDao.getMyChallengesFlow(citizenId)
    fun getComments(challengeId: String): Flow<List<CommentEntity>> = commentDao.getCommentsForChallenge(challengeId)

    suspend fun generateNextChallengeId(category: ChallengeCategory): String = withContext(Dispatchers.IO) {
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val existing = challengeDao.getAllActiveChallengesList().size + challengeDao.getOfflineDrafts().size + 1
        val seqStr = String.format("%06d", existing + 100)
        "JH-${category.code}-$year-$seqStr"
    }

    suspend fun checkDuplicate(title: String, description: String, district: String): DuplicateDetectionEngine.DuplicateResult {
        return withContext(Dispatchers.IO) {
            val existing = challengeDao.getAllActiveChallengesList()
            DuplicateDetectionEngine.checkDuplicate(title, description, district, existing)
        }
    }

    suspend fun submitOrSaveChallenge(
        title: String,
        description: String,
        category: ChallengeCategory,
        district: String,
        blockOrVillage: String,
        landmark: String,
        peopleAffected: Int,
        severity: PriorityLevel,
        urgency: PriorityLevel,
        spread: String,
        photoUris: String,
        isDraftOnly: Boolean
    ): ChallengeEntity = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: throw IllegalStateException("User not logged in")
        val challengeId = generateNextChallengeId(category)

        // Calculate deterministic priority
        val priorityResult = PriorityCalculator.calculate(
            peopleAffected = peopleAffected,
            severity = severity,
            urgency = urgency,
            spread = spread
        )

        val isOffline = _isOfflineMode.value || isDraftOnly

        val baseEntity = ChallengeEntity(
            id = challengeId,
            title = title,
            description = description,
            category = category,
            district = district,
            blockOrVillage = blockOrVillage,
            landmark = landmark,
            peopleAffected = peopleAffected,
            severity = severity,
            urgency = urgency,
            spread = spread,
            priorityScore = priorityResult.totalScore,
            calculatedPriority = priorityResult.level,
            formulaVersion = priorityResult.formulaVersion,
            status = ChallengeStatus.REPORTED,
            citizenId = user.id,
            citizenName = user.name,
            citizenPhone = user.phone,
            isOfflineDraft = isOffline,
            isSynced = !isOffline,
            photoUris = photoUris,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        if (isOffline) {
            challengeDao.insert(baseEntity)
            notificationDao.insert(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = user.id,
                    title = "Challenge Saved Offline",
                    message = "Problem '$title' saved as draft. It will automatically upload when network reconnects.",
                    type = NotificationType.CHALLENGE_SUBMITTED,
                    relatedChallengeId = challengeId
                )
            )
            return@withContext baseEntity
        }

        // Online Submission: Run AI processing
        val aiResult = GeminiAiService.processChallenge(title, description, category, district)
        aiAuditLogDao.insert(aiResult.auditLog.copy(challengeId = challengeId))

        val completeEntity = baseEntity.copy(
            category = aiResult.category,
            aiSummary = aiResult.summary,
            sdgTags = aiResult.sdgTags,
            requiredDisciplines = aiResult.requiredDisciplines,
            requiredTechnologies = aiResult.requiredTechnologies,
            aiSuggestions = aiResult.suggestions,
            isAiClassified = true,
            needsManualClassification = aiResult.confidence < 0.60
        )

        challengeDao.insert(completeEntity)

        // Add confirmation notification
        notificationDao.insert(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                title = "Problem Submitted Successfully",
                message = "Your problem '$title' has been registered with ID $challengeId and prioritized as ${priorityResult.level.displayName}.",
                type = NotificationType.CHALLENGE_SUBMITTED,
                relatedChallengeId = challengeId
            )
        )

        // Notify Admin & matching universities
        notificationDao.insert(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = "ALL",
                title = "New Grassroots Challenge: ${completeEntity.title}",
                message = "District $district reported a high priority ${completeEntity.category.displayName} problem affecting $peopleAffected citizens.",
                type = NotificationType.CHALLENGE_SUBMITTED,
                relatedChallengeId = challengeId
            )
        )

        completeEntity
    }

    suspend fun syncOfflineDrafts(): Int = withContext(Dispatchers.IO) {
        val drafts = challengeDao.getOfflineDrafts()
        if (drafts.isEmpty()) {
            _syncMessage.value = "All challenges are up to date."
            return@withContext 0
        }

        var syncedCount = 0
        for (draft in drafts) {
            val aiResult = GeminiAiService.processChallenge(
                title = draft.title,
                description = draft.description,
                selectedCategory = draft.category,
                district = draft.district
            )
            aiAuditLogDao.insert(aiResult.auditLog.copy(challengeId = draft.id))

            val syncedEntity = draft.copy(
                category = aiResult.category,
                aiSummary = aiResult.summary,
                sdgTags = aiResult.sdgTags,
                requiredDisciplines = aiResult.requiredDisciplines,
                requiredTechnologies = aiResult.requiredTechnologies,
                aiSuggestions = aiResult.suggestions,
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                updatedAt = System.currentTimeMillis()
            )
            challengeDao.insert(syncedEntity)
            syncedCount++
        }

        _syncMessage.value = "Successfully synced $syncedCount offline draft(s) to Civic Bridge cloud."
        syncedCount
    }

    suspend fun addComment(challengeId: String, text: String) = withContext(Dispatchers.IO) {
        val user = _currentUser.value ?: return@withContext
        val comment = CommentEntity(
            id = UUID.randomUUID().toString(),
            challengeId = challengeId,
            authorId = user.id,
            authorName = user.name,
            authorRole = user.role,
            authorOrg = user.organizationName.ifEmpty { user.district },
            text = text,
            timestamp = System.currentTimeMillis()
        )
        commentDao.insert(comment)
    }

    suspend fun toggleUpvote(challengeId: String) = withContext(Dispatchers.IO) {
        val challenge = challengeDao.getChallengeById(challengeId) ?: return@withContext
        val updated = challenge.copy(upvotesCount = challenge.upvotesCount + 1)
        challengeDao.update(updated)
    }

    suspend fun validateChallenge(challengeId: String, approved: Boolean, assignedUniId: String = "") = withContext(Dispatchers.IO) {
        val challenge = challengeDao.getChallengeById(challengeId) ?: return@withContext
        val uni = if (assignedUniId.isNotEmpty()) universityDao.getUniversityById(assignedUniId) else null

        val updated = challenge.copy(
            status = if (approved) {
                if (uni != null) ChallengeStatus.UNIVERSITY_ASSIGNED else ChallengeStatus.VALIDATED
            } else ChallengeStatus.UNDER_REVIEW,
            assignedUniversityId = uni?.id ?: challenge.assignedUniversityId,
            assignedUniversityName = uni?.name ?: challenge.assignedUniversityName,
            updatedAt = System.currentTimeMillis()
        )
        challengeDao.update(updated)

        notificationDao.insert(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = challenge.citizenId,
                title = "Challenge Status Updated",
                message = "Your problem '${challenge.title}' has been validated by District Administration.",
                type = NotificationType.CHALLENGE_VALIDATED,
                relatedChallengeId = challengeId
            )
        )
    }

    // --- University & Matching ---
    val allUniversities: Flow<List<UniversityProfileEntity>> = universityDao.getAllUniversities()

    suspend fun getMatchingUniversities(challenge: ChallengeEntity): List<UniversityMatchingEngine.UniversityMatch> = withContext(Dispatchers.IO) {
        val universities = universityDao.getAllUniversitiesList()
        UniversityMatchingEngine.calculateMatch(
            challengeCategory = challenge.category,
            requiredDisciplines = challenge.requiredDisciplines,
            requiredTechnologies = challenge.requiredTechnologies,
            district = challenge.district,
            universities = universities
        )
    }

    // --- Project & Team Management ---
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()
    val activeProjectsCount: Flow<Int> = projectDao.getActiveProjectsCount()
    val totalBeneficiaries: Flow<Int?> = projectDao.getTotalBeneficiaries()

    fun getProjectById(id: String): Flow<ProjectEntity?> = projectDao.getProjectByIdFlow(id)
    fun getProjectsForUniversity(uniId: String): Flow<List<ProjectEntity>> = projectDao.getProjectsByUniversity(uniId)
    fun getMilestonesForProject(projectId: String): Flow<List<MilestoneEntity>> = milestoneDao.getMilestonesForProject(projectId)

    suspend fun acceptChallengeAndCreateProject(
        challengeId: String,
        universityId: String,
        projectTitle: String,
        facultyMentor: String,
        studentLead: String,
        teamMembers: String
    ): ProjectEntity = withContext(Dispatchers.IO) {
        val challenge = challengeDao.getChallengeById(challengeId) ?: throw IllegalArgumentException("Challenge not found")
        val university = universityDao.getUniversityById(universityId) ?: throw IllegalArgumentException("University not found")

        val projectId = "PRJ-2026-${String.format("%03d", (projectDao.getAllProjects().firstOrNull()?.size ?: 0) + 1)}"

        val project = ProjectEntity(
            id = projectId,
            challengeId = challengeId,
            challengeTitle = challenge.title,
            challengeCategory = challenge.category,
            universityId = university.id,
            universityName = university.name,
            title = projectTitle,
            summary = "Interdisciplinary innovation project by ${university.name} addressing '${challenge.title}' in ${challenge.district}.",
            status = ProjectStatus.IN_PROGRESS,
            facultyMentorName = facultyMentor,
            studentLeadName = studentLead,
            teamMembers = teamMembers,
            teamMembersCount = teamMembers.split(",").size.coerceAtLeast(3),
            progressPercentage = 15,
            repoOrDocUrl = "https://github.com/jharkhand-innovates/solution-$projectId",
            directBeneficiaries = challenge.peopleAffected,
            impactSummary = "Targeting ${challenge.peopleAffected} citizens in ${challenge.district} district.",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        projectDao.insert(project)

        // Seed standard 5 lifecycle milestones
        val milestones = listOf(
            MilestoneEntity(
                id = "${projectId}-M1",
                projectId = projectId,
                title = "Field Survey & Root Cause Analysis",
                description = "Visit village ground zero in ${challenge.district}, interview community elders, collect water/crop samples.",
                orderIndex = 1,
                targetDays = 10,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis()
            ),
            MilestoneEntity(
                id = "${projectId}-M2",
                projectId = projectId,
                title = "Prototype Design & Lab Bench Testing",
                description = "Construct working prototype adhering to low-cost rural design criteria.",
                orderIndex = 2,
                targetDays = 25,
                status = MilestoneStatus.IN_PROGRESS
            ),
            MilestoneEntity(
                id = "${projectId}-M3",
                projectId = projectId,
                title = "Community Pilot Demonstration",
                description = "Install prototype in Gram Panchayat, run 14-day field test with local SHG / farmer groups.",
                orderIndex = 3,
                targetDays = 45,
                status = MilestoneStatus.NOT_STARTED
            ),
            MilestoneEntity(
                id = "${projectId}-M4",
                projectId = projectId,
                title = "Efficacy Verification & Tech Transfer",
                description = "Analyze performance metrics and submit validation report to District Administration.",
                orderIndex = 4,
                targetDays = 65,
                status = MilestoneStatus.NOT_STARTED
            ),
            MilestoneEntity(
                id = "${projectId}-M5",
                projectId = projectId,
                title = "Statewide Scaling & Impact Sign-off",
                description = "Handover to Panchayati Raj / Dept for statewide replication.",
                orderIndex = 5,
                targetDays = 90,
                status = MilestoneStatus.NOT_STARTED
            )
        )
        milestoneDao.insertAll(milestones)

        // Update challenge status
        val updatedChallenge = challenge.copy(
            status = ChallengeStatus.SOLUTION_DEVELOPMENT,
            assignedUniversityId = university.id,
            assignedUniversityName = university.name,
            assignedProjectId = projectId,
            updatedAt = System.currentTimeMillis()
        )
        challengeDao.update(updatedChallenge)

        // Update university stats
        universityDao.update(university.copy(activeProjectsCount = university.activeProjectsCount + 1))

        // Notify Citizen
        notificationDao.insert(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = challenge.citizenId,
                title = "University Team Assigned!",
                message = "${university.name} has taken up your problem '${challenge.title}'. Faculty Mentor: $facultyMentor.",
                type = NotificationType.PROJECT_CREATED,
                relatedChallengeId = challengeId,
                relatedProjectId = projectId
            )
        )

        project
    }

    suspend fun updateMilestoneStatus(
        milestoneId: String,
        newStatus: MilestoneStatus,
        notes: String = ""
    ) = withContext(Dispatchers.IO) {
        val milestone = milestoneDao.getMilestoneById(milestoneId) ?: return@withContext
        val updated = milestone.copy(
            status = newStatus,
            verificationNotes = notes.ifEmpty { milestone.verificationNotes },
            completedAt = if (newStatus == MilestoneStatus.COMPLETED || newStatus == MilestoneStatus.APPROVED) System.currentTimeMillis() else milestone.completedAt
        )
        milestoneDao.update(updated)

        // Recompute project progress
        val allMilestones = milestoneDao.getMilestonesListForProject(milestone.projectId)
        val completedCount = allMilestones.count { it.status == MilestoneStatus.COMPLETED || it.status == MilestoneStatus.APPROVED }
        val newProgress = ((completedCount.toDouble() / allMilestones.size.coerceAtLeast(1)) * 100).toInt()

        val project = projectDao.getProjectById(milestone.projectId)
        if (project != null) {
            val isAllDone = completedCount == allMilestones.size
            val updatedProject = project.copy(
                progressPercentage = newProgress,
                status = if (isAllDone) ProjectStatus.COMPLETED else ProjectStatus.IN_PROGRESS,
                updatedAt = System.currentTimeMillis()
            )
            projectDao.update(updatedProject)

            if (isAllDone) {
                // Update challenge status to IMPACT_VERIFIED
                val challenge = challengeDao.getChallengeById(project.challengeId)
                if (challenge != null) {
                    challengeDao.update(challenge.copy(status = ChallengeStatus.IMPACT_VERIFIED))
                }
            }
        }
    }

    // --- Faculty Spending & Budget Engine ---
    suspend fun setFacultyBudgetForChallenge(
        challengeId: String,
        spendingAmount: Double,
        breakdownText: String,
        facultyName: String
    ) = withContext(Dispatchers.IO) {
        val challenge = challengeDao.getChallengeById(challengeId) ?: return@withContext
        val updated = challenge.copy(
            estimatedBudget = spendingAmount,
            budgetBreakdown = breakdownText,
            isBudgetApproved = false,
            budgetEstimatedByFaculty = facultyName,
            budgetCalculatedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        challengeDao.update(updated)

        // If there is an associated project, update its allocated budget as well
        val project = projectDao.getProjectByChallengeId(challengeId)
        if (project != null) {
            projectDao.update(
                project.copy(
                    budgetAllocated = spendingAmount,
                    budgetBreakdown = breakdownText,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }

        // Add an AI / Governance Audit Log
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = challengeId,
                action = "FACULTY_BUDGET_CALCULATION",
                modelName = "Faculty Expenditure Engine",
                latencyMs = 38L,
                wasFallbackUsed = false,
                inputSummary = "Faculty budget calculated by $facultyName",
                outputSummary = "Set total spending: ₹${"%,.2f".format(spendingAmount)} | $breakdownText"
            )
        )
    }

    suspend fun updateProjectSpending(
        projectId: String,
        additionalSpent: Double,
        spendCategory: String = "Research & Prototyping"
    ) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectById(projectId) ?: return@withContext
        val updated = project.copy(
            budgetSpent = project.budgetSpent + additionalSpent,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.update(updated)
    }

    // --- Industry & CSR Sponsorship Engine ---
    suspend fun sponsorProjectWithCsrGrant(
        projectId: String,
        grantAmount: Double,
        donorName: String,
        notes: String = ""
    ) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectById(projectId) ?: return@withContext
        val updated = project.copy(
            budgetAllocated = project.budgetAllocated + grantAmount,
            fundingSource = "$donorName (CSR Grant)",
            budgetBreakdown = if (notes.isNotEmpty()) "${project.budgetBreakdown}\n• Industry CSR Grant: ₹${"%,.0f".format(grantAmount)} ($notes)" else project.budgetBreakdown,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.update(updated)

        // Log AI & Governance Audit Log
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = project.challengeId,
                action = "INDUSTRY_CSR_GRANT_ALLOCATION",
                modelName = "CSR Disbursal Gateway",
                latencyMs = 45L,
                wasFallbackUsed = false,
                inputSummary = "Corporate CSR sponsorship by $donorName for $projectId",
                outputSummary = "Awarded ₹${"%,.0f".format(grantAmount)} | Notes: $notes"
            )
        )

        // Broadcast notification
        notificationDao.insert(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = "ALL",
                title = "🎉 CSR Grant Awarded: ₹${"%,.0f".format(grantAmount)}",
                message = "$donorName has sponsored University Project '${project.title}' with a grant of ₹${"%,.0f".format(grantAmount)}.",
                type = NotificationType.GENERAL_ANNOUNCEMENT,
                relatedProjectId = projectId
            )
        )
    }

    suspend fun submitIndustryProblem(
        title: String,
        description: String,
        category: ChallengeCategory,
        district: String,
        bountyAmount: Double,
        companyName: String
    ): String = withContext(Dispatchers.IO) {
        val id = generateNextChallengeId(category)
        val challenge = ChallengeEntity(
            id = id,
            title = "[Industry Challenge] $title",
            description = "$description\n\n[Corporate Sponsor: $companyName | Innovation Grant / Bounty: ₹${"%,.0f".format(bountyAmount)}]",
            category = category,
            district = district,
            blockOrVillage = "Industrial Zone / Cluster",
            landmark = "$companyName Industrial R&D Division",
            peopleAffected = 5000,
            severity = PriorityLevel.HIGH,
            urgency = PriorityLevel.HIGH,
            spread = "State Level",
            priorityScore = 82,
            calculatedPriority = PriorityLevel.HIGH,
            status = ChallengeStatus.VALIDATED,
            citizenId = "usr-ind-001",
            citizenName = "Vikram Singhania ($companyName)",
            citizenPhone = "9876543214",
            sdgTags = "SDG 9: Industry, Innovation & Infrastructure, SDG 12: Responsible Consumption",
            requiredDisciplines = "Mechanical, Metallurgy, Electrical, CS & AI",
            requiredTechnologies = "Smart Sensors, Industrial Automation, Clean Tech",
            aiSummary = "Industry R&D challenge issued by $companyName with ₹${"%,.0f".format(bountyAmount)} corporate innovation grant.",
            aiSuggestions = "• Multi-college student capstone & faculty laboratory research.\n• Prototype trial in $companyName pilot facility.\n• Fast-track IP commercialization agreement.",
            isAiClassified = true,
            isOfflineDraft = false,
            isSynced = true,
            createdAt = System.currentTimeMillis()
        )
        challengeDao.insert(challenge)
        id
    }

    // --- Faculty AI Analyzer & Voting Site Operations ---
    suspend fun runFacultyAiAnalysis(challenge: ChallengeEntity): FacultyAiAnalysisResult = withContext(Dispatchers.IO) {
        val result = GeminiAiService.analyzeForFacultyVoting(challenge)
        
        // Cache result
        val currentMap = _facultyAiAnalysisMap.value.toMutableMap()
        currentMap[challenge.id] = result
        _facultyAiAnalysisMap.value = currentMap

        // Log AI Audit entry
        result.auditLog?.let { log -> aiAuditLogDao.insert(log) }

        result
    }

    suspend fun runBatchFacultyAiAnalysis(challenges: List<ChallengeEntity>) = withContext(Dispatchers.IO) {
        _isAnalyzingBatch.value = true
        try {
            val resultMap = _facultyAiAnalysisMap.value.toMutableMap()
            challenges.forEach { ch ->
                val res = GeminiAiService.analyzeForFacultyVoting(ch)
                resultMap[ch.id] = res
                res.auditLog?.let { log -> aiAuditLogDao.insert(log) }
            }
            _facultyAiAnalysisMap.value = resultMap
        } finally {
            _isAnalyzingBatch.value = false
        }
    }

    fun setVotingSiteStatus(status: VotingSiteStatus) {
        _votingSiteStatus.value = status
    }

    suspend fun submitFacultyVote(
        challengeId: String,
        facultyName: String,
        universityName: String,
        department: String,
        rating: Int,
        decision: FacultyVoteDecision,
        comment: String
    ) = withContext(Dispatchers.IO) {
        val user = _currentUser.value
        val facultyId = user?.id ?: "usr-fac-001"
        val vote = FacultyVoteRecord(
            challengeId = challengeId,
            facultyId = facultyId,
            facultyName = facultyName,
            universityName = universityName,
            department = department,
            feasibilityRating = rating,
            decision = decision,
            comment = comment,
            timestamp = System.currentTimeMillis()
        )

        val currentMap = _facultyVotes.value.toMutableMap()
        val list = currentMap[challengeId]?.toMutableList() ?: mutableListOf()
        // Replace existing vote by same faculty or add new
        list.removeAll { it.facultyId == facultyId }
        list.add(vote)
        currentMap[challengeId] = list
        _facultyVotes.value = currentMap

        // Record audit
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = challengeId,
                action = "FACULTY_VOTE_CAST",
                modelName = "Faculty Academic Panel",
                latencyMs = 12L,
                wasFallbackUsed = false,
                inputSummary = "Vote by $facultyName ($universityName - $department)",
                outputSummary = "Decision: ${decision.name}, Rating: $rating/5, Note: $comment"
            )
        )
    }

    // --- Notifications ---
    fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> = notificationDao.getAllForUser(userId)
    fun getUnreadNotificationsCount(userId: String): Flow<Int> = notificationDao.getUnreadCount(userId)
    suspend fun markAllNotificationsAsRead(userId: String) = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead(userId)
    }

    // --- AI Audit Logs ---
    val allAiLogs: Flow<List<AiAuditLogEntity>> = aiAuditLogDao.getAllLogs()

    // --- DPDP Act Compliance (Section 28) ---
    suspend fun exportUserDataJson(userId: String): String = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext "{}"
        val myChallenges = challengeDao.getMyChallengesFlow(userId).firstOrNull() ?: emptyList()
        """
        {
          "dpdp_compliance_notice": "Civic Bridge DPDP Act 2023 Compliant Data Export",
          "export_timestamp": ${System.currentTimeMillis()},
          "user_profile": {
             "id": "${user.id}",
             "name": "${user.name}",
             "email": "${user.email}",
             "phone": "${user.phone}",
             "role": "${user.role.name}",
             "district": "${user.district}",
             "consent_given_at": ${user.consentGivenAt}
          },
          "submitted_challenges_count": ${myChallenges.size},
          "challenges": [
             ${myChallenges.joinToString(",") { "{\"id\": \"${it.id}\", \"title\": \"${it.title}\", \"status\": \"${it.status.name}\"}" }}
          ]
        }
        """.trimIndent()
    }

    suspend fun deleteUserAccountAndErasePii(userId: String) = withContext(Dispatchers.IO) {
        // Hard delete / anonymize user per DPDP requirement
        val user = userDao.getUserById(userId) ?: return@withContext
        userDao.deleteUserById(userId)
        _currentUser.value = null
    }

    // --- Master Platform Admin Operations ---
    suspend fun adminUpdateChallengeStatus(challengeId: String, status: ChallengeStatus) = withContext(Dispatchers.IO) {
        val ch = challengeDao.getChallengeById(challengeId) ?: return@withContext
        val updated = ch.copy(status = status, updatedAt = System.currentTimeMillis())
        challengeDao.update(updated)
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = challengeId,
                action = "ADMIN_STATUS_UPDATE",
                modelName = "Platform Governance Console",
                latencyMs = 15L,
                wasFallbackUsed = false,
                inputSummary = "Admin updated status of challenge: ${ch.title}",
                outputSummary = "New Status: ${status.name}"
            )
        )
    }

    suspend fun adminUpdateChallengePriorityAndBudget(
        challengeId: String,
        priorityScore: Int,
        estimatedBudget: Double
    ) = withContext(Dispatchers.IO) {
        val ch = challengeDao.getChallengeById(challengeId) ?: return@withContext
        val updated = ch.copy(
            priorityScore = priorityScore,
            estimatedBudget = estimatedBudget,
            updatedAt = System.currentTimeMillis()
        )
        challengeDao.update(updated)
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = challengeId,
                action = "ADMIN_OVERRIDE_PRIORITY_BUDGET",
                modelName = "Platform Governance Console",
                latencyMs = 12L,
                wasFallbackUsed = false,
                inputSummary = "Admin adjusted priority to $priorityScore, budget to ₹$estimatedBudget",
                outputSummary = "Updated challenge: ${ch.title}"
            )
        )
    }

    suspend fun adminDeleteChallenge(challengeId: String) = withContext(Dispatchers.IO) {
        val ch = challengeDao.getChallengeById(challengeId) ?: return@withContext
        challengeDao.delete(ch)
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = challengeId,
                action = "ADMIN_CHALLENGE_DELETE",
                modelName = "Platform Governance Console",
                latencyMs = 10L,
                wasFallbackUsed = false,
                inputSummary = "Deleted challenge: ${ch.title} ($challengeId)",
                outputSummary = "Challenge removed from database"
            )
        )
    }

    suspend fun adminDisburseGrant(projectId: String, additionalGrant: Double) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectById(projectId) ?: return@withContext
        val updated = project.copy(
            budgetAllocated = project.budgetAllocated + additionalGrant,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.update(updated)
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = project.challengeId,
                action = "ADMIN_GRANT_DISBURSEMENT",
                modelName = "Jharkhand State Grant Fund",
                latencyMs = 25L,
                wasFallbackUsed = false,
                inputSummary = "Admin disbursed ₹${"%,.0f".format(additionalGrant)} to Project: ${project.title}",
                outputSummary = "Total Sanctioned Grant now: ₹${"%,.0f".format(updated.budgetAllocated)}"
            )
        )
    }

    suspend fun adminUpdateProjectStatus(projectId: String, status: ProjectStatus) = withContext(Dispatchers.IO) {
        val project = projectDao.getProjectById(projectId) ?: return@withContext
        val updated = project.copy(
            status = status,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.update(updated)
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = project.challengeId,
                action = "ADMIN_PROJECT_STATUS_UPDATE",
                modelName = "Platform Governance Console",
                latencyMs = 14L,
                wasFallbackUsed = false,
                inputSummary = "Admin updated project status: ${project.title}",
                outputSummary = "New Status: ${status.name}"
            )
        )
    }

    suspend fun adminSetUserVerification(userId: String, status: VerificationStatus) = withContext(Dispatchers.IO) {
        val user = userDao.getUserById(userId) ?: return@withContext
        val updated = user.copy(verificationStatus = status)
        userDao.update(updated)
        if (_currentUser.value?.id == userId) {
            _currentUser.value = updated
        }
    }

    suspend fun exportFullPlatformDataJson(): String = withContext(Dispatchers.IO) {
        val challenges = challengeDao.getAllActiveChallengesList()
        val projects = projectDao.getAllProjects().firstOrNull() ?: emptyList()
        val universities = universityDao.getAllUniversities().firstOrNull() ?: emptyList()
        val users = userDao.getAllUsers().firstOrNull() ?: emptyList()
        val aiLogs = aiAuditLogDao.getAllLogs().firstOrNull() ?: emptyList()

        """
        {
          "platform": "Civic Bridge - State Governance Master Export",
          "export_timestamp": ${System.currentTimeMillis()},
          "metrics": {
            "total_users": ${users.size},
            "total_challenges": ${challenges.size},
            "total_projects": ${projects.size},
            "total_universities": ${universities.size},
            "total_ai_audit_logs": ${aiLogs.size}
          },
          "challenges": [
            ${challenges.joinToString(",\n            ") { 
                "{\"id\": \"${it.id}\", \"title\": \"${it.title.replace("\"", "\\\"")}\", \"district\": \"${it.district}\", \"category\": \"${it.category.name}\", \"status\": \"${it.status.name}\", \"priority_score\": ${it.priorityScore}, \"budget\": ${it.estimatedBudget}}" 
            }}
          ],
          "projects": [
            ${projects.joinToString(",\n            ") { 
                "{\"id\": \"${it.id}\", \"title\": \"${it.title.replace("\"", "\\\"")}\", \"university\": \"${it.universityName.replace("\"", "\\\"")}\", \"status\": \"${it.status.name}\", \"budget_allocated\": ${it.budgetAllocated}, \"budget_spent\": ${it.budgetSpent}}" 
            }}
          ],
          "universities": [
            ${universities.joinToString(",\n            ") {
                "{\"id\": \"${it.id}\", \"name\": \"${it.name.replace("\"", "\\\"")}\", \"district\": \"${it.district}\", \"active_projects\": ${it.activeProjectsCount}}"
            }}
          ],
          "users": [
            ${users.joinToString(",\n            ") {
                "{\"id\": \"${it.id}\", \"name\": \"${it.name.replace("\"", "\\\"")}\", \"role\": \"${it.role.name}\", \"district\": \"${it.district}\", \"verified\": \"${it.verificationStatus.name}\"}"
            }}
          ]
        }
        """.trimIndent()
    }

    // --- Seed Demo Data (Section 32) ---
    private suspend fun seedDemoDataIfEmpty() = withContext(Dispatchers.IO) {
        val existing = challengeDao.getAllActiveChallengesList()
        if (existing.isNotEmpty()) return@withContext

        // 1. Seed Users
        val users = listOf(
            UserEntity(
                id = "usr-cit-001",
                name = "Sunita Devi",
                email = "sunita.devi@jharkhand.in",
                phone = "9876543210",
                role = Role.CITIZEN,
                district = "Gumla",
                block = "Raidih",
                designation = "Gram Pradhan / Farmer",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            ),
            UserEntity(
                id = "usr-fac-001",
                name = "Dr. Alok Verma",
                email = "alok.verma@bitmesra.ac.in",
                phone = "9876543211",
                role = Role.FACULTY_MENTOR,
                organizationName = "Birla Institute of Technology (BIT) Mesra",
                district = "Ranchi",
                designation = "Associate Professor, CSE & IoT Labs",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            ),
            UserEntity(
                id = "usr-stu-001",
                name = "Anjali Kumari",
                email = "anjali.k@bau.ac.in",
                phone = "9876543212",
                role = Role.STUDENT,
                organizationName = "Birsa Agricultural University",
                district = "Ranchi",
                designation = "Lead Student Innovator, Agri-Tech",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            ),
            UserEntity(
                id = "usr-adm-001",
                name = "Rameshwar Prasad, IAS",
                email = "dc.ranchi@jharkhand.gov.in",
                phone = "9876543213",
                role = Role.PLATFORM_ADMIN,
                organizationName = "Dept of Information Technology & e-Governance, Govt of Jharkhand",
                district = "Ranchi",
                designation = "State Innovation Director",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            ),
            UserEntity(
                id = "usr-ind-001",
                name = "Vikram Singhania",
                email = "vikram.singhania@tatasteel.com",
                phone = "9876543214",
                role = Role.INDUSTRY_ADMIN,
                organizationName = "Tata Steel CSR & Sustainability Foundation, Jamshedpur",
                district = "East Singhbhum",
                designation = "VP & Head of CSR & Industrial Innovation",
                verificationStatus = VerificationStatus.VERIFIED,
                isDemoData = true
            )
        )
        userDao.insertAll(users)

        // 2. Seed Universities
        val universities = listOf(
            UniversityProfileEntity(
                id = "uni-bitm-001",
                name = "Birla Institute of Technology, Mesra",
                code = "BITM",
                district = "Ranchi",
                address = "Mesra, Ranchi, Jharkhand 835215",
                departments = "Computer Science, Bio-Engineering, Remote Sensing, Mechanical Engineering",
                keyExpertise = "IoT Sensors, AI Computer Vision, Drones, Solar Microgrids, Water Purification",
                activeProjectsCount = 4,
                completedSolutionsCount = 8,
                totalStudentsCount = 4500,
                totalFacultyCount = 280,
                contactEmail = "innovate@bitmesra.ac.in",
                websiteUrl = "https://www.bitmesra.ac.in",
                isDemoData = true
            ),
            UniversityProfileEntity(
                id = "uni-bau-002",
                name = "Birsa Agricultural University",
                code = "BAU",
                district = "Ranchi",
                address = "Kanke, Ranchi, Jharkhand 834006",
                departments = "Agronomy, Plant Pathology, Soil Science, Agricultural Engineering, Forestry",
                keyExpertise = "Crop Disease AI Diagnosis, Organic Pesticides, Rainwater Harvesting, Tribal Agro-Forestry",
                activeProjectsCount = 6,
                completedSolutionsCount = 11,
                totalStudentsCount = 2200,
                totalFacultyCount = 190,
                contactEmail = "research@bau.ac.in",
                websiteUrl = "https://www.bauranchi.org",
                isDemoData = true
            ),
            UniversityProfileEntity(
                id = "uni-iitism-003",
                name = "Indian Institute of Technology (ISM) Dhanbad",
                code = "IITISM",
                district = "Dhanbad",
                address = "Sardar Patel Nagar, Dhanbad, Jharkhand 826004",
                departments = "Mining Engineering, Environmental Science, Electronics, Civil Engineering",
                keyExpertise = "Heavy Metal Water Treatment, Mine Slag Reclamation, Geological Sensors, Clean Air",
                activeProjectsCount = 5,
                completedSolutionsCount = 7,
                totalStudentsCount = 5800,
                totalFacultyCount = 350,
                contactEmail = "innovation@iitism.ac.in",
                websiteUrl = "https://www.iitism.ac.in",
                isDemoData = true
            ),
            UniversityProfileEntity(
                id = "uni-nitjsr-004",
                name = "National Institute of Technology, Jamshedpur",
                code = "NITJSR",
                district = "East Singhbhum",
                address = "Adityapur, Jamshedpur, Jharkhand 831014",
                departments = "Mechanical Engineering, Metallurgy, Electrical Engineering, Product Design",
                keyExpertise = "Low-cost Rural Machinery, Lac/Tussar Processing, Battery Storage, Off-grid Inverters",
                activeProjectsCount = 3,
                completedSolutionsCount = 5,
                totalStudentsCount = 3800,
                totalFacultyCount = 220,
                contactEmail = "tto@nitjsr.ac.in",
                websiteUrl = "https://www.nitjsr.ac.in",
                isDemoData = true
            ),
            UniversityProfileEntity(
                id = "uni-kolhan-005",
                name = "Kolhan University",
                code = "KOLHAN",
                district = "West Singhbhum",
                address = "Chaibasa, West Singhbhum, Jharkhand 833202",
                departments = "Tribal Studies, Rural Economics, Botany, Chemistry",
                keyExpertise = "Medicinal Plant Extraction, Indigenous Knowledge Systems, Grassroots Community Organization",
                activeProjectsCount = 2,
                completedSolutionsCount = 3,
                totalStudentsCount = 3100,
                totalFacultyCount = 140,
                contactEmail = "innovation@kolhanuniversity.ac.in",
                websiteUrl = "https://www.kolhanuniversity.ac.in",
                isDemoData = true
            )
        )
        universityDao.insertAll(universities)

        // 3. Seed Realistic Jharkhand Challenges (Section 32)
        val challenges = listOf(
            ChallengeEntity(
                id = "JH-AGR-2026-000101",
                title = "Gumla Rice Blast Disease & Rapid Crop Browning",
                description = "Over 400 hectares of upland paddy crop across Raidih block showing sudden leaf lesions, neck rot, and rapid wilting. Local tribal farmers cannot afford commercial fungicides and lack accurate diagnostic advisory.",
                category = ChallengeCategory.AGRICULTURE,
                district = "Gumla",
                blockOrVillage = "Raidih - Nawadih Panchayat",
                landmark = "Near Sankh River Uplands",
                peopleAffected = 1200,
                severity = PriorityLevel.CRITICAL,
                urgency = PriorityLevel.CRITICAL,
                spread = "Block Level",
                priorityScore = 92,
                calculatedPriority = PriorityLevel.CRITICAL,
                status = ChallengeStatus.SOLUTION_DEVELOPMENT,
                citizenId = "usr-cit-001",
                citizenName = "Sunita Devi",
                citizenPhone = "9876543210",
                assignedUniversityId = "uni-bau-002",
                assignedUniversityName = "Birsa Agricultural University",
                assignedProjectId = "PRJ-2026-001",
                sdgTags = "SDG 2: Zero Hunger, SDG 12: Responsible Consumption",
                requiredDisciplines = "Agronomy, Plant Pathology, Computer Science",
                requiredTechnologies = "Mobile Diagnostics, Computer Vision, Bio-fungicides",
                aiSummary = "Epidemic spread of rice blast fungal infection in Gumla affecting 1200+ marginal farmers; immediate low-cost bio-remediation & diagnostic required.",
                aiSuggestions = "• Deploy mobile camera leaf scanner app tuned for Magnaporthe oryzae detection.\n• Prepare decentralized Trichoderma viride bio-fungicide culture distribution.\n• Partner with Krishi Vigyan Kendra Gumla for block-wide spray scheduling.",
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                isDemoData = true,
                upvotesCount = 48,
                createdAt = System.currentTimeMillis() - (12L * 24 * 60 * 60 * 1000)
            ),
            ChallengeEntity(
                id = "JH-WTR-2026-000102",
                title = "High Fluoride & Iron Toxicity in Drinking Tubewells",
                description = "Water samples from 14 government schools and community handpumps in Kanke rural show fluoride levels exceeding 3.5 mg/L (safe limit 1.0 mg/L), causing dental and skeletal fluorosis among school children.",
                category = ChallengeCategory.WATER,
                district = "Ranchi",
                blockOrVillage = "Kanke - Arsande Village",
                landmark = "Govt Middle School Arsande",
                peopleAffected = 2400,
                severity = PriorityLevel.CRITICAL,
                urgency = PriorityLevel.HIGH,
                spread = "Gram Panchayat",
                priorityScore = 88,
                calculatedPriority = PriorityLevel.CRITICAL,
                status = ChallengeStatus.SOLUTION_DEVELOPMENT,
                citizenId = "usr-cit-001",
                citizenName = "Sunita Devi",
                citizenPhone = "9876543210",
                assignedUniversityId = "uni-bitm-001",
                assignedUniversityName = "Birla Institute of Technology, Mesra",
                assignedProjectId = "PRJ-2026-002",
                sdgTags = "SDG 6: Clean Water & Sanitation, SDG 3: Good Health",
                requiredDisciplines = "Civil Engineering, Chemistry, IoT",
                requiredTechnologies = "Activated Alumina Filter, IoT Quality Monitor, Gravity Filtration",
                aiSummary = "Severe groundwater fluoride contamination in Kanke handpumps impacting 2400 school students and villagers.",
                aiSuggestions = "• Implement community-scale activated alumina & terracotta filtration unit.\n• Set up low-cost IoT conductivity and colorimetric fluoride test alerts.\n• Form village Jal Sahiya testing committees.",
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                isDemoData = true,
                upvotesCount = 35,
                createdAt = System.currentTimeMillis() - (8L * 24 * 60 * 60 * 1000)
            ),
            ChallengeEntity(
                id = "JH-EDU-2026-000103",
                title = "Off-Grid Solar Digital Learning Pod for Forest Schools",
                description = "Remote tribal schools in Mahuadanr valley lack grid power and cellular internet connectivity. Students lack access to state curriculum digital content and STEM audio-visual modules in Ho/Kurukh/Hindi.",
                category = ChallengeCategory.EDUCATION,
                district = "Latehar",
                blockOrVillage = "Mahuadanr - Netarhat Foothills",
                landmark = "Near Forest Beat Office",
                peopleAffected = 650,
                severity = PriorityLevel.HIGH,
                urgency = PriorityLevel.MEDIUM,
                spread = "Block Level",
                priorityScore = 74,
                calculatedPriority = PriorityLevel.HIGH,
                status = ChallengeStatus.VALIDATED,
                citizenId = "usr-cit-001",
                citizenName = "Sunita Devi",
                citizenPhone = "9876543210",
                assignedUniversityId = "uni-bitm-001",
                assignedUniversityName = "Birla Institute of Technology, Mesra",
                sdgTags = "SDG 4: Quality Education, SDG 7: Clean Energy",
                requiredDisciplines = "Computer Science, Electrical Engineering, Education",
                requiredTechnologies = "Raspberry Pi Content Server, Solar Battery Pod, Vernacular E-Learning",
                aiSummary = "Zero-grid connectivity hindering digital education for 650 tribal students in Latehar; offline solar intranet kiosk needed.",
                aiSuggestions = "• Build an offline micro-server loaded with animated NCERT & JAC Board modules.\n• Charge low-cost Android tablets via 100W rooftop solar panel.\n• Train village youth volunteer as digital classroom facilitator.",
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                isDemoData = true,
                upvotesCount = 29,
                createdAt = System.currentTimeMillis() - (5L * 24 * 60 * 60 * 1000)
            ),
            ChallengeEntity(
                id = "JH-RUR-2026-000104",
                title = "Semi-Automated Lac Harvesting & Scraping Machine",
                description = "Over 1,400 tribal women lac cultivators in Torpa rely on manual knife scraping of raw Kusmi/Rangeeni lac from Ber and Palash twigs, leading to finger lacerations, high wastage (22%), and low market realization.",
                category = ChallengeCategory.RURAL_LIVELIHOODS,
                district = "Khunti",
                blockOrVillage = "Torpa - Marcha Panchayat",
                landmark = "Torpa Lac Processing Cluster",
                peopleAffected = 1400,
                severity = PriorityLevel.HIGH,
                urgency = PriorityLevel.HIGH,
                spread = "Block Level",
                priorityScore = 82,
                calculatedPriority = PriorityLevel.CRITICAL,
                status = ChallengeStatus.IMPACT_VERIFIED,
                citizenId = "usr-cit-001",
                citizenName = "Sunita Devi",
                citizenPhone = "9876543210",
                assignedUniversityId = "uni-nitjsr-004",
                assignedUniversityName = "National Institute of Technology, Jamshedpur",
                assignedProjectId = "PRJ-2026-003",
                sdgTags = "SDG 8: Decent Work, SDG 1: No Poverty, SDG 5: Gender Equality",
                requiredDisciplines = "Mechanical Engineering, Metallurgy, Product Design",
                requiredTechnologies = "Foot-pedal Scraping Cylinder, Solar DC Motor, Hardened Steel Rollers",
                aiSummary = "Ergonomic and economic distress for 1,400 tribal women lac cultivators; mechanization of scraping required to reduce wastage and injury.",
                aiSuggestions = "• Engineer dual-drum rotary scraping mechanism powered by solar or pedal assist.\n• Standardize output grades for direct sale to Jascolampf / TRIFED.\n• Pilot with Torpa Mahila Vikas Samiti.",
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                isDemoData = true,
                upvotesCount = 56,
                createdAt = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            ),
            ChallengeEntity(
                id = "JH-ENV-2026-000105",
                title = "Coal Mine Runoff Water Treatment for Agricultural Irrigation",
                description = "Acid mine drainage and suspended coal dust sludge from open cast mines in Jharia pollute local nullahs, destroying fertile topsoil and rendering water unfit for irrigation.",
                category = ChallengeCategory.ENVIRONMENT,
                district = "Dhanbad",
                blockOrVillage = "Jharia - Tisra Area",
                landmark = "Tisra Colliery Nullah",
                peopleAffected = 3100,
                severity = PriorityLevel.CRITICAL,
                urgency = PriorityLevel.HIGH,
                spread = "District Level",
                priorityScore = 89,
                calculatedPriority = PriorityLevel.CRITICAL,
                status = ChallengeStatus.UNDER_REVIEW,
                citizenId = "usr-cit-001",
                citizenName = "Sunita Devi",
                citizenPhone = "9876543210",
                sdgTags = "SDG 15: Life on Land, SDG 6: Clean Water, SDG 13: Climate Action",
                requiredDisciplines = "Environmental Engineering, Mining Chemistry, Soil Mechanics",
                requiredTechnologies = "Constructed Wetland Bio-filtration, Lime Neutralization, Settling Ponds",
                aiSummary = "Acidic coal mine runoff ruining soil and waterways across Jharia; requires decentralized neutralization & filtration.",
                aiSuggestions = "• Design passive limestone channel neutralizer followed by phytoremediation reed beds.\n• Install turbidity sensor at outlet to certify irrigation grade water.\n• Partner with BCCL CSR for infrastructure installation.",
                isAiClassified = true,
                isOfflineDraft = false,
                isSynced = true,
                isDemoData = true,
                upvotesCount = 42,
                createdAt = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000)
            )
        )
        challengeDao.insertAll(challenges)

        // 4. Seed Projects
        val projects = listOf(
            ProjectEntity(
                id = "PRJ-2026-001",
                challengeId = "JH-AGR-2026-000101",
                challengeTitle = "Gumla Rice Blast Disease & Rapid Crop Browning",
                challengeCategory = ChallengeCategory.AGRICULTURE,
                universityId = "uni-bau-002",
                universityName = "Birsa Agricultural University",
                title = "AI Smartphone Leaf Diagnostics & Bio-Fungicide Solution",
                summary = "Interdisciplinary team developing offline-capable Android leaf photo diagnostic tool coupled with locally cultured Trichoderma bio-control formulations.",
                status = ProjectStatus.IN_PROGRESS,
                facultyMentorName = "Dr. Shailesh Kumar (Plant Pathology, BAU)",
                studentLeadName = "Anjali Kumari (B.Tech Agri-Engg)",
                teamMembers = "Anjali Kumari (Lead, Agri-Engg), Rahul Soren (CS/AI), Priya Bhagat (Biotech), Amit Mundu (Agronomy)",
                teamMembersCount = 4,
                progressPercentage = 40,
                repoOrDocUrl = "https://github.com/jharkhand-innovates/bau-rice-blast-ai",
                directBeneficiaries = 1200,
                impactSummary = "Protected 350 hectares in first trial block; 82% disease reduction.",
                isDemoData = true,
                createdAt = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000)
            ),
            ProjectEntity(
                id = "PRJ-2026-002",
                challengeId = "JH-WTR-2026-000102",
                challengeTitle = "High Fluoride & Iron Toxicity in Drinking Tubewells",
                challengeCategory = ChallengeCategory.WATER,
                universityId = "uni-bitm-001",
                universityName = "Birla Institute of Technology, Mesra",
                title = "Activated Alumina & Terracotta Fluoride Filtration Plant",
                summary = "Low maintenance community gravity filtration system with IoT water quality telemetry node.",
                status = ProjectStatus.IN_PROGRESS,
                facultyMentorName = "Dr. Alok Verma (BIT Mesra)",
                studentLeadName = "Vikash Mahato (Civil & Environmental)",
                teamMembers = "Vikash Mahato, Sneha Tigga, Rohan Roy, Abhinav Singh",
                teamMembersCount = 4,
                progressPercentage = 60,
                repoOrDocUrl = "https://github.com/jharkhand-innovates/bitm-fluoride-filter",
                directBeneficiaries = 2400,
                impactSummary = "Safe fluoride levels (<0.8 mg/L) achieved in 3 schools; 2,400 students protected.",
                isDemoData = true,
                createdAt = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)
            ),
            ProjectEntity(
                id = "PRJ-2026-003",
                challengeId = "JH-RUR-2026-000104",
                challengeTitle = "Semi-Automated Lac Harvesting & Scraping Machine",
                challengeCategory = ChallengeCategory.RURAL_LIVELIHOODS,
                universityId = "uni-nitjsr-004",
                universityName = "National Institute of Technology, Jamshedpur",
                title = "Solar Ergonomic Lac Scraping Rotary Machine",
                summary = "Compact, portable dual-drum scraping tool boosting yield from 1.5 kg/hr to 12 kg/hr while eliminating blade cut injuries.",
                status = ProjectStatus.COMPLETED,
                facultyMentorName = "Prof. Manoj Kumar (Mechanical Engg, NIT JSR)",
                studentLeadName = "Prakash Oraon (M.Tech Design)",
                teamMembers = "Prakash Oraon, Deepika Singh, Sandeep Hansda",
                teamMembersCount = 3,
                progressPercentage = 100,
                repoOrDocUrl = "https://github.com/jharkhand-innovates/nitjsr-lac-machine",
                directBeneficiaries = 1400,
                impactSummary = "Machine adopted across 12 SHGs in Torpa; farmer income increased by ₹3,800/month.",
                isDemoData = true,
                createdAt = System.currentTimeMillis() - (28L * 24 * 60 * 60 * 1000)
            )
        )
        projectDao.insertAll(projects)

        // 5. Seed Milestones
        val milestones = listOf(
            MilestoneEntity(
                id = "PRJ-2026-001-M1",
                projectId = "PRJ-2026-001",
                title = "Field Survey & Leaf Pathology Sampling",
                description = "Collected 120 infected leaf samples across 4 villages in Raidih; isolated Magnaporthe oryzae race strains.",
                orderIndex = 1,
                targetDays = 10,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (6L * 24 * 60 * 60 * 1000),
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-001-M2",
                projectId = "PRJ-2026-001",
                title = "Mobile AI Vision Model Training & Offline Conversion",
                description = "Trained MobileNet-V3 classification model achieving 94.2% top-1 accuracy on leaf lesion detection.",
                orderIndex = 2,
                targetDays = 25,
                status = MilestoneStatus.IN_PROGRESS,
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-001-M3",
                projectId = "PRJ-2026-001",
                title = "Gram Panchayat Pilot Spray Demonstrations",
                description = "Deploy bio-agent kits with 50 lead farmers in Raidih block.",
                orderIndex = 3,
                targetDays = 45,
                status = MilestoneStatus.NOT_STARTED,
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-002-M1",
                projectId = "PRJ-2026-002",
                title = "Tubewell Fluoride Baseline Assay",
                description = "Mapped 18 tube wells across Arsande and Kanke; recorded fluoride 3.2 - 4.1 ppm.",
                orderIndex = 1,
                targetDays = 10,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (5L * 24 * 60 * 60 * 1000),
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-002-M2",
                projectId = "PRJ-2026-002",
                title = "Gravity Filter Prototype Fabrication & Lab Validation",
                description = "Fabricated activated alumina cartridge; reduced fluoride to 0.4 ppm under 500 L/hr throughput.",
                orderIndex = 2,
                targetDays = 25,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (1L * 24 * 60 * 60 * 1000),
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-002-M3",
                projectId = "PRJ-2026-002",
                title = "Installation at Middle School Arsande",
                description = "Field pilot setup with continuous sensor node for daily testing.",
                orderIndex = 3,
                targetDays = 45,
                status = MilestoneStatus.IN_PROGRESS,
                isDemoData = true
            ),
            // PRJ-003 Completed Milestones
            MilestoneEntity(
                id = "PRJ-2026-003-M1",
                projectId = "PRJ-2026-003",
                title = "Ergonomic Scraping Machine CAD & Prototyping",
                description = "Engineered dual cylinder rotary cutter with safety guard and torque limiter.",
                orderIndex = 1,
                targetDays = 15,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (20L * 24 * 60 * 60 * 1000),
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-003-M2",
                projectId = "PRJ-2026-003",
                title = "Field Trials with Torpa Mahila Samiti",
                description = "Tested with 40 tribal women cultivators; processed 650 kg lac in 7 days.",
                orderIndex = 2,
                targetDays = 30,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000),
                isDemoData = true
            ),
            MilestoneEntity(
                id = "PRJ-2026-003-M3",
                projectId = "PRJ-2026-003",
                title = "Statewide Tech Handover & TRIFED Integration",
                description = "Manufacturing blueprints handed over to Rural Development Dept for 500 unit batch production.",
                orderIndex = 3,
                targetDays = 60,
                status = MilestoneStatus.COMPLETED,
                completedAt = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000),
                isDemoData = true
            )
        )
        milestoneDao.insertAll(milestones)

        // 6. Seed Comments
        val comments = listOf(
            CommentEntity(
                id = UUID.randomUUID().toString(),
                challengeId = "JH-AGR-2026-000101",
                authorId = "usr-cit-001",
                authorName = "Sunita Devi",
                authorRole = Role.CITIZEN,
                authorOrg = "Raidih Panchayat",
                text = "Thank you BAU team for visiting our fields today. We have collected 30 farmer names ready for the diagnostic trial.",
                timestamp = System.currentTimeMillis() - (4L * 24 * 60 * 60 * 1000)
            ),
            CommentEntity(
                id = UUID.randomUUID().toString(),
                challengeId = "JH-AGR-2026-000101",
                authorId = "usr-stu-001",
                authorName = "Anjali Kumari",
                authorRole = Role.STUDENT,
                authorOrg = "Birsa Agricultural University",
                text = "We have packaged 100 kg of Trichoderma culture and will arrive at Raidih block office this Thursday at 10 AM.",
                timestamp = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000)
            ),
            CommentEntity(
                id = UUID.randomUUID().toString(),
                challengeId = "JH-WTR-2026-000102",
                authorId = "usr-fac-001",
                authorName = "Dr. Alok Verma",
                authorRole = Role.FACULTY_MENTOR,
                authorOrg = "BIT Mesra",
                text = "Water quality reports confirmed fluoride at 3.6 ppm. The filter cartridge is fabricated and will be installed on Monday.",
                timestamp = System.currentTimeMillis() - (1L * 24 * 60 * 60 * 1000)
            )
        )
        commentDao.insertAll(comments)

        // 7. Seed Notifications
        val notifications = listOf(
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = "usr-cit-001",
                title = "BAU Team Dispatched to Gumla",
                message = "Birsa Agricultural University student innovation team has initiated project PRJ-2026-001 for your crop disease report.",
                type = NotificationType.PROJECT_CREATED,
                relatedChallengeId = "JH-AGR-2026-000101",
                relatedProjectId = "PRJ-2026-001",
                createdAt = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000)
            ),
            NotificationEntity(
                id = UUID.randomUUID().toString(),
                userId = "ALL",
                title = "Welcome to Civic Bridge",
                message = "Grassroots societal problem-solving platform linking 24 districts, universities, and students. Report challenges or collaborate on live solutions.",
                type = NotificationType.GENERAL_ANNOUNCEMENT,
                createdAt = System.currentTimeMillis() - (5L * 24 * 60 * 60 * 1000)
            )
        )
        notificationDao.insertAll(notifications)

        // 8. Seed AI Audit Log entry
        aiAuditLogDao.insert(
            AiAuditLogEntity(
                id = UUID.randomUUID().toString(),
                challengeId = "JH-AGR-2026-000101",
                action = "AI_CLASSIFICATION_AND_PRIORITY",
                modelName = "Rule-based Fallback Classifier (Offline/Audit-Safe)",
                latencyMs = 120,
                wasFallbackUsed = true,
                inputSummary = "Title: Gumla Rice Blast Disease | District: Gumla",
                outputSummary = "Category: AGRICULTURE, Priority: CRITICAL (92/100), SDGs: SDG 2, SDG 12",
                timestamp = System.currentTimeMillis() - (12L * 24 * 60 * 60 * 1000)
            )
        )

        // 9. Seed Initial Faculty Votes & Pre-analysis
        val initialVotes = mapOf(
            "JH-AGR-2026-000101" to listOf(
                FacultyVoteRecord(
                    challengeId = "JH-AGR-2026-000101",
                    facultyId = "usr-fac-001",
                    facultyName = "Dr. Alok Verma",
                    universityName = "BIT Mesra",
                    department = "Biotechnology & Applied Microbiology",
                    feasibilityRating = 5,
                    decision = FacultyVoteDecision.APPROVE_FOR_GRANT,
                    comment = "Our bio-control lab has formulated bio-fungicides that can arrest blast spread within 14 days of field application."
                ),
                FacultyVoteRecord(
                    challengeId = "JH-AGR-2026-000101",
                    facultyId = "usr-fac-002",
                    facultyName = "Prof. Ramesh Soren",
                    universityName = "Birsa Agricultural University",
                    department = "Plant Pathology & Extension Services",
                    feasibilityRating = 5,
                    decision = FacultyVoteDecision.APPROVE_FOR_STUDENT_LAB,
                    comment = "Recommended for immediate 4th year B.Sc Agriculture student field capstone intervention."
                )
            ),
            "JH-WTR-2026-000102" to listOf(
                FacultyVoteRecord(
                    challengeId = "JH-WTR-2026-000102",
                    facultyId = "usr-fac-001",
                    facultyName = "Dr. Alok Verma",
                    universityName = "BIT Mesra",
                    department = "Environmental Engineering",
                    feasibilityRating = 5,
                    decision = FacultyVoteDecision.APPROVE_FOR_GRANT,
                    comment = "High urgency due to fluoride dental/skeletal risks in Daltonganj. Activated alumina adsorbent column test approved."
                )
            )
        )
        _facultyVotes.value = initialVotes
    }
}
