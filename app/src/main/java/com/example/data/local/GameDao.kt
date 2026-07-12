package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    // Player
    @Query("SELECT * FROM players WHERE id = 0")
    fun getPlayerFlow(): Flow<PlayerEntity?>

    @Query("SELECT * FROM players WHERE id = 0")
    suspend fun getPlayer(): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: PlayerEntity)

    // NPCs
    @Query("SELECT * FROM npcs")
    fun getNPCsFlow(): Flow<List<NPCEntity>>

    @Query("SELECT * FROM npcs")
    suspend fun getNPCs(): List<NPCEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNPCs(npcs: List<NPCEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNPC(npc: NPCEntity): Long

    @Update
    suspend fun updateNPC(npc: NPCEntity)

    @Delete
    suspend fun deleteNPC(npc: NPCEntity)

    @Query("DELETE FROM npcs")
    suspend fun clearNPCs()

    // Assets
    @Query("SELECT * FROM assets")
    fun getAssetsFlow(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets")
    suspend fun getAssets(): List<AssetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity)

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Delete
    suspend fun deleteAsset(asset: AssetEntity)

    @Query("DELETE FROM assets")
    suspend fun clearAssets()

    // Skills
    @Query("SELECT * FROM skills")
    fun getSkillsFlow(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills")
    suspend fun getSkills(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkill(skill: SkillEntity)

    @Query("DELETE FROM skills")
    suspend fun clearSkills()

    // Health Records
    @Query("SELECT * FROM health_records")
    fun getHealthRecordsFlow(): Flow<List<HealthRecordEntity>>

    @Query("SELECT * FROM health_records")
    suspend fun getHealthRecords(): List<HealthRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHealthRecord(record: HealthRecordEntity)

    @Query("DELETE FROM health_records")
    suspend fun clearHealthRecords()

    // Event Logs
    @Query("SELECT * FROM event_logs ORDER BY id DESC")
    fun getEventLogsFlow(): Flow<List<EventLogEntity>>

    @Query("SELECT * FROM event_logs ORDER BY id DESC")
    suspend fun getEventLogs(): List<EventLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEventLog(log: EventLogEntity)

    @Query("DELETE FROM event_logs")
    suspend fun clearEventLogs()

    // Countries
    @Query("SELECT * FROM countries")
    suspend fun getCountries(): List<CountryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountries(countries: List<CountryEntity>)

    // Stock Market
    @Query("SELECT * FROM stock_market")
    fun getStockMarketFlow(): Flow<List<StockMarketEntity>>

    @Query("SELECT * FROM stock_market")
    suspend fun getStockMarket(): List<StockMarketEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMarket(stocks: List<StockMarketEntity>)

    @Query("DELETE FROM stock_market")
    suspend fun clearStockMarket()

    // Businesses
    @Query("SELECT * FROM businesses")
    fun getBusinessesFlow(): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses")
    suspend fun getBusinesses(): List<BusinessEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBusiness(business: BusinessEntity)

    @Update
    suspend fun updateBusiness(business: BusinessEntity)

    @Query("DELETE FROM businesses")
    suspend fun clearBusinesses()

    // Prison Record
    @Query("SELECT * FROM prison_record WHERE playerId = 0")
    fun getPrisonRecordFlow(): Flow<PrisonRecordEntity?>

    @Query("SELECT * FROM prison_record WHERE playerId = 0")
    suspend fun getPrisonRecord(): PrisonRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrisonRecord(prisonRecord: PrisonRecordEntity)

    @Query("DELETE FROM prison_record")
    suspend fun clearPrisonRecord()

    // Political Office
    @Query("SELECT * FROM political_office")
    fun getPoliticalOfficesFlow(): Flow<List<PoliticalOfficeEntity>>

    @Query("SELECT * FROM political_office")
    suspend fun getPoliticalOffices(): List<PoliticalOfficeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoliticalOffice(office: PoliticalOfficeEntity)

    @Query("DELETE FROM political_office")
    suspend fun clearPoliticalOffices()

    // Inventory Items
    @Query("SELECT * FROM inventory_items")
    fun getInventoryItemsFlow(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items")
    suspend fun getInventoryItems(): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItems(items: List<InventoryItemEntity>)

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items")
    suspend fun clearInventoryItems()

    // Routine Tasks
    @Query("SELECT * FROM routine_tasks")
    fun getRoutineTasksFlow(): Flow<List<RoutineTaskEntity>>

    @Query("SELECT * FROM routine_tasks")
    suspend fun getRoutineTasks(): List<RoutineTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineTask(task: RoutineTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineTasks(tasks: List<RoutineTaskEntity>)

    @Query("DELETE FROM routine_tasks")
    suspend fun clearRoutineTasks()

    @Transaction
    suspend fun clearAllData() {
        clearNPCs()
        clearAssets()
        clearSkills()
        clearHealthRecords()
        clearEventLogs()
        clearStockMarket()
        clearBusinesses()
        clearPrisonRecord()
        clearPoliticalOffices()
        clearInventoryItems()
        clearRoutineTasks()
    }
}
