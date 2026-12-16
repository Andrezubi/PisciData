package ucb.piscidata.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ucb.piscidata.auth.presentation.viewmodel.AuthViewModel
import ucb.piscidata.auth.presentation.viewmodel.RegisterViewModel
import ucb.piscidata.chat.presentation.viewmodel.ChatViewModel
import ucb.piscidata.database.presentation.viewmodel.DatabaseViewModel
import ucb.piscidata.database.presentation.viewmodel.HealthTreatmentViewModel
import ucb.piscidata.farm.presentation.viewmodel.RegisterFarmViewModel
import ucb.piscidata.profile.presentation.viewmodel.AdminCatalogViewModel
import ucb.piscidata.profile.presentation.viewmodel.ProfileViewModel
import ucb.piscidata.reports.presentation.viewmodel.ReportsViewModel
import ucb.piscidata.tasks.presentation.viewmodel.TaskViewModel

val presentationModule = module {
    viewModelOf(::AuthViewModel)
    viewModelOf(::RegisterViewModel)
    viewModelOf(::RegisterFarmViewModel)
    viewModelOf(::ChatViewModel)
    viewModelOf(::DatabaseViewModel)
    viewModelOf(::HealthTreatmentViewModel)
    viewModelOf(::TaskViewModel)
    viewModelOf(::ReportsViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::AdminCatalogViewModel)
}
