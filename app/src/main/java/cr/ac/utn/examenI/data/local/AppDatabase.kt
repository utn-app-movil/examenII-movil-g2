package cr.ac.utn.examenI.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cr.ac.utn.examenI.data.local.entities.*

@Database(
    entities = [
        UserSessionEntity::class,
        ProvinceEntity::class,
        CantonEntity::class,
        DistrictEntity::class,
        AppEntity::class,
        AppSpecialtyCatalogEntity::class,
        AppDoctorCatalogEntity::class,
        BidEntity::class,
        BidArticleCatalogEntity::class,
        BidMinIncrementCatalogEntity::class,
        CliEntity::class,
        CliServiceCatalogEntity::class,
        DashEntity::class,
        DashContributionTypeCatalogEntity::class,
        DashFiscalYearCatalogEntity::class,
        EnsEntity::class,
        EnsCompanyCatalogEntity::class,
        EnsInsuranceTypeCatalogEntity::class,
        EveEntity::class,
        EveVenueCatalogEntity::class,
        ExchEntity::class,
        ExchExchangeRateCatalogEntity::class,
        ExchCurrencyCatalogEntity::class,
        ExchBankCatalogEntity::class,
        FliEntity::class,
        FliAirportCatalogEntity::class,
        FliAirlineCatalogEntity::class,
        InvEntity::class,
        InvSupplierCatalogEntity::class,
        LibEntity::class,
        LibBranchCatalogEntity::class,
        LicEntity::class,
        LicLicenseTypeCatalogEntity::class,
        LicValidityYearCatalogEntity::class,
        MarkEntity::class,
        MarkChannelCatalogEntity::class,
        MarkBudgetLimitCatalogEntity::class,
        MedEntity::class,
        MedDrugCatalogEntity::class,
        NotifEntity::class,
        NotifPriorityCatalogEntity::class,
        PayEntity::class,
        PayPositionCatalogEntity::class,
        PayLegalDeductionCatalogEntity::class,
        PayenEntity::class,
        PayenInsurerCatalogEntity::class,
        PayenBaseCoverageCatalogEntity::class,
        PhaEntity::class,
        PhaMedicationTypeCatalogEntity::class,
        ProdEntity::class,
        ProdTargetCompanyCatalogEntity::class,
        RecruEntity::class,
        RecruVacancyCatalogEntity::class,
        RecruAcademicDegreeCatalogEntity::class,
        RecyEntity::class,
        RecyMaterialCatalogEntity::class,
        RecyPointsPerKgCatalogEntity::class,
        RentEntity::class,
        RentPropertyCatalogEntity::class,
        ShipEntity::class,
        ShipContainerTypeCatalogEntity::class,
        ShipTransportProductCatalogEntity::class,
        SinEntity::class,
        SinBankCatalogEntity::class,
        SinLimitCatalogEntity::class,
        TrainEntity::class,
        TrainCourseCatalogEntity::class,
        TrainMinimumGradeCatalogEntity::class,
        VacEntity::class,
        VacVaccineCatalogEntity::class,
        VacBoosterIntervalCatalogEntity::class,
        VehEntity::class,
        VehBrandCatalogEntity::class,
        VehVehicleTypeCatalogEntity::class,
        WatEntity::class,
        WatM3RateCatalogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userSessionDao(): UserSessionDao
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
