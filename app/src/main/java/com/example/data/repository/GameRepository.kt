package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import com.example.domain.engine.*
import com.example.domain.models.CountryData
import com.example.domain.models.GameEvent
import com.example.domain.models.GameEventChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.random.Random

class GameRepository(context: Context) {
    private val db = GameDatabase.getDatabase(context)
    private val dao = db.gameDao()

    // Flow getters
    fun getPlayerFlow(): Flow<PlayerEntity?> = dao.getPlayerFlow()
    fun getNPCsFlow(): Flow<List<NPCEntity>> = dao.getNPCsFlow()
    fun getAssetsFlow(): Flow<List<AssetEntity>> = dao.getAssetsFlow()
    fun getSkillsFlow(): Flow<List<SkillEntity>> = dao.getSkillsFlow()
    fun getHealthRecordsFlow(): Flow<List<HealthRecordEntity>> = dao.getHealthRecordsFlow()
    fun getEventLogsFlow(): Flow<List<EventLogEntity>> = dao.getEventLogsFlow()
    fun getStockMarketFlow(): Flow<List<StockMarketEntity>> = dao.getStockMarketFlow()
    fun getBusinessesFlow(): Flow<List<BusinessEntity>> = dao.getBusinessesFlow()
    fun getPrisonRecordFlow(): Flow<PrisonRecordEntity?> = dao.getPrisonRecordFlow()
    fun getPoliticalOfficesFlow(): Flow<List<PoliticalOfficeEntity>> = dao.getPoliticalOfficesFlow()
    fun getInventoryItemsFlow(): Flow<List<InventoryItemEntity>> = dao.getInventoryItemsFlow()
    fun getRoutineTasksFlow(): Flow<List<RoutineTaskEntity>> = dao.getRoutineTasksFlow()

    suspend fun getPlayer(): PlayerEntity? = dao.getPlayer()
    suspend fun getNPCs(): List<NPCEntity> = dao.getNPCs()
    suspend fun getAssets(): List<AssetEntity> = dao.getAssets()
    suspend fun getStocks(): List<StockMarketEntity> = dao.getStockMarket()
    suspend fun getBusinesses(): List<BusinessEntity> = dao.getBusinesses()
    suspend fun getPrisonRecord(): PrisonRecordEntity? = dao.getPrisonRecord()
    suspend fun getInventoryItems(): List<InventoryItemEntity> = dao.getInventoryItems()
    suspend fun getRoutineTasks(): List<RoutineTaskEntity> = dao.getRoutineTasks()

    // Routine & Inventory Management Actions
    suspend fun updateRoutineTask(task: RoutineTaskEntity) {
        dao.insertRoutineTask(task)
    }

    suspend fun addInventoryItem(name: String, quantity: Int, category: String, value: Long) {
        val items = dao.getInventoryItems()
        val existing = items.find { it.name.equals(name, ignoreCase = true) }
        if (existing != null) {
            dao.updateInventoryItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            dao.insertInventoryItem(InventoryItemEntity(name = name, quantity = quantity, category = category, value = value))
        }
    }

    suspend fun removeInventoryItem(name: String, quantity: Int) {
        val items = dao.getInventoryItems()
        val existing = items.find { it.name.equals(name, ignoreCase = true) } ?: return
        if (existing.quantity > quantity) {
            dao.updateInventoryItem(existing.copy(quantity = existing.quantity - quantity))
        } else {
            dao.deleteInventoryItem(existing)
        }
    }

    // Game Core Operations
    suspend fun startNewLife(name: String, gender: String, countryId: String) {
        dao.clearAllData()

        val country = CountryData.getCountry(countryId)
        val initialCity = country.cities.firstOrNull() ?: "Capital"

        // Create player
        val player = PlayerEntity(
            name = name,
            gender = gender,
            age = 0,
            money = 500L, // Starting money
            debt = 0L,
            countryOfBirth = countryId,
            currentCountry = countryId,
            currentCity = initialCity,
            nobilityStatus = if (Random.nextDouble() < 0.01) "ROYAL" else "COMMONER",
            title = "Commoner",
            healthHeart = 100,
            healthLiver = 100,
            healthLungs = 100,
            healthBrain = 100,
            happiness = 90,
            smarts = Random.nextInt(40, 85),
            looks = Random.nextInt(40, 85),
            athletic = Random.nextInt(30, 80),
            fertility = Random.nextInt(50, 95),
            yearsInPrison = 0,
            criminalRep = 0,
            criminalHeat = 0,
            currentPoliticalOffice = "",
            politicalFunds = 0L,
            approvalRating = 50,
            activePregnancyTrimester = 0,
            spouseId = null,
            isDead = false,
            causeOfDeath = "",
            cryptoBtcOwned = 0.0,
            forexUsdOwned = 0.0
        )
        dao.insertPlayer(player)

        // Generate Parents and Sibling NPCs
        val father = NPCEntity(
            name = "Jack " + name.substringAfter(" "),
            age = Random.nextInt(22, 35),
            relationshipType = "PARENT",
            openness = Random.nextInt(40, 90),
            conscientiousness = Random.nextInt(40, 90),
            extraversion = Random.nextInt(40, 90),
            agreeableness = Random.nextInt(40, 90),
            neuroticism = Random.nextInt(10, 50),
            looks = Random.nextInt(40, 80),
            smarts = Random.nextInt(40, 80),
            happiness = 85,
            health = 90,
            isDead = false,
            trust = 90,
            friendship = 85,
            grudgeMessage = ""
        )
        val mother = NPCEntity(
            name = "Mary " + name.substringAfter(" "),
            age = Random.nextInt(20, 32),
            relationshipType = "PARENT",
            openness = Random.nextInt(40, 90),
            conscientiousness = Random.nextInt(40, 90),
            extraversion = Random.nextInt(40, 90),
            agreeableness = Random.nextInt(40, 90),
            neuroticism = Random.nextInt(10, 50),
            looks = Random.nextInt(40, 80),
            smarts = Random.nextInt(40, 80),
            happiness = 85,
            health = 90,
            isDead = false,
            trust = 90,
            friendship = 85,
            grudgeMessage = ""
        )
        dao.insertNPCs(listOf(father, mother))

        // Preload default stocks
        dao.insertStockMarket(StockMarketEngine.getInitialStocks())

        // Preload default routines
        val defaultRoutines = listOf(
            RoutineTaskEntity("SLEEP", "COMFORT", 8, true),
            RoutineTaskEntity("DIET", "STANDARD", 0, true),
            RoutineTaskEntity("GYM", "NONE", 0, false),
            RoutineTaskEntity("WORK", "STANDARD", 8, true),
            RoutineTaskEntity("CLUB", "NONE", 0, false)
        )
        dao.insertRoutineTasks(defaultRoutines)

        // Preload starting inventory
        val defaultItems = listOf(
            InventoryItemEntity(name = "Instant Ramen", quantity = 3, category = "FOOD", value = 10),
            InventoryItemEntity(name = "Milk Formula", quantity = 2, category = "FOOD", value = 15)
        )
        dao.insertInventoryItems(defaultItems)

        // Initial log
        dao.insertEventLog(
            EventLogEntity(
                age = 0,
                title = "Birth of a Legend",
                description = "You were born as a ${player.nobilityStatus.lowercase()} in $initialCity, $countryId. Your parents are proud.",
                choiceMade = "Began Life"
            )
        )
    }

    suspend fun savePlayer(player: PlayerEntity) {
        dao.insertPlayer(player)
    }

    suspend fun saveNPC(npc: NPCEntity) {
        dao.insertNPC(npc)
    }

    suspend fun deleteNPC(npc: NPCEntity) {
        dao.deleteNPC(npc)
    }

    suspend fun purchaseAsset(asset: AssetEntity, cost: Long) {
        val player = dao.getPlayer() ?: return
        if (player.money >= cost) {
            dao.insertPlayer(player.copy(money = player.money - cost))
            dao.insertAsset(asset)
        }
    }

    suspend fun sellAsset(asset: AssetEntity, payout: Long) {
        val player = dao.getPlayer() ?: return
        dao.insertPlayer(player.copy(money = player.money + payout))
        dao.deleteAsset(asset)
    }

    suspend fun handleEventChoice(choice: GameEventChoice) {
        val player = dao.getPlayer() ?: return
        val statsMap = mutableMapOf<String, Any>()

        // Apply choice effects
        val result = choice.onApply(player, statsMap)
        val newPlayer = result.first
        val sideEffects = result.second

        dao.insertPlayer(newPlayer)

        // Log the choice
        dao.insertEventLog(
            EventLogEntity(
                age = newPlayer.age,
                title = "Choice: " + choice.text,
                description = choice.resultText,
                choiceMade = choice.text
            )
        )

        // Process potential side effects
        if (sideEffects["BABY_BORN"] == true) {
            val geneHealth = sideEffects["BABY_GENETICS_HEALTH"] as? Int ?: 70
            val childTraits = BiologicalEngine.inheritTraits(newPlayer.looks, newPlayer.smarts, geneHealth)
            val childNPC = NPCEntity(
                name = "Junior " + newPlayer.name.substringBefore(" "),
                age = 0,
                relationshipType = "CHILD",
                openness = Random.nextInt(30, 90),
                conscientiousness = Random.nextInt(30, 90),
                extraversion = Random.nextInt(30, 90),
                agreeableness = Random.nextInt(30, 90),
                neuroticism = Random.nextInt(30, 90),
                looks = childTraits.looks,
                smarts = childTraits.smarts,
                happiness = 100,
                health = childTraits.health,
                isDead = false,
                trust = 100,
                friendship = 100,
                grudgeMessage = ""
            )
            dao.insertNPC(childNPC)
            dao.insertEventLog(
                EventLogEntity(
                    age = newPlayer.age,
                    title = "Child Born!",
                    description = "A healthy child was born! Genetics looks: ${childTraits.looks}%, smarts: ${childTraits.smarts}%. They inherit your core traits.",
                    choiceMade = "Celebrated Birth"
                )
            )
        }

        if (sideEffects["ESCAPED"] == true) {
            dao.clearPrisonRecord()
        }
    }

    // Age up the game by one year (The master transaction!)
    suspend fun ageUp(): String {
        var player = dao.getPlayer() ?: return "No active life found."
        val npcs = dao.getNPCs()
        val assets = dao.getAssets()
        val businesses = dao.getBusinesses()
        val prison = dao.getPrisonRecord()
        val stocks = dao.getStockMarket()
        val routines = dao.getRoutineTasks()

        val nextAge = player.age + 1
        var logOutput = "Aged up to $nextAge.\n"

        // 1. Biological Health degradation (Heart, Liver, Lungs, Brain)
        var updatedPlayer = BiologicalEngine.ageUpOrganHealth(player).copy(age = nextAge)

        // Compute routine impacts on health, happiness, smarts, looks, and finances
        val sleepTask = routines.find { it.taskName == "SLEEP" }
        val dietTask = routines.find { it.taskName == "DIET" }
        val gymTask = routines.find { it.taskName == "GYM" }
        val workTask = routines.find { it.taskName == "WORK" }
        val clubTask = routines.find { it.taskName == "CLUB" }

        var healthDelta = 0
        var happinessDelta = 0
        var looksDelta = 0
        var smartsDelta = 0
        var routineExpense = 0L

        // Sleep Analysis
        if (sleepTask?.isEnabled == true) {
            when (sleepTask.intensity) {
                "RAMEN" -> { healthDelta -= 4; happinessDelta -= 6 } // Poor sleep/insomnia
                "COMFORT" -> { healthDelta += 3; happinessDelta += 2 } // Standard 8h
                "VIP" -> { healthDelta += 5; happinessDelta += 5; routineExpense += 300 } // Luxurious bedding/high quality
            }
        }
        
        // Diet Analysis
        if (dietTask?.isEnabled == true) {
            when (dietTask.intensity) {
                "RAMEN" -> { healthDelta -= 8; looksDelta -= 4; routineExpense += 40 }
                "STANDARD" -> { healthDelta += 2; routineExpense += 180 }
                "COMFORT" -> { healthDelta += 6; looksDelta += 5; happinessDelta += 3; routineExpense += 800 } // Organic
                "VIP" -> { healthDelta += 10; looksDelta += 8; happinessDelta += 7; routineExpense += 4000 } // Private Chef/Fine dining
            }
        }

        // Gym Exercise Analysis
        if (gymTask?.isEnabled == true) {
            when (gymTask.intensity) {
                "LIGHT" -> { healthDelta += 3; looksDelta += 2; routineExpense += 80 }
                "MEDIUM" -> { healthDelta += 7; looksDelta += 4; routineExpense += 250 }
                "HARDCORE" -> { healthDelta += 11; looksDelta += 8; routineExpense += 700 }
            }
        }

        // Career Work Intensity Analysis
        var salaryMultiplier = 1.0
        if (workTask?.isEnabled == true) {
            when (workTask.intensity) {
                "SLACK_OFF" -> { salaryMultiplier = 0.6; happinessDelta += 10; smartsDelta -= 1 }
                "STANDARD" -> { salaryMultiplier = 1.0 }
                "OVERTIME" -> { salaryMultiplier = 1.4; happinessDelta -= 10; healthDelta -= 4; smartsDelta += 4 }
            }
        }

        // Nightclub Leisure Analysis
        if (clubTask?.isEnabled == true) {
            when (clubTask.intensity) {
                "DIVE_BAR" -> { happinessDelta += 7; healthDelta -= 3; routineExpense += 120 }
                "VIP" -> { happinessDelta += 18; looksDelta += 2; healthDelta -= 5; routineExpense += 1200 }
            }
        }

        // Apply Routine Deltas
        updatedPlayer = updatedPlayer.copy(
            healthHeart = (updatedPlayer.healthHeart + healthDelta).coerceIn(10, 100),
            happiness = (updatedPlayer.happiness + happinessDelta).coerceIn(0, 100),
            looks = (updatedPlayer.looks + looksDelta).coerceIn(0, 100),
            smarts = (updatedPlayer.smarts + smartsDelta).coerceIn(0, 100)
        )

        // Autonomous NPC Lifecycle (Social Feed Engine)
        val socialFeedBuilder = StringBuilder()
        val updatedNPCs = npcs.map { npc ->
            if (npc.isDead) return@map npc
            
            val npcAge = npc.age + 1
            var npcDead = false
            var cause = ""
            var friendshipDelta = -4 // relational decay
            
            val r = Random.nextDouble()
            var eventTitle = ""
            var eventDesc = ""
            
            if (npcAge > 82 && Random.nextDouble() < (npcAge - 82) * 0.08) {
                npcDead = true
                cause = "Old Age"
                eventTitle = "Social Loss"
                eventDesc = "Your close contact ${npc.name} (${npc.relationshipType}) sadly passed away from old age at age $npcAge."
            } else if (r < 0.10) {
                val jobs = listOf("Senior Architect", "Creative Designer", "Barista", "Financial Officer", "Marketing Rep").random()
                eventTitle = "Social Career"
                eventDesc = "${npc.name} started a new position as a $jobs!"
            } else if (r < 0.18 && npc.relationshipType == "FRIEND" && npcAge in 20..38) {
                eventTitle = "Social Marriage"
                eventDesc = "${npc.name} got married to their romantic partner! You sent a congratulatory gift."
            } else if (r < 0.25 && npcAge in 18..43) {
                eventTitle = "Social Birth"
                eventDesc = "${npc.name} celebrated the arrival of a healthy, beautiful newborn child!"
            }
            
            if (eventTitle.isNotEmpty()) {
                socialFeedBuilder.append("- $eventDesc\n")
                dao.insertEventLog(
                    EventLogEntity(
                        age = nextAge,
                        title = eventTitle,
                        description = eventDesc,
                        choiceMade = "Read Social Feed"
                    )
                )
            }
            
            npc.copy(
                age = npcAge,
                isDead = npcDead,
                friendship = (npc.friendship + friendshipDelta).coerceIn(0, 100)
            )
        }
        dao.insertNPCs(updatedNPCs)

        // Check for natural or organ failure death
        if (updatedPlayer.healthHeart <= 10 || updatedPlayer.healthBrain <= 10 || (nextAge > 75 && Random.nextDouble() < (nextAge - 75) * 0.05)) {
            val deathCause = when {
                updatedPlayer.healthHeart <= 10 -> "Cardiac Arrest"
                updatedPlayer.healthBrain <= 10 -> "Stroke"
                else -> "Old Age"
            }
            updatedPlayer = updatedPlayer.copy(isDead = true, causeOfDeath = deathCause)
            dao.insertPlayer(updatedPlayer)
            dao.insertEventLog(
                EventLogEntity(
                    age = nextAge,
                    title = "The Journey Ends",
                    description = "You passed away from $deathCause at age $nextAge.",
                    choiceMade = "Rest in Peace"
                )
            )
            return "DEATH:$deathCause"
        }

        // 2. Financial simulation
        val country = CountryData.getCountry(updatedPlayer.currentCountry)
        
        // Income from career / business
        var annualSalary = 0L
        if (updatedPlayer.age in 18..65 && updatedPlayer.yearsInPrison == 0) {
            // Base salary based on smarts, adjusted by work intensity
            annualSalary = (30000L * (updatedPlayer.smarts / 50.0) * salaryMultiplier).toLong()
            if (updatedPlayer.currentPoliticalOffice.isNotEmpty()) {
                annualSalary += 120000L // Political salary addition
            }
        }

        // Subtract tax
        val taxPaid = (annualSalary * country.taxRate).toLong()
        val netSalary = annualSalary - taxPaid

        // Maintain assets
        var maintenanceCost = 0L
        var rentRevenue = 0L
        assets.forEach { asset ->
            maintenanceCost += asset.maintenanceCost
            if (asset.currentTenantName.isNotEmpty()) {
                rentRevenue += asset.rentAmount
            }
        }

        val netCashFlow = netSalary + rentRevenue - maintenanceCost - routineExpense
        var newMoney = updatedPlayer.money + netCashFlow
        if (newMoney < 0) {
            // Accumulate debt
            updatedPlayer = updatedPlayer.copy(debt = updatedPlayer.debt + Math.abs(newMoney))
            newMoney = 0L
        }

        updatedPlayer = updatedPlayer.copy(money = newMoney)

        // 3. Prison sentence progress
        if (updatedPlayer.yearsInPrison > 0) {
            val sentenceLeft = updatedPlayer.yearsInPrison - 1
            updatedPlayer = updatedPlayer.copy(yearsInPrison = sentenceLeft)
            if (sentenceLeft == 0) {
                dao.clearPrisonRecord()
                logOutput += "Released from prison! You are now a free civilian.\n"
                dao.insertEventLog(
                    EventLogEntity(
                        age = nextAge,
                        title = "Freedom Reclaimed",
                        description = "You walked out of the prison gates after serving your time.",
                        choiceMade = "Civic Return"
                    )
                )
            } else {
                prison?.let {
                    dao.insertPrisonRecord(it.copy(sentenceYearsLeft = sentenceLeft))
                }
            }
        }

        // 4. Pregnancy Trimester Progress
        if (updatedPlayer.activePregnancyTrimester > 0) {
            val nextTrimester = updatedPlayer.activePregnancyTrimester + 1
            if (nextTrimester > 3) {
                // Time to give birth!
                updatedPlayer = updatedPlayer.copy(activePregnancyTrimester = 0)
                // Generate child traits
                val isFemalePlayer = updatedPlayer.gender.equals("Female", ignoreCase = true)
                val cTraits = BiologicalEngine.inheritTraits(updatedPlayer.looks, updatedPlayer.smarts, if (isFemalePlayer) updatedPlayer.healthHeart else 90)
                
                // Complications check during birth (C-section or natural)
                val hasComplications = Random.nextDouble() < 0.15
                val maternalHealthHit = if (hasComplications && isFemalePlayer) Random.nextInt(15, 30) else 0
                
                if (maternalHealthHit > 0) {
                    updatedPlayer = updatedPlayer.copy(
                        healthHeart = (updatedPlayer.healthHeart - maternalHealthHit).coerceAtLeast(10),
                        happiness = (updatedPlayer.happiness - 10).coerceAtLeast(0)
                    )
                }

                val newborn = NPCEntity(
                    name = "Baby " + updatedPlayer.name.substringBefore(" "),
                    age = 0,
                    relationshipType = "CHILD",
                    openness = Random.nextInt(30, 95),
                    conscientiousness = Random.nextInt(30, 95),
                    extraversion = Random.nextInt(30, 95),
                    agreeableness = Random.nextInt(30, 95),
                    neuroticism = Random.nextInt(30, 95),
                    looks = cTraits.looks,
                    smarts = cTraits.smarts,
                    happiness = 100,
                    health = cTraits.health,
                    isDead = false,
                    trust = 100,
                    friendship = 100,
                    grudgeMessage = ""
                )
                dao.insertNPC(newborn)
                
                val logTitle = if (hasComplications) "Delivery: Emergency C-Section" else "Delivery: Successful Birth"
                val logDesc = if (isFemalePlayer) {
                    if (hasComplications) {
                        "An emergency C-section was required due to labor complications. You suffered physical exhaustion and health setbacks, but you gave birth to a healthy baby child! Genetics looks: ${cTraits.looks}%, smarts: ${cTraits.smarts}%."
                    } else {
                        "Labor was long but successful! You naturally delivered a beautiful, healthy baby into the world. Genetics looks: ${cTraits.looks}%, smarts: ${cTraits.smarts}%."
                    }
                } else {
                    if (hasComplications) {
                        "Your partner had labor complications requiring an emergency C-section. She is recovering well. You welcomed a healthy baby child! Genetics looks: ${cTraits.looks}%, smarts: ${cTraits.smarts}%."
                    } else {
                        "Your partner successfully gave birth to a beautiful, healthy baby child after smooth natural labor. Genetics looks: ${cTraits.looks}%, smarts: ${cTraits.smarts}%."
                    }
                }

                logOutput += "A child was born!\n"
                dao.insertEventLog(
                    EventLogEntity(
                        age = nextAge,
                        title = logTitle,
                        description = logDesc,
                        choiceMade = "Welcomed Child"
                    )
                )
            } else {
                updatedPlayer = updatedPlayer.copy(activePregnancyTrimester = nextTrimester)
                
                val isFemale = updatedPlayer.gender.equals("Female", ignoreCase = true)
                val trimesterTitle = "Pregnancy: Trimester $nextTrimester"
                val trimesterDesc = when (nextTrimester) {
                    2 -> if (isFemale) {
                        "Trimester 2: You passed your anatomy scan ultrasound! The fetus shows healthy skeletal structures. You have experienced mild morning sickness, and you feel the first active flutters of life inside you."
                    } else {
                        "Trimester 2: Your partner underwent her anatomy scan and ultrasound. The baby is developing beautifully, and she felt the first active kicks!"
                    }
                    3 -> if (isFemale) {
                        "Trimester 3: You are feeling frequent Braxton Hicks contractions. Your nesting instinct is high, and your body is fully preparing for hospital delivery."
                    } else {
                        "Trimester 3: Your partner is experiencing Braxton Hicks contractions and back pain. You are helping her assemble the crib as she prepares for labor."
                    }
                    else -> ""
                }
                
                if (trimesterDesc.isNotEmpty()) {
                    dao.insertEventLog(
                        EventLogEntity(
                            age = nextAge,
                            title = trimesterTitle,
                            description = trimesterDesc,
                            choiceMade = "Prepared for Birth"
                        )
                    )
                }
                logOutput += "Pregnancy progresses to trimester $nextTrimester.\n"
            }
        }

        // 5. NPC ages and social states are already ticked in the social feed simulator above.

        // 6. Tick Stock prices
        val updatedStocks = StockMarketEngine.tickMarket(stocks)
        dao.insertStockMarket(updatedStocks)

        // 7. Options Settlement, Margin Calls & speculative positions check
        var portfolioLongValue = 0.0
        var portfolioShortValue = 0.0
        updatedStocks.forEach { stock ->
            if (stock.sharesOwned > 0) {
                portfolioLongValue += stock.sharesOwned * stock.price
            } else if (stock.sharesOwned < 0) {
                portfolioShortValue += -stock.sharesOwned * stock.price
            }
        }

        var currentMoney = updatedPlayer.money.toDouble()
        var currentDebt = updatedPlayer.debt.toDouble()

        // Settle pending options from AssetEntity
        val activeOptions = assets.filter { it.type == "OPTION_CALL" || it.type == "OPTION_PUT" }
        activeOptions.forEach { option ->
            val symbol = option.currentTenantName
            val quantity = option.maintenanceCost // quantity
            val strikePrice = option.quality.toDouble() // strike price
            val stock = updatedStocks.find { it.symbol == symbol }
            
            if (stock != null) {
                val payout = if (option.type == "OPTION_CALL") {
                    if (stock.price > strikePrice) (stock.price - strikePrice) * quantity else 0.0
                } else {
                    if (stock.price < strikePrice) (strikePrice - stock.price) * quantity else 0.0
                }
                
                if (payout > 0) {
                    currentMoney += payout
                    dao.insertEventLog(
                        EventLogEntity(
                            age = nextAge,
                            title = "Option Expired in the Money!",
                            description = "Your option contract (${option.name}) expired. Settle price: $${stock.price}. You exercised the contract and pocketed a leveraged payout of $${payout.toLong()}.",
                            choiceMade = "Collected Payout"
                        )
                    )
                } else {
                    dao.insertEventLog(
                        EventLogEntity(
                            age = nextAge,
                            title = "Option Expired Worthless",
                            description = "Your option contract (${option.name}) expired out of the money. Settle price: $${stock.price}, strike price: $strikePrice. The option is worthless, and you lost the premium paid.",
                            choiceMade = "Option Expired"
                        )
                    )
                }
            }
            dao.deleteAsset(option)
        }

        // Net Worth and Bankruptcy Check
        val netWorth = currentMoney + portfolioLongValue - portfolioShortValue - currentDebt
        if (netWorth < 0) {
            // Force Bankruptcy!
            currentMoney = 0.0
            currentDebt = 0.0
            updatedPlayer = updatedPlayer.copy(
                money = 0L,
                debt = 0L,
                happiness = (updatedPlayer.happiness - 50).coerceAtLeast(0)
            )
            // Liquidate all stocks
            val liquidatedStocks = updatedStocks.map { it.copy(sharesOwned = 0) }
            dao.insertStockMarket(liquidatedStocks)
            // Liquidate all standard assets
            assets.forEach { dao.deleteAsset(it) }
            
            dao.insertEventLog(
                EventLogEntity(
                    age = nextAge,
                    title = "BANKRUPTCY DECLARED",
                    description = "Your speculative investments, short sales, or margin positions collapsed. With a negative net worth of $${netWorth.toLong()}, the creditors dragged you into bankruptcy, liquidating all stock holdings and physical assets to clear your debts.",
                    choiceMade = "Declared Bankruptcy"
                )
            )
        } else {
            // Margin Call check: If debt (margin debt) exists and is higher than 70% of long portfolio value (maintenance margin)
            if (currentDebt > 0 && portfolioLongValue < currentDebt * 1.30) {
                // Margin Call liquidation
                val debtRepaid = (portfolioLongValue * 0.50).coerceAtMost(currentDebt)
                currentDebt -= debtRepaid
                
                // Liquidate 50% of all stock holdings
                val liquidatedStocks = updatedStocks.map { stock ->
                    if (stock.sharesOwned > 0) {
                        stock.copy(sharesOwned = stock.sharesOwned / 2)
                    } else stock
                }
                dao.insertStockMarket(liquidatedStocks)
                
                updatedPlayer = updatedPlayer.copy(
                    money = currentMoney.toLong(),
                    debt = currentDebt.toLong(),
                    happiness = (updatedPlayer.happiness - 20).coerceAtLeast(0)
                )
                
                dao.insertEventLog(
                    EventLogEntity(
                        age = nextAge,
                        title = "MARGIN CALL EXECUTED",
                        description = "Your collateral value fell below the maintenance margin (1.3x). The brokerage firm forcefully liquidated 50% of your long stock positions to repay $${debtRepaid.toLong()} of your margin loan.",
                        choiceMade = "Liquidated"
                    )
                )
            } else {
                updatedPlayer = updatedPlayer.copy(
                    money = currentMoney.toLong(),
                    debt = currentDebt.toLong()
                )
            }
        }

        // Save updated state
        dao.insertPlayer(updatedPlayer)

        // Log age progress
        dao.insertEventLog(
            EventLogEntity(
                age = nextAge,
                title = "Passed Another Year",
                description = "You turned $nextAge. Net income: $netCashFlow. Tax Paid: $taxPaid. Heart quality: ${updatedPlayer.healthHeart}%.",
                choiceMade = "Aged Up"
            )
        )

        return logOutput
    }

    suspend fun buyStocks(symbol: String, quantity: Long) {
        val player = dao.getPlayer() ?: return
        val stocks = dao.getStockMarket()
        val stock = stocks.find { it.symbol == symbol } ?: return
        val cost = (stock.price * quantity).toLong()

        if (player.money >= cost) {
            dao.insertPlayer(player.copy(money = player.money - cost))
            dao.insertStockMarket(stocks.map {
                if (it.symbol == symbol) it.copy(sharesOwned = it.sharesOwned + quantity) else it
            })
        }
    }

    suspend fun sellStocks(symbol: String, quantity: Long) {
        val player = dao.getPlayer() ?: return
        val stocks = dao.getStockMarket()
        val stock = stocks.find { it.symbol == symbol } ?: return
        if (stock.sharesOwned >= quantity) {
            val payout = (stock.price * quantity).toLong()
            dao.insertPlayer(player.copy(money = player.money + payout))
            dao.insertStockMarket(stocks.map {
                if (it.symbol == symbol) it.copy(sharesOwned = it.sharesOwned - quantity) else it
            })
        }
    }

    suspend fun buyCallOption(symbol: String, quantity: Long, strikePrice: Double, premium: Double) {
        val player = dao.getPlayer() ?: return
        val cost = (premium * quantity).toLong()
        if (player.money >= cost) {
            dao.insertPlayer(player.copy(money = player.money - cost))
            dao.insertAsset(
                AssetEntity(
                    name = "$symbol Call @ $strikePrice",
                    type = "OPTION_CALL",
                    value = cost,
                    maintenanceCost = quantity, // store quantity in maintenanceCost
                    country = player.currentCountry,
                    currentTenantName = symbol, // store symbol in currentTenantName
                    rentAmount = 0L,
                    quality = strikePrice.toInt() // store strikePrice in quality
                )
            )
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Bought Call Option",
                    description = "Purchased a leveraged option contract: $quantity shares of $symbol Call at strike price of $strikePrice. Total premium: $$cost.",
                    choiceMade = "Leveraged Call"
                )
            )
        }
    }

    suspend fun buyPutOption(symbol: String, quantity: Long, strikePrice: Double, premium: Double) {
        val player = dao.getPlayer() ?: return
        val cost = (premium * quantity).toLong()
        if (player.money >= cost) {
            dao.insertPlayer(player.copy(money = player.money - cost))
            dao.insertAsset(
                AssetEntity(
                    name = "$symbol Put @ $strikePrice",
                    type = "OPTION_PUT",
                    value = cost,
                    maintenanceCost = quantity, // store quantity in maintenanceCost
                    country = player.currentCountry,
                    currentTenantName = symbol, // store symbol in currentTenantName
                    rentAmount = 0L,
                    quality = strikePrice.toInt() // store strikePrice in quality
                )
            )
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Bought Put Option",
                    description = "Purchased a leveraged option contract: $quantity shares of $symbol Put at strike price of $strikePrice. Total premium: $$cost.",
                    choiceMade = "Leveraged Put"
                )
            )
        }
    }

    suspend fun shortStocks(symbol: String, quantity: Long) {
        val player = dao.getPlayer() ?: return
        val stocks = dao.getStockMarket()
        val stock = stocks.find { it.symbol == symbol } ?: return
        val proceeds = (stock.price * quantity).toLong()

        dao.insertPlayer(player.copy(money = player.money + proceeds))
        dao.insertStockMarket(stocks.map {
            if (it.symbol == symbol) it.copy(sharesOwned = it.sharesOwned - quantity) else it
        })
        dao.insertEventLog(
            EventLogEntity(
                age = player.age,
                title = "Shorted Stock: $symbol",
                description = "Borrowed and sold $quantity shares of $symbol at $$stock.price. Proceeds of $$proceeds added to cash, establishing a short position.",
                choiceMade = "Shorted $symbol"
            )
        )
    }

    suspend fun coverShort(symbol: String, quantity: Long) {
        val player = dao.getPlayer() ?: return
        val stocks = dao.getStockMarket()
        val stock = stocks.find { it.symbol == symbol } ?: return
        val cost = (stock.price * quantity).toLong()

        if (player.money >= cost) {
            dao.insertPlayer(player.copy(money = player.money - cost))
            dao.insertStockMarket(stocks.map {
                if (it.symbol == symbol) it.copy(sharesOwned = it.sharesOwned + quantity) else it
            })
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Covered Short: $symbol",
                    description = "Bought back $quantity shares of $symbol at $$stock.price for a total of $$cost to cover your short position.",
                    choiceMade = "Covered $symbol"
                )
            )
        }
    }

    suspend fun borrowOnMargin(amount: Long) {
        val player = dao.getPlayer() ?: return
        dao.insertPlayer(player.copy(
            money = player.money + amount,
            debt = player.debt + amount
        ))
        dao.insertEventLog(
            EventLogEntity(
                age = player.age,
                title = "Margin Loan Approved",
                description = "Borrowed $$amount on margin. Your account cash increased, and $$amount has been added to your total debt load.",
                choiceMade = "Borrowed Cash"
            )
        )
    }

    suspend fun repayMargin(amount: Long) {
        val player = dao.getPlayer() ?: return
        val pay = Math.min(amount, player.debt)
        if (player.money >= pay) {
            dao.insertPlayer(player.copy(
                money = player.money - pay,
                debt = player.debt - pay
            ))
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Paid Off Margin Loan",
                    description = "Repaid $$pay of your outstanding margin/debt liabilities.",
                    choiceMade = "Repaid Margin"
                )
            )
        }
    }

    suspend fun travelTo(countryId: String, city: String) {
        val player = dao.getPlayer() ?: return
        val cost = WorldMapEngine.getTravelCost(player.currentCountry, countryId)
        if (player.money >= cost) {
            val (detained, message) = WorldMapEngine.runCustomsInspection(player)
            if (detained) {
                // Customs questioning reduces happiness and smarts
                dao.insertPlayer(player.copy(
                    money = (player.money - cost / 2), // lost travel booking
                    happiness = (player.happiness - 15).coerceAtLeast(0)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Detained at Border Control",
                        description = message,
                        choiceMade = "Questioned"
                    )
                )
            } else {
                dao.insertPlayer(player.copy(
                    money = player.money - cost,
                    currentCountry = countryId,
                    currentCity = city,
                    happiness = (player.happiness + 5).coerceAtMost(100)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Traveled to $city, $countryId",
                        description = "You boarded an international flight and passed immigration smoothly.",
                        choiceMade = "Immigrated"
                    )
                )
            }
        }
    }

    suspend fun commitPettyCrime() {
        val player = dao.getPlayer() ?: return
        val detectionChance = 0.35
        val loot = Random.nextLong(100, 800)
        
        if (Random.nextDouble() < detectionChance) {
            // Caught!
            val tier = LogicGateValidator.getCriminalTier(player.age)
            val sentence = if (tier == CriminalTier.JUVENILE_COUNSELING) 0 else 1
            
            val updatedPlayer = player.copy(
                yearsInPrison = sentence,
                criminalHeat = (player.criminalHeat + 25).coerceAtMost(100),
                happiness = (player.happiness - 30).coerceAtLeast(0)
            )
            dao.insertPlayer(updatedPlayer)
            
            if (sentence > 0) {
                dao.insertPrisonRecord(
                    PrisonRecordEntity(
                        cellNumber = "Cell 10" + Random.nextInt(1, 9),
                        cellmateName = "Slash Gordon",
                        prisonGang = "NONE",
                        jobName = if (tier == CriminalTier.JUVENILE_DETENTION) "School Work" else "Laundry Worker",
                        sentenceYearsLeft = sentence,
                        behaviorScore = 100
                    )
                )
            }
            
            val logTitle = when (tier) {
                CriminalTier.JUVENILE_COUNSELING -> "Caught: Shoplifting (Juvenile Counseling)"
                CriminalTier.JUVENILE_DETENTION -> "Caught: Shoplifting (Juvenile Detention)"
                CriminalTier.ADULT_PRISON -> "Caught: Shoplifting"
            }
            
            val logDesc = when (tier) {
                CriminalTier.JUVENILE_COUNSELING -> "A store clerk caught you stealing candy. Because you are under 10 years old, you were released to your parents after receiving intensive Juvenile Counseling."
                CriminalTier.JUVENILE_DETENTION -> "A store clerk noticed you stuffing high-end perfumes in your jacket. The police arrested you. You are sentenced to 1 year in Juvenile Detention."
                CriminalTier.ADULT_PRISON -> "A store clerk noticed you stuffing high-end perfumes in your jacket. The local police arrested you immediately. Sentence: 1 year in prison."
            }

            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = logTitle,
                    description = logDesc,
                    choiceMade = if (sentence > 0) "Locked Up" else "Counseled"
                )
            )
        } else {
            dao.insertPlayer(player.copy(
                money = player.money + loot,
                criminalRep = (player.criminalRep + 5).coerceAtMost(100),
                criminalHeat = (player.criminalHeat + 5).coerceAtMost(100)
            ))
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Successful Shoplifting",
                    description = "You stole luxury perfumes and flipped them for $loot in the alleyway.",
                    choiceMade = "Flipped Goods"
                )
            )
        }
    }

    suspend fun commitAutoTheft() {
        val player = dao.getPlayer() ?: return
        val detectionChance = 0.50
        val loot = Random.nextLong(5000, 18000)
        
        if (Random.nextDouble() < detectionChance) {
            // Caught!
            val tier = LogicGateValidator.getCriminalTier(player.age)
            val sentence = if (tier == CriminalTier.JUVENILE_COUNSELING) 0 else 3
            
            val updatedPlayer = player.copy(
                yearsInPrison = sentence,
                criminalHeat = (player.criminalHeat + 40).coerceAtMost(100),
                happiness = (player.happiness - 40).coerceAtLeast(0)
            )
            dao.insertPlayer(updatedPlayer)
            
            if (sentence > 0) {
                dao.insertPrisonRecord(
                    PrisonRecordEntity(
                        cellNumber = "Cell 20" + Random.nextInt(1, 9),
                        cellmateName = "Mugger Mick",
                        prisonGang = "NONE",
                        jobName = if (tier == CriminalTier.JUVENILE_DETENTION) "Juvenile Workshop" else "Metal Shop Assistant",
                        sentenceYearsLeft = sentence,
                        behaviorScore = 100
                    )
                )
            }
            
            val logTitle = when (tier) {
                CriminalTier.JUVENILE_COUNSELING -> "Caught: Auto Theft (Juvenile Counseling)"
                CriminalTier.JUVENILE_DETENTION -> "Caught: Grand Theft Auto (Juvenile Detention)"
                CriminalTier.ADULT_PRISON -> "Caught: Grand Theft Auto"
            }
            
            val logDesc = when (tier) {
                CriminalTier.JUVENILE_COUNSELING -> "You were caught trying to hotwire a scooter. Being under 10, the police sent you home with deep Juvenile Counseling and parent supervision."
                CriminalTier.JUVENILE_DETENTION -> "While hotwiring a sports car, you were caught. Because you are under 18, you are sentenced to 3 years in Juvenile Detention."
                CriminalTier.ADULT_PRISON -> "While hotwiring a sports car, the tracking tracker alerted police. You were boxed in and arrested. Sentence: 3 years in prison."
            }

            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = logTitle,
                    description = logDesc,
                    choiceMade = if (sentence > 0) "Arrested" else "Counseled"
                )
            )
        } else {
            dao.insertPlayer(player.copy(
                money = player.money + loot,
                criminalRep = (player.criminalRep + 15).coerceAtMost(100),
                criminalHeat = (player.criminalHeat + 15).coerceAtMost(100)
            ))
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Stole Sports Car",
                    description = "You hotwired a beautiful sports car, changed the serial plate, and sold it to a fence for $loot.",
                    choiceMade = "Sold Car"
                )
            )
        }
    }

    suspend fun participateInIVF() {
        val player = dao.getPlayer() ?: return
        val cost = 12000L
        if (player.money >= cost) {
            val canConceiveSelf = player.gender.equals("Female", ignoreCase = true) && LogicGateValidator.canConceive(player)
            val canConceivePartner = player.gender.equals("Male", ignoreCase = true) && player.age >= 14
            
            if (!canConceiveSelf && !canConceivePartner) {
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "IVF Denied",
                        description = "The fertility clinic rejected your request. You do not meet the biological age requirements for reproductive assistance.",
                        choiceMade = "Consulted Clinic"
                    )
                )
                return
            }

            // If male, sperm quality determines success
            val successChance = if (player.gender.equals("Male", ignoreCase = true)) {
                LogicGateValidator.getSpermQuality(player) / 100.0
            } else {
                0.80 // High success for young female IVF
            }

            if (Random.nextDouble() < successChance) {
                dao.insertPlayer(player.copy(
                    money = player.money - cost,
                    activePregnancyTrimester = 1,
                    happiness = (player.happiness + 15).coerceAtMost(100)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Initiated IVF Procedure (Success)",
                        description = "You spent $12,000 at a premium clinic. The micro-fertilization process was fully successful, and the pregnancy has been successfully induced!",
                        choiceMade = "Induced Pregnancy"
                    )
                )
            } else {
                dao.insertPlayer(player.copy(
                    money = player.money - cost,
                    happiness = (player.happiness - 15).coerceAtLeast(0)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Initiated IVF Procedure (Failed)",
                        description = "Despite spending $12,000, the IVF implantation procedure did not take. The doctors cite sperm quality or age-related viability issues.",
                        choiceMade = "Grieved"
                    )
                )
            }
        }
    }

    suspend fun attemptConception() {
        val player = dao.getPlayer() ?: return
        
        val canConceiveSelf = player.gender.equals("Female", ignoreCase = true) && LogicGateValidator.canConceive(player)
        val canConceivePartner = player.gender.equals("Male", ignoreCase = true) && player.age >= 14
        
        if (!canConceiveSelf && !canConceivePartner) {
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Attempted Conception",
                    description = "You tried to conceive, but biologically your body is not within its reproductive window.",
                    choiceMade = "Tried"
                )
            )
            return
        }

        val baseChance = player.fertility / 100.0
        val qualityModifier = if (player.gender.equals("Male", ignoreCase = true)) {
            LogicGateValidator.getSpermQuality(player) / 100.0
        } else {
            1.0
        }
        
        val totalChance = baseChance * qualityModifier
        if (Random.nextDouble() < totalChance) {
            dao.insertPlayer(player.copy(
                activePregnancyTrimester = 1,
                happiness = (player.happiness + 15).coerceAtMost(100)
            ))
            val desc = if (player.gender.equals("Female", ignoreCase = true)) {
                "Congratulations! You have successfully conceived a baby. Trimester 1 has officially begun."
            } else {
                "Congratulations! Your partner has successfully conceived a baby. Trimester 1 of her pregnancy has begun."
            }
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Conceived Naturally!",
                    description = desc,
                    choiceMade = "Celebrate"
                )
            )
        } else {
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Attempted Conception",
                    description = "You tried to conceive naturally, but the fertility markers were too low. No conception occurred.",
                    choiceMade = "Try Again"
                )
            )
        }
    }

    suspend fun setPrisonJob(jobName: String) {
        val record = dao.getPrisonRecord() ?: return
        dao.insertPrisonRecord(record.copy(jobName = jobName))
    }

    suspend fun joinPrisonGang(gangName: String) {
        val record = dao.getPrisonRecord() ?: return
        val player = dao.getPlayer() ?: return
        dao.insertPrisonRecord(record.copy(prisonGang = gangName))
        dao.insertEventLog(
            EventLogEntity(
                age = player.age,
                title = "Joined Gang: $gangName",
                description = "You completed your initiation rites and joined the $gangName. You are now protected from standard inmate violence in the yard.",
                choiceMade = "Initiated"
            )
        )
    }

    suspend fun buyPrisonCommissaryItem(itemName: String, cost: Int) {
        val record = dao.getPrisonRecord() ?: return
        val player = dao.getPlayer() ?: return
        if (record.behaviorScore >= cost) {
            dao.insertPrisonRecord(record.copy(behaviorScore = record.behaviorScore - cost))
            dao.insertAsset(
                AssetEntity(
                    name = itemName,
                    type = "PRISON_ITEM",
                    value = cost.toLong(),
                    maintenanceCost = 0L,
                    country = player.currentCountry,
                    currentTenantName = "",
                    rentAmount = 0L,
                    quality = 100
                )
            )
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Commissary Purchase: $itemName",
                    description = "You purchased $itemName from the prison black market for $cost commissary credits.",
                    choiceMade = "Acquired $itemName"
                )
            )
        }
    }

    suspend fun interactWithCellmateAction(actionType: String) {
        val player = dao.getPlayer() ?: return
        val record = dao.getPrisonRecord() ?: return
        if (actionType == "SOCIALIZE") {
            dao.insertPlayer(player.copy(
                happiness = (player.happiness + 10).coerceAtMost(100)
            ))
            dao.insertEventLog(
                EventLogEntity(
                    age = player.age,
                    title = "Socialized with Cellmate",
                    description = "You shared stories and laughed with your cellmate, ${record.cellmateName}, building camaraderie.",
                    choiceMade = "Bonded"
                )
            )
        } else if (actionType == "EXTORT") {
            if (Random.nextDouble() < 0.65) {
                // Success
                dao.insertPrisonRecord(record.copy(behaviorScore = record.behaviorScore + 25))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Extorted Cellmate (Success)",
                        description = "You cornered ${record.cellmateName} and forcefully claimed their commissary credits. +25 credits added to your behavior index.",
                        choiceMade = "Extorted"
                    )
                )
            } else {
                // Failure, beat up
                dao.insertPlayer(player.copy(
                    healthHeart = (player.healthHeart - 20).coerceAtLeast(0),
                    healthBrain = (player.healthBrain - 15).coerceAtLeast(0),
                    happiness = (player.happiness - 15).coerceAtLeast(0)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Extorted Cellmate (Failed)",
                        description = "${record.cellmateName} fought back furiously, beating you to the ground. You suffered physical injuries in the cellblock brawl.",
                        choiceMade = "Lost Fight"
                    )
                )
            }
        }
    }

    suspend fun attemptPrisonEscapePlans(planType: String) {
        val player = dao.getPlayer() ?: return
        val record = dao.getPrisonRecord() ?: return
        val assetsList = dao.getAssets()
        
        val hasShank = assetsList.any { it.name == "Shank" && it.type == "PRISON_ITEM" }
        val hasCigarettes = assetsList.any { it.name == "Cigarettes" && it.type == "PRISON_ITEM" }

        if (planType == "TUNNEL") {
            val baseChance = 0.12
            val modifier = if (hasShank) 0.25 else 0.0
            val successChance = baseChance + modifier
            
            if (hasShank) {
                val shankItem = assetsList.find { it.name == "Shank" && it.type == "PRISON_ITEM" }
                if (shankItem != null) dao.deleteAsset(shankItem)
            }

            if (Random.nextDouble() < successChance) {
                dao.insertPlayer(player.copy(
                    yearsInPrison = 0,
                    criminalHeat = 95,
                    happiness = (player.happiness + 30).coerceAtMost(100)
                ))
                dao.clearPrisonRecord()
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "PRISON ESCAPE: TUNNEL RUN",
                        description = "Using your resources, you crawled through a narrow tunnel during the 2 AM shift and breached the perimeter fence! You are a free convict but criminal heat is high.",
                        choiceMade = "Escaped"
                    )
                )
            } else {
                dao.insertPlayer(player.copy(
                    yearsInPrison = player.yearsInPrison + 3,
                    happiness = (player.happiness - 20).coerceAtLeast(0)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "ESCAPE FAILED: Caught in Yard",
                        description = "The guards spotted you trying to tunnel out. You were dragged to solitary confinement and +3 years was added to your sentence.",
                        choiceMade = "Caught"
                    )
                )
            }
        } else if (planType == "BRIBE") {
            var canBribe = false
            if (hasCigarettes) {
                val cigsItem = assetsList.find { it.name == "Cigarettes" && it.type == "PRISON_ITEM" }
                if (cigsItem != null) {
                    dao.deleteAsset(cigsItem)
                    canBribe = true
                }
            } else if (player.money >= 500) {
                dao.insertPlayer(player.copy(money = player.money - 500))
                canBribe = true
            }

            if (!canBribe) {
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Bribe Attempt Aborted",
                        description = "You don't have Cigarettes or $500 cash to bribe the night officer.",
                        choiceMade = "Aborted"
                    )
                )
                return
            }

            if (Random.nextDouble() < 0.60) {
                dao.insertPlayer(player.copy(
                    yearsInPrison = 0,
                    criminalHeat = 95,
                    happiness = (player.happiness + 30).coerceAtMost(100)
                ))
                dao.clearPrisonRecord()
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "PRISON ESCAPE: Guard Bribed",
                        description = "The guard accepted your bribe, left the side-door unlocked, and looked the other way. You slipped into the night!",
                        choiceMade = "Escaped"
                    )
                )
            } else {
                dao.insertPlayer(player.copy(
                    yearsInPrison = player.yearsInPrison + 3,
                    happiness = (player.happiness - 20).coerceAtLeast(0)
                ))
                dao.insertEventLog(
                    EventLogEntity(
                        age = player.age,
                        title = "Bribe Failed: Guards Trapped You",
                        description = "The officer took your bribe but locked you in anyway, reporting you to the warden. Sentence extended by 3 years.",
                        choiceMade = "Caught"
                    )
                )
            }
        }
    }
}
