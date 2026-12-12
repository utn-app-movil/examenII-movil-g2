package cr.ac.utn.examenI.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserSessionEntity::class,
        MasterCatalogEntity::class,
        ProvinceEntity::class,
        CantonEntity::class,
        DistrictEntity::class,
        AppEntity::class,
        AppCatalogEntity::class,
        BidEntity::class,
        BidCatalogEntity::class,
        CliEntity::class,
        CliCatalogEntity::class,
        DashEntity::class,
        DashCatalogEntity::class,
        EnsEntity::class,
        EnsCatalogEntity::class,
        EveEntity::class,
        EveCatalogEntity::class,
        ExchEntity::class,
        ExchCatalogEntity::class,
        FliEntity::class,
        FliCatalogEntity::class,
        InvEntity::class,
        InvCatalogEntity::class,
        LibEntity::class,
        LibCatalogEntity::class,
        LicEntity::class,
        LicCatalogEntity::class,
        MarkEntity::class,
        MarkCatalogEntity::class,
        MedEntity::class,
        MedCatalogEntity::class,
        NotifEntity::class,
        NotifCatalogEntity::class,
        PayEntity::class,
        PayCatalogEntity::class,
        PayenEntity::class,
        PayenCatalogEntity::class,
        PhaEntity::class,
        PhaCatalogEntity::class,
        ProdEntity::class,
        ProdCatalogEntity::class,
        RecruEntity::class,
        RecruCatalogEntity::class,
        RecyEntity::class,
        RecyCatalogEntity::class,
        RentEntity::class,
        RentCatalogEntity::class,
        ShipEntity::class,
        ShipCatalogEntity::class,
        SinEntity::class,
        SinCatalogEntity::class,
        TrainEntity::class,
        TrainCatalogEntity::class,
        VacEntity::class,
        VacCatalogEntity::class,
        VehEntity::class,
        VehCatalogEntity::class,
        WatEntity::class,
        WatCatalogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userSessionDao(): UserSessionDao
    abstract fun masterCatalogDao(): MasterCatalogDao
    abstract fun territoryDao(): TerritoryDao

    abstract fun appCatalogDao(): AppCatalogDao
    abstract fun bidCatalogDao(): BidCatalogDao
    abstract fun cliCatalogDao(): CliCatalogDao
    abstract fun dashCatalogDao(): DashCatalogDao
    abstract fun ensCatalogDao(): EnsCatalogDao
    abstract fun eveCatalogDao(): EveCatalogDao
    abstract fun exchCatalogDao(): ExchCatalogDao
    abstract fun fliCatalogDao(): FliCatalogDao
    abstract fun invCatalogDao(): InvCatalogDao
    abstract fun libCatalogDao(): LibCatalogDao
    abstract fun licCatalogDao(): LicCatalogDao
    abstract fun markCatalogDao(): MarkCatalogDao
    abstract fun medCatalogDao(): MedCatalogDao
    abstract fun notifCatalogDao(): NotifCatalogDao
    abstract fun payCatalogDao(): PayCatalogDao
    abstract fun payenCatalogDao(): PayenCatalogDao
    abstract fun phaCatalogDao(): PhaCatalogDao
    abstract fun prodCatalogDao(): ProdCatalogDao
    abstract fun recruCatalogDao(): RecruCatalogDao
    abstract fun recyCatalogDao(): RecyCatalogDao
    abstract fun rentCatalogDao(): RentCatalogDao
    abstract fun shipCatalogDao(): ShipCatalogDao
    abstract fun sinCatalogDao(): SinCatalogDao
    abstract fun trainCatalogDao(): TrainCatalogDao
    abstract fun vacCatalogDao(): VacCatalogDao
    abstract fun vehCatalogDao(): VehCatalogDao
    abstract fun watCatalogDao(): WatCatalogDao

    abstract fun appDao(): AppDao
    abstract fun bidDao(): BidDao
    abstract fun cliDao(): CliDao
    abstract fun dashDao(): DashDao
    abstract fun ensDao(): EnsDao
    abstract fun eveDao(): EveDao
    abstract fun exchDao(): ExchDao
    abstract fun fliDao(): FliDao
    abstract fun invDao(): InvDao
    abstract fun libDao(): LibDao
    abstract fun licDao(): LicDao
    abstract fun markDao(): MarkDao
    abstract fun medDao(): MedDao
    abstract fun notifDao(): NotifDao
    abstract fun payDao(): PayDao
    abstract fun payenDao(): PayenDao
    abstract fun phaDao(): PhaDao
    abstract fun prodDao(): ProdDao
    abstract fun recruDao(): RecruDao
    abstract fun recyDao(): RecyDao
    abstract fun rentDao(): RentDao
    abstract fun shipDao(): ShipDao
    abstract fun sinDao(): SinDao
    abstract fun trainDao(): TrainDao
    abstract fun vacDao(): VacDao
    abstract fun vehDao(): VehDao
    abstract fun watDao(): WatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "examen_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
