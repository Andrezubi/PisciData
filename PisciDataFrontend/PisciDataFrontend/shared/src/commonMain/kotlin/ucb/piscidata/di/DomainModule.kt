package ucb.piscidata.di

import org.koin.dsl.module
import ucb.piscidata.auth.domain.usecase.LoginUseCase
import ucb.piscidata.auth.domain.usecase.RegisterUseCase
import ucb.piscidata.chat.domain.usecase.SendMessageUseCase
import ucb.piscidata.database.domain.usecase.*
import ucb.piscidata.farm.domain.usecase.CreateFarmUseCase
import ucb.piscidata.farm.domain.usecase.GetMyFarmsUseCase
import ucb.piscidata.farm.domain.usecase.UpdateFarmUseCase
import ucb.piscidata.profile.domain.usecase.GetUserProfileUseCase
import ucb.piscidata.profile.domain.usecase.UpdateUserProfileUseCase
import ucb.piscidata.reports.domain.usecase.GetFarmReportUseCase
import ucb.piscidata.tasks.domain.usecase.*

val domainModule = module {
    factory { LoginUseCase(get()) }
    factory { RegisterUseCase(get()) }
    factory { SendMessageUseCase(get()) }

    // Database use cases
    factory { GetFarmsUseCase(get()) }
    factory { GetCiclosUseCase(get()) }
    factory { CreateProductionCycleUseCase(get()) }
    factory { UpdateProductionCycleUseCase(get()) }
    factory { FinalizeProductionCycleUseCase(get()) }
    factory { SaveCicloUseCase(get()) }
    factory { DeleteCicloUseCase(get()) }
    factory { ToggleCicloExpandUseCase(get()) }
    factory { GetPondsUseCase(get()) }
    factory { CreatePondUseCase(get()) }
    factory { UpdatePondUseCase(get()) }
    factory { DeletePondUseCase(get()) }
    factory { GetInventoryUseCase(get()) }
    factory { CreateFeedUseCase(get()) }
    factory { CreateSupplyUseCase(get()) }
    factory { UpdateInventoryQtyUseCase(get()) }
    factory { UpdateFeedUseCase(get()) }
    factory { UpdateSupplyUseCase(get()) }
    factory { DeleteInventoryItemUseCase(get()) }
    factory { GetSpeciesUseCase(get()) }
    factory { GetHealthTreatmentsUseCase(get()) }
    factory { CreateHealthTreatmentUseCase(get()) }
    factory { UpdateHealthTreatmentUseCase(get()) }
    factory { DeleteHealthTreatmentUseCase(get()) }

    factory { GetTasksUseCase(get()) }
    factory { ToggleTaskUseCase(get()) }
    factory { AddTaskUseCase(get()) }
    factory { UpdateTaskUseCase(get()) }
    factory { DeleteTaskUseCase(get()) }

    factory { GetMyFarmsUseCase(get()) }
    factory { CreateFarmUseCase(get()) }
    factory { UpdateFarmUseCase(get()) }
    factory { GetUserProfileUseCase(get()) }
    factory { UpdateUserProfileUseCase(get()) }
    factory { GetFarmReportUseCase(get()) }
}
