package com.example.domain.models

import com.example.data.local.*

data class GameUiState(
    val player: PlayerEntity? = null,
    val npcs: List<NPCEntity> = emptyList(),
    val assets: List<AssetEntity> = emptyList(),
    val skills: List<SkillEntity> = emptyList(),
    val healthRecords: List<HealthRecordEntity> = emptyList(),
    val logs: List<EventLogEntity> = emptyList(),
    val countries: List<CountryEntity> = emptyList(),
    val stocks: List<StockMarketEntity> = emptyList(),
    val businesses: List<BusinessEntity> = emptyList(),
    val prisonRecord: PrisonRecordEntity? = null,
    val politicalOffices: List<PoliticalOfficeEntity> = emptyList(),
    val inventory: List<InventoryItemEntity> = emptyList(),
    val routines: List<RoutineTaskEntity> = emptyList(),
    val activeEvent: GameEvent? = null,
    val showEventDialog: Boolean = false,
    val selectedChoiceIndex: Int? = null,
    val eventResultText: String? = null,
    val messageToast: String? = null
)

data class GameEvent(
    val id: String,
    val title: String,
    val description: String,
    val category: String, // CHILDHOOD, TEENAGE, ADULT, CRIME, PRISON, ROMANCE, PREGNANCY, POLITICS, BUSINESS, ROYALTY, RANDOM
    val choices: List<GameEventChoice>
)

data class GameEventChoice(
    val id: String,
    val text: String,
    val resultText: String,
    // Callback to apply changes to the states. We pass the current state and return the modified state.
    val onApply: (player: PlayerEntity, stats: MutableMap<String, Any>) -> Pair<PlayerEntity, Map<String, Any>>
)
