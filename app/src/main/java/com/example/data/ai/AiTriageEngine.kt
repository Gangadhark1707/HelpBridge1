package com.example.data.ai

import com.example.data.model.*
import kotlin.math.*

object AiTriageEngine {

    // TF-IDF & Keyword Feature Vectors for Categories (Phase 7)
    private val categoryKeywords = mapOf(
        HelpCategory.FOOD to listOf(
            "food", "hungry", "meal", "ration", "rice", "wheat", "bread", "eating",
            "starving", "water", "drinking", "milk", "baby food", "groceries", "grains"
        ),
        HelpCategory.TRANSPORTATION to listOf(
            "transportation", "transport", "vehicle", "car", "ambulance", "ride", "reach hospital",
            "stranded", "bus", "travel", "boat", "relocate", "shift", "evacuate"
        ),
        HelpCategory.SHELTER to listOf(
            "shelter", "house", "roof", "blanket", "stay", "homeless", "flooded", "tarpaulin",
            "tent", "campsite", "accommodation", "refuge", "rain", "storm"
        ),
        HelpCategory.ELDERLY_CARE to listOf(
            "elderly", "senior", "grandmother", "grandfather", "aged", "old age", "geriatric",
            "caregiver", "nursing"
        ),
        HelpCategory.DISABILITY_SUPPORT to listOf(
            "disability", "wheelchair", "blind", "hearing", "crutches", "mobility aid", "braille",
            "accessible", "prosthetic"
        ),
        HelpCategory.OTHER to listOf(
            "community", "volunteer", "assistance", "other", "support", "help"
        ),
        HelpCategory.EMERGENCY to listOf(
            "emergency", "accident", "blood", "critical", "trapped", "dying", "fire",
            "drowning", "suffocating", "urgent", "bleeding", "collapse", "heart attack", "stroke"
        )
    )

    // Urgency Feature Dictionary (Phase 8)
    private val criticalUrgencyKeywords = listOf(
        "accident", "blood required", "blood needed", "heart attack", "stroke", "bleeding heavily",
        "drowning", "fire trapped", "trapped", "suffocating", "unconscious", "dying", "collapsed"
    )

    private val highUrgencyKeywords = listOf(
        "critical", "oxygen", "insulin", "immediate", "urgent", "baby sick", "elderly fall",
        "severe pain", "no food 3 days", "rescue", "flood water rising"
    )

    private val mediumUrgencyKeywords = listOf(
        "hungry family", "food support", "ration exhausted", "drinking water", "fever",
        "medicine refill", "transportation to hospital", "leaking roof", "shelter needed"
    )

    private val lowUrgencyKeywords = listOf(
        "need books", "school books", "stationery", "notebook", "uniform", "routine checkup",
        "general inquiry", "blanket for next week", "guidance"
    )

    /**
     * Phase 7: Classify Need Category using TF-IDF / Naive Bayes heuristic scoring
     */
    fun classifyNeed(text: String): NlpNeedResult {
        val lower = text.lowercase()
        val tokens = lower.split(Regex("[^a-zA-Z0-9]+")).filter { it.length > 2 }

        val categoryScores = mutableMapOf<HelpCategory, Double>()
        val matchedKeywords = mutableListOf<String>()

        HelpCategory.entries.forEach { cat ->
            var score = 0.0
            val keywords = categoryKeywords[cat] ?: emptyList()
            for (token in tokens) {
                if (keywords.contains(token)) {
                    score += 1.5
                    if (!matchedKeywords.contains(token)) matchedKeywords.add(token)
                }
            }
            // Check multi-word keyword phrases
            for (kw in keywords) {
                if (kw.contains(" ") && lower.contains(kw)) {
                    score += 3.0
                    if (!matchedKeywords.contains(kw)) matchedKeywords.add(kw)
                }
            }
            categoryScores[cat] = score
        }

        // Detect Urgency (Phase 8)
        val detectedUrgency = detectUrgency(lower)

        // If high/critical urgency phrases match accident/blood, favor EMERGENCY/MEDICINE
        if (detectedUrgency == UrgencyLevel.CRITICAL && categoryScores[HelpCategory.EMERGENCY] == 0.0) {
            categoryScores[HelpCategory.EMERGENCY] = 4.0
        }

        val topCategory = categoryScores.maxByOrNull { it.value }?.key ?: HelpCategory.EMERGENCY
        val maxScore = categoryScores[topCategory] ?: 0.0
        val confidence = if (maxScore > 0) min(0.98, 0.65 + (maxScore * 0.08)) else 0.50

        val reasoning = when (topCategory) {
            HelpCategory.FOOD -> "Food assistance identified from nutritional and ration keywords."
            HelpCategory.TRANSPORTATION -> "Mobility / evacuation requirement identified from vehicle tokens."
            HelpCategory.SHELTER -> "Displacement protection identified from housing and blanket tokens."
            HelpCategory.ELDERLY_CARE -> "Senior citizen care requirement identified from geriatric support tokens."
            HelpCategory.DISABILITY_SUPPORT -> "Accessibility and disability aid requirement identified."
            HelpCategory.OTHER -> "General community assistance need classified."
            HelpCategory.EMERGENCY -> "High-severity life-safety priority identified."
        }

        return NlpNeedResult(
            category = topCategory,
            urgency = detectedUrgency,
            confidence = confidence,
            reasoning = reasoning,
            extractedKeywords = matchedKeywords
        )
    }

    /**
     * Phase 8: Urgency Detection
     */
    fun detectUrgency(lowerText: String): UrgencyLevel {
        if (criticalUrgencyKeywords.any { lowerText.contains(it) }) return UrgencyLevel.CRITICAL
        if (highUrgencyKeywords.any { lowerText.contains(it) }) return UrgencyLevel.HIGH
        if (mediumUrgencyKeywords.any { lowerText.contains(it) }) return UrgencyLevel.MEDIUM
        if (lowUrgencyKeywords.any { lowerText.contains(it) }) return UrgencyLevel.LOW

        // Fallback checks
        return when {
            lowerText.contains("hospital") || lowerText.contains("doctor") || lowerText.contains("blood") -> UrgencyLevel.HIGH
            lowerText.contains("food") || lowerText.contains("water") || lowerText.contains("shelter") -> UrgencyLevel.MEDIUM
            lowerText.contains("book") || lowerText.contains("study") || lowerText.contains("school") -> UrgencyLevel.LOW
            else -> UrgencyLevel.MEDIUM
        }
    }

    /**
     * Calculate geodesic distance in kilometers between two GPS coordinates
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Radius of Earth in KM
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val dist = r * c
        return (dist * 10.0).roundToInt() / 10.0 // Round to 1 decimal
    }

    /**
     * Phase 9: Resource Matching Engine
     * Evaluates candidate volunteers, NGOs, and resources against a HelpRequest.
     */
    fun matchResources(
        request: HelpRequest,
        volunteers: List<Volunteer>,
        ngos: List<Ngo>,
        resources: List<ResourceItem>
    ): List<MatchCandidate> {
        val candidates = mutableListOf<MatchCandidate>()

        // 1. Evaluate Volunteers
        volunteers.forEach { vol ->
            val dist = calculateDistanceKm(request.latitude, request.longitude, vol.latitude, vol.longitude)
            val distanceScore = max(0.0, 1.0 - (dist / 25.0)) // Closer than 25km scores up to 1.0
            val skillMatch = if (vol.skills.any { s -> request.category.displayName.contains(s, ignoreCase = true) || s.contains(request.category.displayName, ignoreCase = true) }) 1.0 else 0.5
            val availabilityScore = if (vol.availability.contains("Available", ignoreCase = true)) 1.0 else 0.4
            val ratingScore = vol.rating / 5.0
            val urgencyMultiplier = request.urgency.weight

            val overallScore = ((distanceScore * 0.35 + skillMatch * 0.30 + availabilityScore * 0.20 + ratingScore * 0.15) * 100.0)
            val adjustedScore = min(99, max(30, (overallScore * (0.8 + 0.2 * urgencyMultiplier)).toInt()))

            candidates.add(
                MatchCandidate(
                    candidateType = "Volunteer",
                    id = vol.id,
                    name = vol.name,
                    categoryOrSkill = vol.skills.joinToString(", "),
                    distanceKm = dist,
                    matchScorePercent = adjustedScore,
                    contact = vol.phone,
                    location = vol.location
                )
            )
        }

        // 2. Evaluate NGOs
        ngos.forEach { ngo ->
            val dist = calculateDistanceKm(request.latitude, request.longitude, ngo.latitude, ngo.longitude)
            val distanceScore = max(0.0, 1.0 - (dist / 30.0))
            val serviceMatch = if (ngo.services.any { s -> s.contains(request.category.displayName, ignoreCase = true) || request.category.displayName.contains(s, ignoreCase = true) }) 1.0 else 0.4
            val verifiedScore = if (ngo.verified) 1.0 else 0.6

            val overallScore = ((distanceScore * 0.35 + serviceMatch * 0.40 + verifiedScore * 0.25) * 100.0)
            val adjustedScore = min(99, max(30, (overallScore * (0.85 + 0.15 * request.urgency.weight)).toInt()))

            candidates.add(
                MatchCandidate(
                    candidateType = "NGO",
                    id = ngo.id,
                    name = ngo.name,
                    categoryOrSkill = ngo.services.joinToString(", "),
                    distanceKm = dist,
                    matchScorePercent = adjustedScore,
                    contact = ngo.phone,
                    location = ngo.location
                )
            )
        }

        // 3. Evaluate Supply Resources
        resources.filter { it.availability }.forEach { res ->
            val dist = calculateDistanceKm(request.latitude, request.longitude, res.latitude, res.longitude)
            val distanceScore = max(0.0, 1.0 - (dist / 20.0))
            val categoryMatch = if (res.category == request.category) 1.0 else 0.3

            val overallScore = ((distanceScore * 0.45 + categoryMatch * 0.55) * 100.0)
            val adjustedScore = min(99, max(30, (overallScore * (0.85 + 0.15 * request.urgency.weight)).toInt()))

            candidates.add(
                MatchCandidate(
                    candidateType = "Resource Stock",
                    id = res.id,
                    name = "${res.resourceType} (${res.quantity} ${res.unit})",
                    categoryOrSkill = res.organization,
                    distanceKm = dist,
                    matchScorePercent = adjustedScore,
                    contact = "Logistics Center",
                    location = res.location
                )
            )
        }

        // Sort descending by highest match percentage
        return candidates.sortedByDescending { it.matchScorePercent }
    }
}
