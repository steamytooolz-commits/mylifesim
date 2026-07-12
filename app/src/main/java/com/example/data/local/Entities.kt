package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val gender: String,
    val age: Int,
    val money: Long,
    val debt: Long,
    val countryOfBirth: String,
    val currentCountry: String,
    val currentCity: String,
    val nobilityStatus: String, // COMMONER, NOBLE, ROYAL, SOVEREIGN
    val title: String, // e.g. Duke, Count, Dictator, President
    val healthHeart: Int,
    val healthLiver: Int,
    val healthLungs: Int,
    val healthBrain: Int,
    val happiness: Int,
    val smarts: Int,
    val looks: Int,
    val athletic: Int,
    val fertility: Int,
    val yearsInPrison: Int,
    val criminalRep: Int,
    val criminalHeat: Int,
    val currentPoliticalOffice: String,
    val politicalFunds: Long,
    val approvalRating: Int,
    val activePregnancyTrimester: Int, // 0 = not pregnant, 1, 2, 3 = trimesters
    val spouseId: Long?,
    val isDead: Boolean,
    val causeOfDeath: String,
    val cryptoBtcOwned: Double,
    val forexUsdOwned: Double
)

@Entity(tableName = "npcs")
data class NPCEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val age: Int,
    val relationshipType: String, // PARENT, SIBLING, SPOUSE, CHILD, FRIEND, ENEMY, RIVAL
    val openness: Int,
    val conscientiousness: Int,
    val extraversion: Int,
    val agreeableness: Int,
    val neuroticism: Int,
    val looks: Int,
    val smarts: Int,
    val happiness: Int,
    val health: Int,
    val isDead: Boolean,
    val trust: Int,
    val friendship: Int,
    val grudgeMessage: String
) {
    val disciplineStyle: String
        get() {
            if (relationshipType != "PARENT") return "NONE"
            return when {
                conscientiousness > 65 && agreeableness > 60 -> "AUTHORITATIVE"
                conscientiousness > 65 && agreeableness <= 60 -> "STRICT"
                conscientiousness <= 65 && agreeableness > 60 -> "PERMISSIVE"
                else -> "UNINVOLVED"
            }
        }
}

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // RESIDENTIAL, COMMERCIAL, INDUSTRIAL, VEHICLE, LUXURY
    val value: Long,
    val maintenanceCost: Long,
    val country: String,
    val currentTenantName: String,
    val rentAmount: Long,
    val quality: Int // 0-100%
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val name: String, // e.g. Business, Combat, Cybercrime, Speech, Politics, Diplomacy
    val level: Int,
    val experience: Int
)

@Entity(tableName = "health_records")
data class HealthRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val diseaseName: String,
    val severity: Int,
    val diagnosedAge: Int,
    val isTerminal: Boolean
)

@Entity(tableName = "event_logs")
data class EventLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val age: Int,
    val title: String,
    val description: String,
    val choiceMade: String
)

@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey val id: String, // USA, UK, JPN, BRA, CHE, etc.
    val name: String,
    val currencyName: String,
    val exchangeRate: Double,
    val taxRate: Double,
    val crimeRate: Double,
    val healthIndex: Double,
    val royaltyName: String, // e.g. Windsor, None, Yamato
    val formOfGovernment: String, // DEMOCRACY, AUTOCRACY, MONARCHY
    val costOfLivingMultiplier: Double
)

@Entity(tableName = "stock_market")
data class StockMarketEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val price: Double,
    val prevPrice: Double,
    val dividendYield: Double,
    val sector: String,
    val volatility: Double,
    val sharesOwned: Long
)

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val companyName: String,
    val industry: String,
    val revenue: Long,
    val expenses: Long,
    val employeeCount: Int,
    val rAndDLevel: Int,
    val supplyChainEfficiency: Int,
    val equityOwned: Int, // 0-100
    val marketCap: Long,
    val isPublic: Boolean
)

@Entity(tableName = "prison_record")
data class PrisonRecordEntity(
    @PrimaryKey val playerId: Int = 0,
    val cellNumber: String,
    val cellmateName: String,
    val prisonGang: String, // NONE, IRON_SKULLS, SHADOW_SYNDICATE, NEON_DRAGONS
    val jobName: String,
    val sentenceYearsLeft: Int,
    val behaviorScore: Int
)

@Entity(tableName = "political_office")
data class PoliticalOfficeEntity(
    @PrimaryKey val officeName: String, // e.g. CITY_COUNCIL, MAYOR, GOVERNOR, SENATOR, PRESIDENT, SUPREME_LEADER
    val requiredSmarts: Int,
    val salary: Long,
    val approvalRating: Int,
    val continuousTerms: Int
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: Int,
    val category: String, // e.g. FOOD, MEDICAL, WEAPON, LUXURY, CONTRABAND
    val value: Long
)

@Entity(tableName = "routine_tasks")
data class RoutineTaskEntity(
    @PrimaryKey val taskName: String, // SLEEP, DIET, GYM, WORK, CLUB
    val intensity: String, // e.g. LIGHT, MEDIUM, HARDCORE, COMFORT, RAMEN, SLACK_OFF, OVERTIME, DIVE_BAR, VIP
    val hoursOrLevel: Int,
    val isEnabled: Boolean = true
)

