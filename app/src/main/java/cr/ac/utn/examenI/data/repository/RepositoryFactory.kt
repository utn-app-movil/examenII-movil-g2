package cr.ac.utn.examenI.data.repository

import android.content.Context
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*

object RepositoryFactory {
    private fun getDb(context: Context) = AppDatabase.getInstance(context)

    fun getAppRepository(context: Context): IBaseRepository<AppEntity> =
        AppRepository(getDb(context).appDao(), getDb(context).appCatalogDao(), ApiClient.createService(AppApiService::class.java))

    fun getBidRepository(context: Context): IBaseRepository<BidEntity> =
        BidRepository(getDb(context).bidDao(), getDb(context).bidCatalogDao(), ApiClient.createService(BidApiService::class.java))

    fun getCliRepository(context: Context): IBaseRepository<CliEntity> =
        CliRepository(getDb(context).cliDao(), getDb(context).cliCatalogDao(), ApiClient.createService(CliApiService::class.java))

    fun getDashRepository(context: Context): IBaseRepository<DashEntity> =
        DashRepository(getDb(context).dashDao(), getDb(context).dashCatalogDao(), ApiClient.createService(DashApiService::class.java))

    fun getEnsRepository(context: Context): IBaseRepository<EnsEntity> =
        EnsRepository(getDb(context).ensDao(), getDb(context).ensCatalogDao(), ApiClient.createService(EnsApiService::class.java))

    fun getEveRepository(context: Context): IBaseRepository<EveEntity> =
        EveRepository(getDb(context).eveDao(), getDb(context).eveCatalogDao(), ApiClient.createService(EveApiService::class.java))

    fun getExchRepository(context: Context): IBaseRepository<ExchEntity> =
        ExchRepository(getDb(context).exchDao(), getDb(context).exchCatalogDao(), ApiClient.createService(ExchApiService::class.java))

    fun getFliRepository(context: Context): IBaseRepository<FliEntity> =
        FliRepository(getDb(context).fliDao(), getDb(context).fliCatalogDao(), ApiClient.createService(FliApiService::class.java))

    fun getInvRepository(context: Context): IBaseRepository<InvEntity> =
        InvRepository(getDb(context).invDao(), getDb(context).invCatalogDao(), ApiClient.createService(InvApiService::class.java))

    fun getLibRepository(context: Context): IBaseRepository<LibEntity> =
        LibRepository(getDb(context).libDao(), getDb(context).libCatalogDao(), ApiClient.createService(LibApiService::class.java))

    fun getLicRepository(context: Context): IBaseRepository<LicEntity> =
        LicRepository(getDb(context).licDao(), getDb(context).licCatalogDao(), ApiClient.createService(LicApiService::class.java))

    fun getMarkRepository(context: Context): IBaseRepository<MarkEntity> =
        MarkRepository(getDb(context).markDao(), getDb(context).markCatalogDao(), ApiClient.createService(MarkApiService::class.java))

    fun getMedRepository(context: Context): IBaseRepository<MedEntity> =
        MedRepository(getDb(context).medDao(), getDb(context).medCatalogDao(), ApiClient.createService(MedApiService::class.java))

    fun getNotifRepository(context: Context): IBaseRepository<NotifEntity> =
        NotifRepository(getDb(context).notifDao(), getDb(context).notifCatalogDao(), ApiClient.createService(NotifApiService::class.java))

    fun getPayRepository(context: Context): IBaseRepository<PayEntity> =
        PayRepository(getDb(context).payDao(), getDb(context).payCatalogDao(), ApiClient.createService(PayApiService::class.java))

    fun getPayenRepository(context: Context): IBaseRepository<PayenEntity> =
        PayenRepository(getDb(context).payenDao(), getDb(context).payenCatalogDao(), ApiClient.createService(PayenApiService::class.java))

    fun getPhaRepository(context: Context): IBaseRepository<PhaEntity> =
        PhaRepository(getDb(context).phaDao(), getDb(context).phaCatalogDao(), ApiClient.createService(PhaApiService::class.java))

    fun getProdRepository(context: Context): IBaseRepository<ProdEntity> =
        ProdRepository(getDb(context).prodDao(), getDb(context).prodCatalogDao(), ApiClient.createService(ProdApiService::class.java))

    fun getRecruRepository(context: Context): IBaseRepository<RecruEntity> =
        RecruRepository(getDb(context).recruDao(), getDb(context).recruCatalogDao(), ApiClient.createService(RecruApiService::class.java))

    fun getRecyRepository(context: Context): IBaseRepository<RecyEntity> =
        RecyRepository(getDb(context).recyDao(), getDb(context).recyCatalogDao(), ApiClient.createService(RecyApiService::class.java))

    fun getRentRepository(context: Context): IBaseRepository<RentEntity> =
        RentRepository(getDb(context).rentDao(), getDb(context).rentCatalogDao(), ApiClient.createService(RentApiService::class.java))

    fun getShipRepository(context: Context): IBaseRepository<ShipEntity> =
        ShipRepository(getDb(context).shipDao(), getDb(context).shipCatalogDao(), ApiClient.createService(ShipApiService::class.java))

    fun getSinRepository(context: Context): IBaseRepository<SinEntity> =
        SinRepository(getDb(context).sinDao(), getDb(context).sinCatalogDao(), ApiClient.createService(SinApiService::class.java))

    fun getTrainRepository(context: Context): IBaseRepository<TrainEntity> =
        TrainRepository(getDb(context).trainDao(), getDb(context).trainCatalogDao(), ApiClient.createService(TrainApiService::class.java))

    fun getVacRepository(context: Context): IBaseRepository<VacEntity> =
        VacRepository(getDb(context).vacDao(), getDb(context).vacCatalogDao(), ApiClient.createService(VacApiService::class.java))

    fun getVehRepository(context: Context): IBaseRepository<VehEntity> =
        VehRepository(getDb(context).vehDao(), getDb(context).vehCatalogDao(), ApiClient.createService(VehApiService::class.java))

    fun getWatRepository(context: Context): IBaseRepository<WatEntity> =
        WatRepository(getDb(context).watDao(), getDb(context).watCatalogDao(), ApiClient.createService(WatApiService::class.java))
}
