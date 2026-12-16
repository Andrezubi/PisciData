package ucb.piscidata.di

import org.koin.dsl.module
import ucb.piscidata.auth.data.datasource.AuthRemoteDataSource
import ucb.piscidata.auth.data.repository.AuthRepositoryImpl
import ucb.piscidata.auth.data.service.AuthService
import ucb.piscidata.auth.domain.repository.AuthRepository
import ucb.piscidata.chat.data.datasource.ChatRemoteDataSource
import ucb.piscidata.chat.data.repository.ChatRepositoryImpl
import ucb.piscidata.chat.data.service.ChatService
import ucb.piscidata.chat.domain.repository.ChatRepository
import ucb.piscidata.data.remote.RemoteHttpExecutor
import ucb.piscidata.database.data.repository.FarmLookupRepositoryImpl
import ucb.piscidata.database.data.repository.HealthTreatmentRepositoryImpl
import ucb.piscidata.database.data.repository.InventoryRepositoryImpl
import ucb.piscidata.database.data.repository.PondRepositoryImpl
import ucb.piscidata.database.data.repository.ProductionCycleRepositoryImpl
import ucb.piscidata.database.data.service.BiometricService
import ucb.piscidata.database.data.service.FarmLookupService
import ucb.piscidata.database.data.service.FeedingService
import ucb.piscidata.database.data.service.InventoryService
import ucb.piscidata.database.data.service.PondService
import ucb.piscidata.database.data.service.ProductionCycleService
import ucb.piscidata.database.data.service.WaterQualityService
import ucb.piscidata.database.data.service.HarvestService
import ucb.piscidata.database.data.service.HealthTreatmentService
import ucb.piscidata.database.data.service.MortalityService
import ucb.piscidata.database.domain.repository.FarmLookupRepository
import ucb.piscidata.database.domain.repository.HealthTreatmentRepository
import ucb.piscidata.database.domain.repository.InventoryRepository
import ucb.piscidata.database.domain.repository.PondRepository
import ucb.piscidata.database.domain.repository.ProductionCycleRepository
import ucb.piscidata.session.SessionManager
import ucb.piscidata.tasks.data.repository.TaskRepositoryImpl
import ucb.piscidata.tasks.data.service.TaskService
import ucb.piscidata.tasks.domain.repository.TaskRepository
import ucb.piscidata.farm.data.datasource.FarmRemoteDataSource
import ucb.piscidata.farm.data.repository.FarmRepositoryImpl
import ucb.piscidata.farm.data.service.FarmService
import ucb.piscidata.farm.domain.repository.FarmRepository
import ucb.piscidata.profile.data.datasource.ProfileRemoteDataSource
import ucb.piscidata.profile.data.repository.ProfileRepositoryImpl
import ucb.piscidata.profile.data.service.ProfileService
import ucb.piscidata.profile.data.service.SpeciesCatalogService
import ucb.piscidata.profile.data.service.UserAccessService
import ucb.piscidata.profile.domain.repository.ProfileRepository
import ucb.piscidata.reports.data.repository.ReportRepositoryImpl
import ucb.piscidata.reports.data.service.ReportService
import ucb.piscidata.reports.domain.repository.ReportRepository

val dataModule = module {
    single { SessionManager() }
    single { RemoteHttpExecutor(get()) }
    single<AuthRemoteDataSource> { AuthService() }
    single<AuthRepository> { AuthRepositoryImpl(get()) }

    single<ChatRemoteDataSource> { ChatService() }
    single<ChatRepository> { ChatRepositoryImpl(get()) }

    // Database services and repositories
    single { ProductionCycleService(get()) }
    single<ProductionCycleRepository> { ProductionCycleRepositoryImpl(get()) }

    single { PondService(get(), get(), get()) }
    single<PondRepository> { PondRepositoryImpl(get()) }

    single { InventoryService(get(), get()) }
    single<InventoryRepository> { InventoryRepositoryImpl(get()) }

    single { FeedingService() }
    single { BiometricService() }
    single { WaterQualityService() }
    single { HarvestService() }
    single { MortalityService() }
    single { HealthTreatmentService(get()) }
    single<HealthTreatmentRepository> { HealthTreatmentRepositoryImpl(get()) }

    single { FarmLookupService() }
    single<FarmLookupRepository> { FarmLookupRepositoryImpl(get()) }

    single { TaskService(get(), get()) }
    single<TaskRepository> { TaskRepositoryImpl(get()) }

    single<FarmRemoteDataSource> { FarmService(get()) }
    single<FarmRepository> { FarmRepositoryImpl(get()) }

    single<ProfileRemoteDataSource> { ProfileService() }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }
    single { UserAccessService(get()) }
    single { SpeciesCatalogService(get()) }

    single { ReportService(get()) }
    single<ReportRepository> { ReportRepositoryImpl(get()) }
}
