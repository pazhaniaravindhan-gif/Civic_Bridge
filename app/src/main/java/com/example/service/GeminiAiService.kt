package com.example.service

import android.content.Context
import com.example.BuildConfig
import com.example.data.entity.AiAuditLogEntity
import com.example.data.entity.ChallengeEntity
import com.example.data.model.ChallengeCategory
import com.example.data.model.FacultyAiAnalysisResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

data class AiClassificationResult(
    val category: ChallengeCategory,
    val summary: String,
    val sdgTags: String,
    val requiredDisciplines: String,
    val requiredTechnologies: String,
    val suggestions: String,
    val confidence: Double,
    val wasFallbackUsed: Boolean,
    val auditLog: AiAuditLogEntity
)

object GeminiAiService {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun processChallenge(
        title: String,
        description: String,
        selectedCategory: ChallengeCategory,
        district: String
    ): AiClassificationResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val hasValidKey = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (hasValidKey) {
            try {
                val prompt = """
                    You are the AI Societal Innovation Classifier for Civic Bridge platform.
                    Analyze this reported grassroots problem:
                    Title: "$title"
                    Description: "$description"
                    District: "$district"
                    User-Selected Category: "${selectedCategory.displayName}"

                    Respond strictly in valid JSON format:
                    {
                      "category": "AGRICULTURE|WATER|HEALTHCARE|EDUCATION|SANITATION|ENVIRONMENT|ENERGY|RURAL_LIVELIHOODS|URBAN_INFRASTRUCTURE|ACCESSIBILITY|PUBLIC_SERVICES|DIGITAL_GOVERNANCE",
                      "summary": "1-2 sentence executive summary of the problem and societal impact",
                      "sdgs": "e.g. SDG 2: Zero Hunger, SDG 6: Clean Water",
                      "required_disciplines": "e.g. Agriculture, Biotechnology, Computer Science",
                      "required_technologies": "e.g. Mobile App, Soil Sensors, Solar Irrigation",
                      "suggestions": "2-3 bullet points for potential student/university low-cost solutions",
                      "confidence": 0.95
                    }
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    val contents = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            val parts = JSONArray().apply {
                                put(JSONObject().apply { put("text", prompt) })
                            }
                            put("parts", parts)
                        }
                        put(partObj)
                    }
                    put("contents", contents)
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.2)
                        put("responseMimeType", "application/json")
                    })
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = requestJson.toString().toRequestBody(mediaType)
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                    val root = JSONObject(responseBody)
                    val candidates = root.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    val rawText = parts?.optJSONObject(0)?.optString("text") ?: ""

                    val parsed = JSONObject(rawText)
                    val catStr = parsed.optString("category", selectedCategory.name)
                    val category = try {
                        ChallengeCategory.valueOf(catStr)
                    } catch (e: Exception) {
                        selectedCategory
                    }

                    val summary = parsed.optString("summary", "$title in $district")
                    val sdgs = parsed.optString("sdgs", "SDG 9: Industry, Innovation & Infrastructure")
                    val disciplines = parsed.optString("required_disciplines", "Engineering, Applied Science")
                    val tech = parsed.optString("required_technologies", "Digital Platform, Data Analytics")
                    val suggestions = parsed.optString("suggestions", "• Develop an IoT/mobile-based monitoring prototype\n• Deploy community low-cost field pilot")
                    val confidence = parsed.optDouble("confidence", 0.92)

                    val latency = System.currentTimeMillis() - startTime
                    val auditLog = AiAuditLogEntity(
                        id = UUID.randomUUID().toString(),
                        challengeId = "",
                        action = "GEMINI_AI_CLASSIFICATION",
                        modelName = "gemini-3.5-flash",
                        latencyMs = latency,
                        wasFallbackUsed = false,
                        inputSummary = "Title: $title | District: $district",
                        outputSummary = "Category: ${category.name}, Confidence: $confidence"
                    )

                    return@withContext AiClassificationResult(
                        category = category,
                        summary = summary,
                        sdgTags = sdgs,
                        requiredDisciplines = disciplines,
                        requiredTechnologies = tech,
                        suggestions = suggestions,
                        confidence = confidence,
                        wasFallbackUsed = false,
                        auditLog = auditLog
                    )
                }
            } catch (e: Exception) {
                // Fall through to deterministic rule-based fallback
            }
        }

        // --- RULE-BASED FALLBACK ENGINE (Section 7A) ---
        val fallbackResult = executeRuleBasedFallback(title, description, selectedCategory, district, startTime)
        fallbackResult
    }

    private fun executeRuleBasedFallback(
        title: String,
        description: String,
        selectedCategory: ChallengeCategory,
        district: String,
        startTime: Long
    ): AiClassificationResult {
        val combinedText = "$title $description".lowercase()

        // Deterministic category keyword matching
        val category = when {
            combinedText.contains("crop") || combinedText.contains("paddy") || combinedText.contains("farmer") ||
                    combinedText.contains("soil") || combinedText.contains("pest") || combinedText.contains("irrigation") ->
                ChallengeCategory.AGRICULTURE

            combinedText.contains("water") || combinedText.contains("fluoride") || combinedText.contains("well") ||
                    combinedText.contains("drinking") || combinedText.contains("borewell") ->
                ChallengeCategory.WATER

            combinedText.contains("doctor") || combinedText.contains("hospital") || combinedText.contains("clinic") ||
                    combinedText.contains("medicine") || combinedText.contains("malaria") || combinedText.contains("health") ->
                ChallengeCategory.HEALTHCARE

            combinedText.contains("school") || combinedText.contains("student") || combinedText.contains("teacher") ||
                    combinedText.contains("education") || combinedText.contains("books") || combinedText.contains("learning") ->
                ChallengeCategory.EDUCATION

            combinedText.contains("solar") || combinedText.contains("power") || combinedText.contains("electricity") ||
                    combinedText.contains("grid") || combinedText.contains("energy") ->
                ChallengeCategory.ENERGY

            combinedText.contains("sanitation") || combinedText.contains("drain") || combinedText.contains("garbage") ||
                    combinedText.contains("waste") || combinedText.contains("toilet") ->
                ChallengeCategory.SANITATION

            combinedText.contains("artisan") || combinedText.contains("handicraft") || combinedText.contains("lac") ||
                    combinedText.contains("tribal") || combinedText.contains("livelihood") || combinedText.contains("income") ->
                ChallengeCategory.RURAL_LIVELIHOODS

            else -> selectedCategory
        }

        val (sdgs, disciplines, technologies, suggestions) = when (category) {
            ChallengeCategory.AGRICULTURE -> Quadruple(
                "SDG 2: Zero Hunger, SDG 12: Responsible Consumption",
                "Agronomy, Plant Pathology, Biotechnology, IoT Engineering",
                "Mobile Diagnostic AI, Soil Nutrient Sensors, Drip Automation",
                "• Deploy smartphone computer vision app for early blight/pest detection.\n• Develop localized solar-powered soil moisture and bio-fertilizer dosing kit.\n• Link farmer producer groups with Birsa Agricultural University extension team."
            )
            ChallengeCategory.WATER -> Quadruple(
                "SDG 6: Clean Water & Sanitation, SDG 3: Good Health",
                "Civil & Environmental Engineering, Chemistry, IoT",
                "Activated Alumina Filtration, IoT Water Quality Sensors, Solar Pump",
                "• Implement low-cost local filtration units using terracotta & activated alumina.\n• Set up community solar sensor nodes for real-time fluoride/iron alerts.\n• Form student volunteer testing camps for water table mapping."
            )
            ChallengeCategory.HEALTHCARE -> Quadruple(
                "SDG 3: Good Health & Well-Being, SDG 10: Reduced Inequalities",
                "Biomedical Engineering, Telemedicine, Public Health",
                "Offline EHR App, Portable Diagnostic Kit, LoRa Telehealth Node",
                "• Build offline-first telemedicine kiosk for primary health sub-centres.\n• Provide battery-operated vital signs and rapid diagnostic rapid test analyzers.\n• Establish university medical mentor call network."
            )
            ChallengeCategory.EDUCATION -> Quadruple(
                "SDG 4: Quality Education, SDG 9: Innovation & Infrastructure",
                "Computer Science, Pedagogy, Educational Technology",
                "Raspberry Pi Offline Kiosk, Solar Battery, Vernacular Learning App",
                "• Set up localized intranet content server (e-Vidya box) loaded with Hindi & tribal dialect modules.\n• Introduce low-cost solar-rechargeable digital slate devices.\n• Organize university student weekend STEM mentoring workshops."
            )
            ChallengeCategory.ENERGY -> Quadruple(
                "SDG 7: Affordable & Clean Energy, SDG 13: Climate Action",
                "Electrical Engineering, Renewable Energy, Embedded Systems",
                "Micro-inverters, DC Microgrid, Lithium Iron Phosphate Storage",
                "• Design decentralized DC solar microgrid with smart tariff cards.\n• Implement IoT energy monitor for remote hamlet micro-hydel or solar stations.\n• Train local youths as barefoot solar technicians."
            )
            ChallengeCategory.RURAL_LIVELIHOODS -> Quadruple(
                "SDG 8: Decent Work & Economic Growth, SDG 1: No Poverty",
                "Industrial Design, Mechanical Engineering, Supply Chain Management",
                "Semi-automatic Processing Tool, QR-code Provenance, e-Market App",
                "• Engineer low-cost pedal or solar lac scraping and processing machines.\n• Build digital direct-to-consumer marketplace with geographical indication (GI) tag certification.\n• Conduct packaging and brand design labs with design institute students."
            )
            else -> Quadruple(
                "SDG 9: Industry, Innovation & Infrastructure, SDG 11: Sustainable Communities",
                "Interdisciplinary Engineering, Social Sciences",
                "Mobile Reporting, Cloud Dashboards, GIS Mapping",
                "• Conduct field investigation and root-cause analysis by university team.\n• Prototype open-source modular hardware or software solution.\n• Validate pilot with local Panchayat / District administration."
            )
        }

        val summary = "Grassroots challenge in $district regarding ${category.displayName.lowercase()}: $title. Urgent intervention needed for community welfare."
        val latency = System.currentTimeMillis() - startTime

        val auditLog = AiAuditLogEntity(
            id = UUID.randomUUID().toString(),
            challengeId = "",
            action = "RULE_BASED_FALLBACK_CLASSIFICATION",
            modelName = "Rule-based Fallback Classifier (Offline/Audit-Safe)",
            latencyMs = latency,
            wasFallbackUsed = true,
            inputSummary = "Title: $title | District: $district | Category: ${category.name}",
            outputSummary = "Category: ${category.name}, SDGs: $sdgs"
        )

        return AiClassificationResult(
            category = category,
            summary = summary,
            sdgTags = sdgs,
            requiredDisciplines = disciplines,
            requiredTechnologies = technologies,
            suggestions = suggestions,
            confidence = 0.88,
            wasFallbackUsed = true,
            auditLog = auditLog
        )
    }

    suspend fun analyzeForFacultyVoting(challenge: ChallengeEntity): FacultyAiAnalysisResult = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val hasValidKey = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (hasValidKey) {
            try {
                val prompt = """
                    You are the AI Academic Reviewer & Feasibility Evaluator for the Jharkhand University Innovation Portal.
                    Evaluate this grassroots challenge for faculty review, voting criteria, and university R&D funding:
                    
                    ID: ${challenge.id}
                    Title: "${challenge.title}"
                    Description: "${challenge.description}"
                    District: "${challenge.district}"
                    Category: "${challenge.category.displayName}"
                    People Affected: ${challenge.peopleAffected}
                    Severity: ${challenge.severity.name}

                    Respond strictly in valid JSON format:
                    {
                      "technical_feasibility_score": 8, // 1-10
                      "community_impact_score": 9, // 1-10
                      "student_suitability_score": 9, // 1-10
                      "commercial_viability_score": 7, // 1-10
                      "composite_readiness_score": 85, // 0-100
                      "recommendation": "Strongly Recommend for Seed Funding | Recommend for Student Capstone | Needs Field Survey | Industry Collaboration Needed",
                      "recommended_grant_range": "₹80,000 - ₹1,50,000",
                      "recommended_budget_amount": 125000.0,
                      "estimated_duration_months": 4,
                      "required_equipment_and_labs": ["Biotechnology Lab", "Soil Sensor Kit", "IoT Bench"],
                      "key_risk_factors": "Monsoon seasonality, sensor calibration in dusty environments",
                      "suggested_milestones": ["M1: Field baseline survey", "M2: Bench prototype", "M3: Gram Panchayat pilot"],
                      "voting_rubric_summary": "High grassroots impact with moderate prototype difficulty. Ideal candidate for university multi-disciplinary project team."
                    }
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    val contents = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            val parts = JSONArray().apply {
                                put(JSONObject().apply { put("text", prompt) })
                            }
                            put("parts", parts)
                        }
                        put(partObj)
                    }
                    put("contents", contents)
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.2)
                        put("responseMimeType", "application/json")
                    })
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = requestJson.toString().toRequestBody(mediaType)
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                val response = httpClient.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                    val root = JSONObject(responseBody)
                    val candidates = root.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    val rawText = parts?.optJSONObject(0)?.optString("text") ?: ""

                    val parsed = JSONObject(rawText)
                    val techScore = parsed.optInt("technical_feasibility_score", 8).coerceIn(1, 10)
                    val impactScore = parsed.optInt("community_impact_score", 9).coerceIn(1, 10)
                    val studentScore = parsed.optInt("student_suitability_score", 8).coerceIn(1, 10)
                    val commScore = parsed.optInt("commercial_viability_score", 7).coerceIn(1, 10)
                    val composite = parsed.optInt("composite_readiness_score", (techScore * 3 + impactScore * 4 + studentScore * 3)).coerceIn(10, 100)
                    val rec = parsed.optString("recommendation", "Strongly Recommend for Seed Funding")
                    val grantRange = parsed.optString("recommended_grant_range", "₹75,000 - ₹1,50,000")
                    val budgetAmt = parsed.optDouble("recommended_budget_amount", 120000.0)
                    val duration = parsed.optInt("estimated_duration_months", 4).coerceIn(1, 12)
                    
                    val equipList = mutableListOf<String>()
                    val equipArr = parsed.optJSONArray("required_equipment_and_labs")
                    if (equipArr != null) {
                        for (i in 0 until equipArr.length()) {
                            equipList.add(equipArr.getString(i))
                        }
                    }
                    if (equipList.isEmpty()) {
                        equipList.addAll(listOf("Applied Engineering Lab", "Prototyping Tools", "Field Testing Kit"))
                    }

                    val risks = parsed.optString("key_risk_factors", "Field environmental factors and user adoption in remote blocks.")
                    
                    val milestonesList = mutableListOf<String>()
                    val msArr = parsed.optJSONArray("suggested_milestones")
                    if (msArr != null) {
                        for (i in 0 until msArr.length()) {
                            milestonesList.add(msArr.getString(i))
                        }
                    }
                    if (milestonesList.isEmpty()) {
                        milestonesList.addAll(listOf("M1: Field Needs Assessment", "M2: Working Lab Prototype", "M3: Pilot Deployment & Handover"))
                    }

                    val rubric = parsed.optString("voting_rubric_summary", "High societal relevance for Jharkhand with clear technical milestones suitable for university funding.")

                    val latency = System.currentTimeMillis() - startTime
                    val auditLog = AiAuditLogEntity(
                        id = UUID.randomUUID().toString(),
                        challengeId = challenge.id,
                        action = "FACULTY_AI_ANALYZER",
                        modelName = "gemini-3.5-flash",
                        latencyMs = latency,
                        wasFallbackUsed = false,
                        inputSummary = "Challenge: ${challenge.id} - ${challenge.title}",
                        outputSummary = "Feasibility: $techScore/10, Impact: $impactScore/10, Readiness: $composite%"
                    )

                    return@withContext FacultyAiAnalysisResult(
                        challengeId = challenge.id,
                        technicalFeasibilityScore = techScore,
                        communityImpactScore = impactScore,
                        studentSuitabilityScore = studentScore,
                        commercialViabilityScore = commScore,
                        compositeReadinessScore = composite,
                        recommendation = rec,
                        recommendedGrantRange = grantRange,
                        recommendedBudgetAmount = budgetAmt,
                        estimatedDurationMonths = duration,
                        requiredEquipmentAndLabs = equipList,
                        keyRiskFactors = risks,
                        suggestedMilestones = milestonesList,
                        votingRubricSummary = rubric,
                        wasFallbackUsed = false,
                        auditLog = auditLog
                    )
                }
            } catch (e: Exception) {
                // Fallback to rule-based evaluation
            }
        }

        // Rule-based fallback calculation for Faculty AI Analyzer
        val fallbackResult = executeFacultyAiFallback(challenge, startTime)
        fallbackResult
    }

    private fun executeFacultyAiFallback(challenge: ChallengeEntity, startTime: Long): FacultyAiAnalysisResult {
        val cat = challenge.category
        val affected = challenge.peopleAffected
        val priorityScore = challenge.priorityScore

        val (techScore, impactScore, studentScore, commScore, grantRange, budgetAmt, duration, labs, risks, rubric) = when (cat) {
            ChallengeCategory.AGRICULTURE -> FacultyEvaluationParams(
                tech = 8,
                impact = 9,
                student = 9,
                comm = 8,
                grant = "₹80,000 - ₹1,60,000",
                budget = 135000.0,
                duration = 4,
                labs = listOf("Agronomy & Soil Lab", "Microcontroller / IoT Bench", "Mobile Diagnostic Unit"),
                risks = "Crop cycle timing constraints and variable field weather conditions.",
                rubric = "Excellent candidate for Agri-Tech innovation grants. High likelihood of immediate farmer adoption."
            )
            ChallengeCategory.WATER -> FacultyEvaluationParams(
                tech = 9,
                impact = 10,
                student = 8,
                comm = 7,
                grant = "₹1,00,000 - ₹2,20,000",
                budget = 175000.0,
                duration = 5,
                labs = listOf("Environmental Chemistry Lab", "Filtration Testing Unit", "Water Quality Sensor Station"),
                risks = "Contamination severity variation across rainy and dry seasons.",
                rubric = "Critical public health priority. Meets mandatory government SDG water safety benchmarks."
            )
            ChallengeCategory.HEALTHCARE -> FacultyEvaluationParams(
                tech = 7,
                impact = 9,
                student = 8,
                comm = 8,
                grant = "₹90,000 - ₹1,80,000",
                budget = 150000.0,
                duration = 4,
                labs = listOf("Biomedical Instrumentation", "Telehealth Software Lab", "Portable Diagnostics Kit"),
                risks = "Regulatory compliance and medical safety validation protocols.",
                rubric = "High social return on investment. Strongly recommended for interdisciplinary Medical-Engineering team."
            )
            ChallengeCategory.ENERGY -> FacultyEvaluationParams(
                tech = 8,
                impact = 8,
                student = 9,
                comm = 8,
                grant = "₹1,20,000 - ₹2,50,000",
                budget = 190000.0,
                duration = 6,
                labs = listOf("Power Electronics Lab", "Solar PV Testbed", "Battery Management Lab"),
                risks = "Hardware component sourcing and battery lifecycle maintenance.",
                rubric = "Strong practical feasibility. Capstone students can deploy decentralized microgrid solution."
            )
            ChallengeCategory.EDUCATION -> FacultyEvaluationParams(
                tech = 9,
                impact = 8,
                student = 10,
                comm = 7,
                grant = "₹50,000 - ₹1,10,000",
                budget = 85000.0,
                duration = 3,
                labs = listOf("Computer Science Software Lab", "Vernacular Multimedia Studio", "Raspberry Pi Testing Hub"),
                risks = "Network connectivity in remote tribal hamlets.",
                rubric = "Fast time-to-pilot. Software/offline kiosk solution can be created quickly with high student participation."
            )
            ChallengeCategory.RURAL_LIVELIHOODS -> FacultyEvaluationParams(
                tech = 8,
                impact = 9,
                student = 9,
                comm = 9,
                grant = "₹70,000 - ₹1,40,000",
                budget = 110000.0,
                duration = 4,
                labs = listOf("Mechanical Fabrication Workshop", "Product Design Lab", "Packaging & GI Studio"),
                risks = "Raw material seasonal availability and tribal artisan ergonomic feedback.",
                rubric = "High economic empowerment potential. Ideal for Polytechnic and Engineering design labs."
            )
            else -> FacultyEvaluationParams(
                tech = 8,
                impact = 8,
                student = 8,
                comm = 7,
                grant = "₹60,000 - ₹1,30,000",
                budget = 95000.0,
                duration = 4,
                labs = listOf("Interdisciplinary Innovation Center", "Rapid Prototyping Lab", "Field Survey Node"),
                risks = "Community field coordination and local Panchayat onboarding.",
                rubric = "Solid grassroots innovation project with manageable technical scope."
            )
        }

        val composite = ((techScore * 3.0 + impactScore * 4.0 + studentScore * 3.0) / 10.0 * 10).toInt().coerceIn(10, 98)
        val rec = if (composite >= 85) "Strongly Recommend for Seed Funding" else if (composite >= 70) "Recommend for Student Capstone" else "Needs Field Survey"

        val latency = System.currentTimeMillis() - startTime
        val auditLog = AiAuditLogEntity(
            id = UUID.randomUUID().toString(),
            challengeId = challenge.id,
            action = "FACULTY_AI_ANALYZER_FALLBACK",
            modelName = "Deterministic AI Scoring Engine (Offline/Audit-Safe)",
            latencyMs = latency,
            wasFallbackUsed = true,
            inputSummary = "Challenge: ${challenge.id} - ${challenge.title}",
            outputSummary = "Feasibility: $techScore/10, Impact: $impactScore/10, Readiness: $composite%"
        )

        return FacultyAiAnalysisResult(
            challengeId = challenge.id,
            technicalFeasibilityScore = techScore,
            communityImpactScore = impactScore,
            studentSuitabilityScore = studentScore,
            commercialViabilityScore = commScore,
            compositeReadinessScore = composite,
            recommendation = rec,
            recommendedGrantRange = grantRange,
            recommendedBudgetAmount = budgetAmt,
            estimatedDurationMonths = duration,
            requiredEquipmentAndLabs = labs,
            keyRiskFactors = risks,
            suggestedMilestones = listOf("M1: Baseline Problem Investigation", "M2: Working Bench Prototype", "M3: Field Validation & Panchayat Pilot"),
            votingRubricSummary = rubric,
            wasFallbackUsed = true,
            auditLog = auditLog
        )
    }

    suspend fun askFacultyAssistant(
        query: String,
        challenge: ChallengeEntity?,
        universityName: String,
        facultyName: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val hasValidKey = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (hasValidKey) {
            try {
                val challengeContext = if (challenge != null) {
                    """
                    Context Grassroots Challenge:
                    - ID: ${challenge.id}
                    - Title: ${challenge.title}
                    - Category: ${challenge.category.displayName}
                    - District: ${challenge.district}
                    - Description: ${challenge.description}
                    - People Affected: ${challenge.peopleAffected}
                    - Severity: ${challenge.severity.name}
                    """.trimIndent()
                } else {
                    "General University Innovation & R&D context for Jharkhand state institutions."
                }

                val prompt = """
                    You are the AI Research & Innovation Advisor for University Faculty Mentors at $universityName (Faculty Mentor: $facultyName).
                    $challengeContext

                    Faculty Query:
                    "$query"

                    Provide a structured, highly actionable academic response with clear headings, bullet points, technical guidance, funding sources (e.g. DST, BIRAC, CSIR, Jharkhand Innovation Council), and student project breakdown if relevant. Keep it practical and focused on frugal grassroots engineering.
                """.trimIndent()

                val requestJson = JSONObject().apply {
                    val contents = JSONArray().apply {
                        val partObj = JSONObject().apply {
                            val parts = JSONArray().apply {
                                put(JSONObject().apply { put("text", prompt) })
                            }
                            put("parts", parts)
                        }
                        put(partObj)
                    }
                    put("contents", contents)
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.4)
                    })
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val body = requestJson.toString().toRequestBody(mediaType)
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

                val request = Request.Builder().url(url).post(body).build()
                val response = httpClient.newCall(request).execute()
                val responseBody = response.body?.string()

                if (response.isSuccessful && !responseBody.isNullOrBlank()) {
                    val root = JSONObject(responseBody)
                    val candidates = root.optJSONArray("candidates")
                    val firstCandidate = candidates?.optJSONObject(0)
                    val contentObj = firstCandidate?.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    val rawText = parts?.optJSONObject(0)?.optString("text")
                    if (!rawText.isNullOrBlank()) {
                        return@withContext rawText
                    }
                }
            } catch (e: Exception) {
                // Fallback to rich template
            }
        }

        // Offline / Fallback response tailored to query & challenge
        generateFacultyAssistantFallback(query, challenge, universityName, facultyName)
    }

    suspend fun generateGrantProposal(
        challenge: ChallengeEntity,
        universityName: String,
        facultyName: String,
        department: String
    ): String = withContext(Dispatchers.IO) {
        val query = "Draft a formal Government & Industry R&D Grant Proposal outline for DST / Jharkhand State Innovation Council including Executive Summary, Problem Statement, Novelty, Methodology, Expected Deliverables, and 4-Month Budget breakdown."
        askFacultyAssistant(query, challenge, universityName, "$facultyName ($department)")
    }

    suspend fun generateCapstonePlan(
        challenge: ChallengeEntity,
        universityName: String
    ): String = withContext(Dispatchers.IO) {
        val query = "Design a 4-Month Undergraduate/Postgraduate Engineering Capstone Roadmap for student teams, including Sprint 1-4 milestones, lab testing prerequisites, required sensor kits, and evaluation rubrics."
        askFacultyAssistant(query, challenge, universityName, "Academic Coordinator")
    }

    suspend fun generateLabBOM(
        challenge: ChallengeEntity
    ): String = withContext(Dispatchers.IO) {
        val query = "Provide an itemized Bill of Materials (BOM) with estimated costs in INR (₹) for a functional frugal prototype, field validation sensors, and micro-controller assembly."
        askFacultyAssistant(query, challenge, "University Innovation Hub", "Lead Faculty Mentor")
    }

    private fun generateFacultyAssistantFallback(
        query: String,
        challenge: ChallengeEntity?,
        universityName: String,
        facultyName: String
    ): String {
        val title = challenge?.title ?: "Grassroots Rural Innovation"
        val category = challenge?.category?.displayName ?: "Rural Technology"
        val district = challenge?.district ?: "Jharkhand"

        return when {
            query.contains("grant", ignoreCase = true) || query.contains("proposal", ignoreCase = true) -> """
                📋 RESEARCH & INNOVATION GRANT PROPOSAL OUTLINE
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                Project Title: Development & Deployment of Frugal Solution for "$title"
                Host Institution: $universityName
                Principal Investigator: $facultyName
                Target Geography: $district District, Jharkhand
                Target Funding Schemes: DST-SEED / BIRAC BIG / Jharkhand State Innovation Fund

                1. EXECUTIVE SUMMARY & PROBLEM STATEMENT:
                • Grassroots Need: Addresses severe community-level challenges in $category affecting rural households in $district.
                • Target Beneficiaries: Marginalized agricultural & rural communities requiring reliable, low-maintenance intervention.

                2. PROPOSED TECHNICAL METHODOLOGY:
                • Phase 1 (Month 1): Field baseline data collection & sensor calibration with local Gram Panchayat.
                • Phase 2 (Month 2): Rapid laboratory prototyping using modular IoT / mechanical fabrication at $universityName.
                • Phase 3 (Month 3): On-site pilot testing in $district under real weather and usage conditions.
                • Phase 4 (Month 4): Community training, open-source documentation, and transition to District Administration.

                3. ESTIMATED BUDGETARY REQUIREMENTS:
                • Prototype Hardware & Sensors: ₹45,000
                • Laboratory Consumables & Testing: ₹25,000
                • Student Research Stipends (3 Members): ₹36,000
                • Field Travel & Panchayat Workshops: ₹14,000
                • Total Grant Request: ₹1,20,000

                4. EXPECTED OUTPUTS & IMPACT:
                • Functional prototype deployed with verified >80% problem mitigation.
                • 1 Scopus-indexed conference publication & student patent filing.
            """.trimIndent()

            query.contains("capstone", ignoreCase = true) || query.contains("roadmap", ignoreCase = true) || query.contains("sprint", ignoreCase = true) -> """
                🎓 4-MONTH STUDENT CAPSTONE PROJECT ROADMAP
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                Problem: $title ($category - $district)
                Mentoring Department: $universityName Innovation Cell
                Recommended Team Size: 3-4 Multidisciplinary Students (CS / ECE / Mech / Agri)

                📅 SPRINT 1: PROBLEM DISCOVERY & SPECIFICATION (Weeks 1-4)
                • Stakeholder interviews & civic problem verification in $district.
                • System architecture design & component selection.
                • Deliverable: System Requirements Specification (SRS) + Hardware block diagram.

                📅 SPRINT 2: BENCHTOP PROTOTYPING & SIMULATION (Weeks 5-8)
                • PCB design / mechanical CAD modeling in university lab.
                • Firmware / mobile client integration with local offline telemetry.
                • Deliverable: Working benchtop proof-of-concept (POC).

                📅 SPRINT 3: FIELD HARDENING & LAB VALIDATION (Weeks 9-12)
                • Enclosure 3D printing with IP65 weather-resistance.
                • Stress testing under simulated rural load conditions.
                • Deliverable: Field-ready prototype unit #1.

                📅 SPRINT 4: VILLAGE PILOT & EVALUATION (Weeks 13-16)
                • Deployment in $district with local feedback collection.
                • Final capstone thesis defense & open-source repository release.
                • Deliverable: Verified Field Performance Report + Final Demo Video.
            """.trimIndent()

            query.contains("bom", ignoreCase = true) || query.contains("bill of materials", ignoreCase = true) || query.contains("cost", ignoreCase = true) -> """
                🛠️ ESTIMATED BILL OF MATERIALS (BOM) & LAB BUDGET
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                Challenge Focus: $title
                Domain: $category

                1. CORE HARDWARE & PROCESSING:
                • Industrial ESP32 / Arduino Microcontroller Dev Kit: ₹1,800
                • Solar MPPT Charge Controller + 20W Solar Panel: ₹3,500
                • 12V 7Ah LiFePO4 Battery Pack + BMS: ₹4,200

                2. SENSING & ACTUATION:
                • Calibrated Field Sensors (Moisture / Quality / Level): ₹6,500
                • Actuator / Solenoid Valve / Relay Switch Assembly: ₹3,200
                • Waterproof Wiring & Connectors: ₹1,500

                3. HOUSING & FABRICATION:
                • IP66 Polycarbonate Enclosure + Mounting Brackets: ₹2,400
                • 3D Printing Filament & Laser Cut Acrylic Parts: ₹1,600

                4. FIELD TESTING & STIPENDS:
                • Field Travel to $district: ₹5,000
                • Student Team Consumables Allowance: ₹10,000
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                • Estimated Total Prototype BOM: ₹39,700
            """.trimIndent()

            else -> """
                🤖 AI FACULTY ADVISORY & RESEARCH GUIDANCE
                ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
                Regarding your query on "$title":

                • Technical Feasibility: High feasibility for an applied undergraduate/postgraduate research team at $universityName.
                • Recommended Technologies: Edge IoT, low-power LoRa/cellular telemetry, open-source microcontrollers, and localized vernacular UI.
                • Multidisciplinary Integration: Connect Department of Electronics with Rural Development & Civil/Mechanical engineering faculties.
                • Social & Economic Value: Directly alleviates grassroots bottlenecks in $district and qualifies for Jharkhand R&D priority seed funding.
                • Suggested Next Step: Initiate formal student project listing or generate grant proposal using the quick action buttons above.
            """.trimIndent()
        }
    }

    private data class FacultyEvaluationParams(
        val tech: Int,
        val impact: Int,
        val student: Int,
        val comm: Int,
        val grant: String,
        val budget: Double,
        val duration: Int,
        val labs: List<String>,
        val risks: String,
        val rubric: String
    )

    private data class Quadruple(
        val sdgs: String,
        val disciplines: String,
        val technologies: String,
        val suggestions: String
    )
}
