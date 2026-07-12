package com.example.domain.engine

import com.example.data.local.PlayerEntity
import com.example.domain.models.GameEvent
import kotlin.random.Random

enum class CriminalTier {
    JUVENILE_COUNSELING,
    JUVENILE_DETENTION,
    ADULT_PRISON
}

enum class DrivingTier {
    NONE,
    PERMIT,
    FULL_LICENSE
}

enum class EmploymentTier {
    CHORES,
    PART_TIME,
    FULL_CAREER
}

object LogicGateValidator {

    // 1. Biological Age-Gating
    fun canConceive(player: PlayerEntity): Boolean {
        if (player.yearsInPrison > 0) return false
        if (player.isDead) return false
        
        return if (player.gender.equals("Female", ignoreCase = true)) {
            // Females: only between 15 and 50 (menopause)
            player.age in 15..50
        } else {
            // Males: from 14 to death
            player.age >= 14
        }
    }

    fun getSpermQuality(player: PlayerEntity): Int {
        if (player.gender.equals("Female", ignoreCase = true)) return 0
        if (player.age < 14) return 0
        
        // Quality decays as male ages or with low lung/liver health
        val baseQuality = 100 - (player.age - 14).coerceAtLeast(0) * 1.2
        val healthModifier = (player.healthHeart + player.healthLiver) / 20.0
        return (baseQuality + healthModifier).coerceIn(5.0, 100.0).toInt()
    }

    // 2. Legal & Cognitive Age-Gating
    fun getCriminalTier(age: Int): CriminalTier {
        return when {
            age < 10 -> CriminalTier.JUVENILE_COUNSELING
            age in 10..17 -> CriminalTier.JUVENILE_DETENTION
            else -> CriminalTier.ADULT_PRISON
        }
    }

    fun getDrivingEligibility(age: Int): DrivingTier {
        return when {
            age < 15 -> DrivingTier.NONE
            age == 15 -> DrivingTier.PERMIT
            else -> DrivingTier.FULL_LICENSE
        }
    }

    fun getEmploymentEligibility(age: Int): EmploymentTier {
        return when {
            age < 14 -> EmploymentTier.CHORES
            age in 14..17 -> EmploymentTier.PART_TIME
            else -> EmploymentTier.FULL_CAREER
        }
    }

    // 3. Cascade Event Filter
    fun filterEligibleEvents(player: PlayerEntity, events: List<GameEvent>): List<GameEvent> {
        return events.filter { event ->
            val minAge = when (event.category) {
                "CHILDHOOD" -> 0
                "TEENAGE" -> 12
                "PREGNANCY" -> 15
                "CRIME" -> 8
                "POLITICS" -> 18
                "BUSINESS" -> 18
                "ROYALTY" -> 0
                else -> 12
            }
            
            val maxAge = when (event.category) {
                "CHILDHOOD" -> 11
                "TEENAGE" -> 19
                else -> 150
            }

            // Age bounds check
            if (player.age < minAge || player.age > maxAge) return@filter false

            // Biological bounds check for pregnancy
            if (event.category == "PREGNANCY") {
                if (!canConceive(player)) return@filter false
            }

            // Prison checks
            if (player.yearsInPrison > 0) {
                event.category == "PRISON"
            } else {
                event.category != "PRISON"
            }
        }
    }
}
