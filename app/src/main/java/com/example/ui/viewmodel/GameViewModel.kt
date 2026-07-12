package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.GameRepository
import com.example.domain.engine.EventEngine
import com.example.domain.models.GameEvent
import com.example.domain.models.GameEventChoice
import com.example.domain.models.GameUiState
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(application)

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        observeState()
    }

    private fun observeState() {
        viewModelScope.launch {
            combine(
                repository.getPlayerFlow(),
                repository.getNPCsFlow(),
                repository.getAssetsFlow(),
                repository.getSkillsFlow(),
                repository.getHealthRecordsFlow(),
                repository.getEventLogsFlow(),
                repository.getStockMarketFlow(),
                repository.getBusinessesFlow(),
                repository.getPrisonRecordFlow(),
                repository.getPoliticalOfficesFlow(),
                repository.getInventoryItemsFlow(),
                repository.getRoutineTasksFlow()
            ) { array ->
                val player = array[0] as? PlayerEntity
                val npcs = array[1] as? List<NPCEntity> ?: emptyList()
                val assets = array[2] as? List<AssetEntity> ?: emptyList()
                val skills = array[3] as? List<SkillEntity> ?: emptyList()
                val healthRecords = array[4] as? List<HealthRecordEntity> ?: emptyList()
                val logs = array[5] as? List<EventLogEntity> ?: emptyList()
                val stocks = array[6] as? List<StockMarketEntity> ?: emptyList()
                val businesses = array[7] as? List<BusinessEntity> ?: emptyList()
                val prisonRecord = array[8] as? PrisonRecordEntity
                val offices = array[9] as? List<PoliticalOfficeEntity> ?: emptyList()
                val inventory = array[10] as? List<InventoryItemEntity> ?: emptyList()
                val routines = array[11] as? List<RoutineTaskEntity> ?: emptyList()

                GameUiState(
                    player = player,
                    npcs = npcs,
                    assets = assets,
                    skills = skills,
                    healthRecords = healthRecords,
                    logs = logs,
                    stocks = stocks,
                    businesses = businesses,
                    prisonRecord = prisonRecord,
                    politicalOffices = offices,
                    inventory = inventory,
                    routines = routines,
                    activeEvent = _uiState.value.activeEvent,
                    showEventDialog = _uiState.value.showEventDialog,
                    selectedChoiceIndex = _uiState.value.selectedChoiceIndex,
                    eventResultText = _uiState.value.eventResultText,
                    messageToast = _uiState.value.messageToast
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun setRoutineIntensity(taskName: String, intensity: String) {
        viewModelScope.launch {
            val routines = repository.getRoutineTasks()
            val existing = routines.find { it.taskName == taskName }
            if (existing != null) {
                repository.updateRoutineTask(existing.copy(intensity = intensity))
                showToast("Routine '$taskName' set to $intensity")
            }
        }
    }

    fun toggleRoutineEnabled(taskName: String, isEnabled: Boolean) {
        viewModelScope.launch {
            val routines = repository.getRoutineTasks()
            val existing = routines.find { it.taskName == taskName }
            if (existing != null) {
                repository.updateRoutineTask(existing.copy(isEnabled = isEnabled))
                val status = if (isEnabled) "Active" else "Suspended"
                showToast("Routine '$taskName' is now $status")
            }
        }
    }

    fun setRoutineHours(taskName: String, hours: Int) {
        viewModelScope.launch {
            val routines = repository.getRoutineTasks()
            val existing = routines.find { it.taskName == taskName }
            if (existing != null) {
                repository.updateRoutineTask(existing.copy(hoursOrLevel = hours))
            }
        }
    }

    fun buyInventoryItem(name: String, quantity: Int, category: String, price: Long) {
        viewModelScope.launch {
            val player = repository.getPlayer() ?: return@launch
            val totalCost = price * quantity
            if (player.money >= totalCost) {
                val updatedPlayer = player.copy(money = player.money - totalCost)
                repository.savePlayer(updatedPlayer)
                repository.addInventoryItem(name, quantity, category, price)
                showToast("Purchased $quantity x $name for $$totalCost!")
            } else {
                showToast("Insufficient funds to buy $name.")
            }
        }
    }

    fun useInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            if (item.quantity <= 0) return@launch
            val player = repository.getPlayer() ?: return@launch
            
            var updatedPlayer = player
            var effectMsg = ""
            
            when (item.category) {
                "FOOD" -> {
                    updatedPlayer = player.copy(
                        happiness = (player.happiness + 8).coerceAtMost(100),
                        healthHeart = (player.healthHeart + 2).coerceAtMost(100)
                    )
                    effectMsg = "You consumed '${item.name}'. Happiness +8, Heart +2."
                }
                "MEDICAL" -> {
                    updatedPlayer = player.copy(
                        healthHeart = (player.healthHeart + 15).coerceAtMost(100),
                        healthBrain = (player.healthBrain + 15).coerceAtMost(100),
                        healthLiver = (player.healthLiver + 15).coerceAtMost(100),
                        healthLungs = (player.healthLungs + 15).coerceAtMost(100)
                    )
                    effectMsg = "You used '${item.name}'. Biological health boosted (+15% to all organs)."
                }
                "CONTRABAND" -> {
                    updatedPlayer = player.copy(
                        criminalRep = (player.criminalRep + 10).coerceAtMost(100),
                        happiness = (player.happiness + 20).coerceAtMost(100),
                        healthHeart = (player.healthHeart - 5).coerceAtLeast(10)
                    )
                    effectMsg = "Used '${item.name}'. Criminal Rep +10, Happiness +20, Heart -5."
                }
                else -> {
                    updatedPlayer = player.copy(happiness = (player.happiness + 5).coerceAtMost(100))
                    effectMsg = "Used '${item.name}'. Happiness +5."
                }
            }
            
            repository.savePlayer(updatedPlayer)
            repository.removeInventoryItem(item.name, 1)
            showToast(effectMsg)
        }
    }

    fun startNewLife(name: String, gender: String, countryId: String) {
        viewModelScope.launch {
            repository.startNewLife(name, gender, countryId)
            clearActiveEvent()
            showToast("Your new life has begun!")
        }
    }

    fun triggerAgeUp() {
        viewModelScope.launch {
            val res = repository.ageUp()
            if (res.startsWith("DEATH:")) {
                showToast("You have died: ${res.substringAfter("DEATH:")}")
                return@launch
            }

            // Trigger a random/procedural life event after age-up
            val player = repository.getPlayer()
            if (player != null && !player.isDead) {
                val newEvent = EventEngine.getEventForPlayer(player, player.age)
                _uiState.update {
                    it.copy(
                        activeEvent = newEvent,
                        showEventDialog = true,
                        selectedChoiceIndex = null,
                        eventResultText = null
                    )
                }
            }
        }
    }

    fun makeChoice(choice: GameEventChoice, index: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedChoiceIndex = index) }
            repository.handleEventChoice(choice)
            
            _uiState.update {
                it.copy(
                    eventResultText = choice.resultText
                )
            }
        }
    }

    fun clearActiveEvent() {
        _uiState.update {
            it.copy(
                activeEvent = null,
                showEventDialog = false,
                selectedChoiceIndex = null,
                eventResultText = null
            )
        }
    }

    fun commitPettyCrime() {
        viewModelScope.launch {
            repository.commitPettyCrime()
            showToast("Executed Petty Theft action.")
        }
    }

    fun commitAutoTheft() {
        viewModelScope.launch {
            repository.commitAutoTheft()
            showToast("Executed Grand Theft Auto action.")
        }
    }

    fun travelTo(countryId: String, city: String) {
        viewModelScope.launch {
            repository.travelTo(countryId, city)
            showToast("Traveled to $city, $countryId.")
        }
    }

    fun buyStocks(symbol: String, quantity: Long) {
        viewModelScope.launch {
            repository.buyStocks(symbol, quantity)
            showToast("Bought $quantity shares of $symbol.")
        }
    }

    fun sellStocks(symbol: String, quantity: Long) {
        viewModelScope.launch {
            repository.sellStocks(symbol, quantity)
            showToast("Sold $quantity shares of $symbol.")
        }
    }

    fun buyCallOption(symbol: String, quantity: Long, strikePrice: Double, premium: Double) {
        viewModelScope.launch {
            repository.buyCallOption(symbol, quantity, strikePrice, premium)
            showToast("Purchased Call Option for $symbol at strike $strikePrice.")
        }
    }

    fun buyPutOption(symbol: String, quantity: Long, strikePrice: Double, premium: Double) {
        viewModelScope.launch {
            repository.buyPutOption(symbol, quantity, strikePrice, premium)
            showToast("Purchased Put Option for $symbol at strike $strikePrice.")
        }
    }

    fun shortStocks(symbol: String, quantity: Long) {
        viewModelScope.launch {
            repository.shortStocks(symbol, quantity)
            showToast("Shorted $quantity shares of $symbol.")
        }
    }

    fun coverShort(symbol: String, quantity: Long) {
        viewModelScope.launch {
            repository.coverShort(symbol, quantity)
            showToast("Covered short of $quantity shares of $symbol.")
        }
    }

    fun borrowOnMargin(amount: Long) {
        viewModelScope.launch {
            repository.borrowOnMargin(amount)
            showToast("Borrowed $$amount on margin.")
        }
    }

    fun repayMargin(amount: Long) {
        viewModelScope.launch {
            repository.repayMargin(amount)
            showToast("Repaid $$amount of margin loan.")
        }
    }

    fun tryConception() {
        viewModelScope.launch {
            repository.attemptConception()
            showToast("Conception attempt resolved.")
        }
    }

    fun purchaseAsset(assetName: String, assetType: String, value: Long, country: String) {
        viewModelScope.launch {
            val newAsset = AssetEntity(
                name = assetName,
                type = assetType,
                value = value,
                maintenanceCost = (value * 0.02).toLong(),
                country = country,
                currentTenantName = if (assetType == "RESIDENTIAL") "Alice Cooper" else "",
                rentAmount = if (assetType == "RESIDENTIAL") (value * 0.08 / 12).toLong() else 0L,
                quality = 100
            )
            repository.purchaseAsset(newAsset, value)
            showToast("Purchased asset $assetName.")
        }
    }

    fun sellAsset(asset: AssetEntity) {
        viewModelScope.launch {
            repository.sellAsset(asset, asset.value)
            showToast("Sold asset ${asset.name}.")
        }
    }

    fun tryIVF() {
        viewModelScope.launch {
            repository.participateInIVF()
            showToast("IVF cycle resolved.")
        }
    }

    fun interactWithNPC(npc: com.example.data.local.NPCEntity) {
        viewModelScope.launch {
            val updated = npc.copy(
                friendship = (npc.friendship + 15).coerceAtMost(100),
                trust = (npc.trust + 10).coerceAtMost(100)
            )
            repository.saveNPC(updated)
            showToast("Interacted with ${npc.name}.")
        }
    }

    fun disownNPC(npc: com.example.data.local.NPCEntity) {
        viewModelScope.launch {
            repository.deleteNPC(npc)
            showToast("Disowned / removed ${npc.name}.")
        }
    }

    fun setPrisonJob(jobName: String) {
        viewModelScope.launch {
            repository.setPrisonJob(jobName)
            showToast("Assigned to new Prison Job: $jobName")
        }
    }

    fun joinPrisonGang(gangName: String) {
        viewModelScope.launch {
            repository.joinPrisonGang(gangName)
            showToast("Successfully initiated into the $gangName gang.")
        }
    }

    fun buyPrisonCommissaryItem(itemName: String, cost: Int) {
        viewModelScope.launch {
            repository.buyPrisonCommissaryItem(itemName, cost)
            showToast("Purchased $itemName from the commissary.")
        }
    }

    fun interactWithCellmateAction(actionType: String) {
        viewModelScope.launch {
            repository.interactWithCellmateAction(actionType)
            showToast("Executed cellmate action: $actionType")
        }
    }

    fun attemptPrisonEscapePlans(planType: String) {
        viewModelScope.launch {
            repository.attemptPrisonEscapePlans(planType)
            showToast("Executed Prison Escape Plan ($planType)")
        }
    }

    private fun showToast(msg: String) {
        _uiState.update { it.copy(messageToast = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(messageToast = null) }
    }
}
