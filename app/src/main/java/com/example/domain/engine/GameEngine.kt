package com.example.domain.engine

import com.example.data.local.*
import com.example.domain.models.CountryData
import kotlin.random.Random

object WorldMapEngine {
    // Travel checks
    fun canTravel(player: PlayerEntity, destinationCountryId: String): Boolean {
        if (player.yearsInPrison > 0) return false
        val cost = getTravelCost(player.currentCountry, destinationCountryId)
        return player.money >= cost
    }

    fun getTravelCost(current: String, destination: String): Long {
        if (current == destination) return 50L
        val fromMultiplier = CountryData.getCountry(current).costOfLivingMultiplier
        val toMultiplier = CountryData.getCountry(destination).costOfLivingMultiplier
        return (500L * (fromMultiplier + toMultiplier)).toLong()
    }

    // Customs checks
    fun runCustomsInspection(player: PlayerEntity): Pair<Boolean, String> {
        val baseChance = if (player.criminalHeat > 50) 0.60 else 0.15
        if (Random.nextDouble() < baseChance) {
            if (player.criminalHeat > 70) {
                return true to "Customs flagged your high heat record! You were detained and questioned."
            }
        }
        return false to "Customs inspection passed without complications."
    }
}

object StockMarketEngine {
    // Generate initial stocks
    fun getInitialStocks(): List<StockMarketEntity> {
        return listOf(
            StockMarketEntity("OMNI", "Omni Global Tech", 150.0, 150.0, 0.03, "TECH", 0.45, 0),
            StockMarketEntity("COSM", "Cosmic Slate Mining", 85.0, 85.0, 0.05, "MINING", 0.35, 0),
            StockMarketEntity("XMED", "Nexus BioMedicals", 210.0, 210.0, 0.02, "HEALTH", 0.50, 0),
            StockMarketEntity("APEX", "Apex Defense Systems", 320.0, 320.0, 0.04, "DEFENSE", 0.20, 0),
            StockMarketEntity("GLDE", "Glacier Financials", 110.0, 110.0, 0.06, "FINANCE", 0.15, 0),
            StockMarketEntity("SOLR", "Solaris Renewable Energy", 45.0, 45.0, 0.01, "ENERGY", 0.60, 0),
            StockMarketEntity("CYBR", "Cyberdyne Network Security", 185.0, 185.0, 0.025, "TECH", 0.55, 0),
            StockMarketEntity("SPAC", "Starward Aerospace Industry", 95.0, 95.0, 0.0, "AEROSPACE", 0.70, 0),
            StockMarketEntity("VOID", "Void Exploration Mining", 30.0, 30.0, 0.0, "SPACE_MINING", 0.85, 0),
            StockMarketEntity("NANO", "Atmos Nanotech Lab", 75.0, 75.0, 0.0, "BIOTECH", 0.65, 0)
        )
    }

    // Update prices based on market cycles
    fun tickMarket(stocks: List<StockMarketEntity>): List<StockMarketEntity> {
        val recessionChance = 0.05
        val bullChance = 0.10
        val isRecession = Random.nextDouble() < recessionChance
        val isBullRun = Random.nextDouble() < bullChance

        return stocks.map { stock ->
            val volatility = stock.volatility
            val randomFactor = Random.nextDouble(-volatility, volatility)
            val marketBias = when {
                isRecession -> -0.15
                isBullRun -> 0.15
                else -> 0.02 // slight long-term upward trend
            }

            val priceChangePercent = randomFactor + marketBias
            val newPrice = (stock.price * (1.0 + priceChangePercent)).coerceAtLeast(1.0)
            
            stock.copy(
                prevPrice = stock.price,
                price = Math.round(newPrice * 100.0) / 100.0
            )
        }
    }
}

object BiologicalEngine {
    // Mendelian Traits calculation
    data class Traits(val looks: Int, val smarts: Int, val health: Int)

    fun inheritTraits(pLooks: Int, pSmarts: Int, pHealth: Int): Traits {
        // Mendelian variation factor
        val varianceLooks = Random.nextInt(-15, 15)
        val varianceSmarts = Random.nextInt(-15, 15)
        val varianceHealth = Random.nextInt(-10, 10)

        val childLooks = ((pLooks + 50) / 2 + varianceLooks).coerceIn(10, 100)
        val childSmarts = ((pSmarts + 50) / 2 + varianceSmarts).coerceIn(10, 100)
        val childHealth = ((pHealth + 50) / 2 + varianceHealth).coerceIn(10, 100)

        return Traits(childLooks, childSmarts, childHealth)
    }

    // Update organ health
    fun ageUpOrganHealth(player: PlayerEntity): PlayerEntity {
        // Natural aging degradation
        val age = player.age
        val baseDegradation = when {
            age < 30 -> 0
            age < 50 -> 1
            age < 70 -> 2
            else -> 4
        }

        // Stress effects from low happiness or high heat/prison
        val stressFactor = if (player.happiness < 30) 1 else 0
        val prisonFactor = if (player.yearsInPrison > 0) 2 else 0

        val dHeart = (baseDegradation + stressFactor + prisonFactor + Random.nextInt(0, 3))
        val dLiver = (baseDegradation + (if (player.happiness < 15) 3 else 0) + Random.nextInt(0, 2))
        val dLungs = (baseDegradation + Random.nextInt(0, 2))
        val dBrain = (baseDegradation + stressFactor + Random.nextInt(0, 2))

        return player.copy(
            healthHeart = (player.healthHeart - dHeart).coerceIn(0, 100),
            healthLiver = (player.healthLiver - dLiver).coerceIn(0, 100),
            healthLungs = (player.healthLungs - dLungs).coerceIn(0, 100),
            healthBrain = (player.healthBrain - dBrain).coerceIn(0, 100)
        )
    }
}
