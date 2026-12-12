package cr.ac.utn.examenI.data.repository

import android.content.Context
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*

object RepositoryFactory {
    private fun getDb(context: Context) = AppDatabase.getInstance(context)

    fun getAppRepository(context: Context): IBaseRepository<AppEntity> =
        AppRepository(getDb(context).appDao(), getDb(context).appCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(AppApiService::class.java))

    fun getBidRepository(context: Context): IBaseRepository<BidEntity> =
        BidRepository(getDb(context).bidDao(), getDb(context).bidCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(BidApiService::class.java))

    fun getCliRepository(context: Context): IBaseRepository<CliEntity> =
        CliRepository(getDb(context).cliDao(), getDb(context).cliCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(CliApiService::class.java))

    fun getDashRepository(context: Context): IBaseRepository<DashEntity> =
        DashRepository(getDb(context).dashDao(), getDb(context).dashCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(DashApiService::class.java))

    fun getEnsRepository(context: Context): IBaseRepository<EnsEntity> =
        EnsRepository(getDb(context).ensDao(), getDb(context).ensCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(EnsApiService::class.java))

    fun getEveRepository(context: Context): IBaseRepository<EveEntity> =
        EveRepository(getDb(context).eveDao(), getDb(context).eveCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(EveApiService::class.java))

    fun getExchRepository(context: Context): IBaseRepository<ExchEntity> =
        ExchRepository(getDb(context).exchDao(), getDb(context).exchCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(ExchApiService::class.java))

    fun getFliRepository(context: Context): IBaseRepository<FliEntity> =
        FliRepository(getDb(context).fliDao(), getDb(context).fliCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(FliApiService::class.java))

    fun getInvRepository(context: Context): IBaseRepository<InvEntity> =
        InvRepository(getDb(context).invDao(), getDb(context).invCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(InvApiService::class.java))

    fun getLibRepository(context: Context): IBaseRepository<LibEntity> =
        LibRepository(getDb(context).libDao(), getDb(context).libCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(LibApiService::class.java))

    fun getLicRepository(context: Context): IBaseRepository<LicEntity> =
        LicRepository(getDb(context).licDao(), getDb(context).licCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(LicApiService::class.java))

    fun getMarkRepository(context: Context): IBaseRepository<MarkEntity> =
        MarkRepository(getDb(context).markDao(), getDb(context).markCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(MarkApiService::class.java))

    fun getMedRepository(context: Context): IBaseRepository<MedEntity> =
        MedRepository(getDb(context).medDao(), getDb(context).medCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(MedApiService::class.java))

    fun getNotifRepository(context: Context): IBaseRepository<NotifEntity> =
        NotifRepository(getDb(context).notifDao(), getDb(context).notifCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(NotifApiService::class.java))

    fun getPayRepository(context: Context): IBaseRepository<PayEntity> =
        PayRepository(getDb(context).payDao(), getDb(context).payCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(PayApiService::class.java))

    fun getPayenRepository(context: Context): IBaseRepository<PayenEntity> =
        PayenRepository(getDb(context).payenDao(), getDb(context).payenCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(PayenApiService::class.java))

    fun getPhaRepository(context: Context): IBaseRepository<PhaEntity> =
        PhaRepository(getDb(context).phaDao(), getDb(context).phaCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(PhaApiService::class.java))

    fun getProdRepository(context: Context): IBaseRepository<ProdEntity> =
        ProdRepository(getDb(context).prodDao(), getDb(context).prodCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(ProdApiService::class.java))

    fun getRecruRepository(context: Context): IBaseRepository<RecruEntity> =
        RecruRepository(getDb(context).recruDao(), getDb(context).recruCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(RecruApiService::class.java))

    fun getRecyRepository(context: Context): IBaseRepository<RecyEntity> =
        RecyRepository(getDb(context).recyDao(), getDb(context).recyCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(RecyApiService::class.java))

    fun getRentRepository(context: Context): IBaseRepository<RentEntity> =
        RentRepository(getDb(context).rentDao(), getDb(context).rentCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(RentApiService::class.java))

    fun getShipRepository(context: Context): IBaseRepository<ShipEntity> =
        ShipRepository(getDb(context).shipDao(), getDb(context).shipCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(ShipApiService::class.java))

    fun getSinRepository(context: Context): IBaseRepository<SinEntity> =
        SinRepository(getDb(context).sinDao(), getDb(context).sinCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(SinApiService::class.java))

    fun getTrainRepository(context: Context): IBaseRepository<TrainEntity> =
        TrainRepository(getDb(context).trainDao(), getDb(context).trainCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(TrainApiService::class.java))

    fun getVacRepository(context: Context): IBaseRepository<VacEntity> =
        VacRepository(getDb(context).vacDao(), getDb(context).vacCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(VacApiService::class.java))

    fun getVehRepository(context: Context): IBaseRepository<VehEntity> =
        VehRepository(getDb(context).vehDao(), getDb(context).vehCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(VehApiService::class.java))

    fun getWatRepository(context: Context): IBaseRepository<WatEntity> =
        WatRepository(getDb(context).watDao(), getDb(context).watCatalogDao(), getDb(context).userSessionDao(), ApiClient.createService(WatApiService::class.java))
}
