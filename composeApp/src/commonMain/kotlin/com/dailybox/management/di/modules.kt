package com.dailybox.management.di

import com.dailybox.management.data.repository.AdminRepository
import com.dailybox.management.data.repository.BaseOfDebtRepository
import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.data.repository.InventoryRepository
import com.dailybox.management.data.repository.ProductRepository
import com.dailybox.management.data.repository.SalesDetailRepository
import com.dailybox.management.data.repository.SalesRepository
import com.dailybox.management.data.repository.StockRepository
import com.dailybox.management.data.repository.UserPreferencesRepository

import com.dailybox.management.domain.debt.DebtUseCase
import com.dailybox.management.domain.inventory.usecase.InventoryUseCase
import com.dailybox.management.domain.product.usecase.ProductUseCase
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.domain.saleDetail.SaleDetailUseCase
import com.dailybox.management.domain.stock.usecase.StockUseCase
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.domain.user.usecase.CheckUserSessionUseCase
import com.dailybox.management.domain.user.usecase.LogoutUseCase
import com.dailybox.management.domain.user.usecase.SaveSessionUseCase
import com.dailybox.management.data.repository.ExpenseRepository
import com.dailybox.management.domain.expense.ExpenseUseCase
import com.dailybox.management.presentation.authentication.login.LoginViewModel
import com.dailybox.management.presentation.authentication.signup.SigUpViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileViewModel
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel.DashboardViewModel
import com.dailybox.management.presentation.route.screentab.configurationScreen.viewmodel.ConfigurationViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

expect val platformModule: Module

val sharedModuleVM = module {
    viewModelOf(::LoginViewModel)
    viewModelOf(::SigUpViewModel)
    viewModelOf(::MainViewModel)
    viewModelOf(::InventoryViewModel)
    viewModel { DebtViewModel(get(), get()) }
    viewModelOf(::SalesViewModel)
    viewModelOf(::ReportViewModel)
    viewModelOf(::ReceiptViewModel)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::ConfigurationViewModel)
}

val useCaseModule = module {
    factoryOf(::AdminUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::CheckUserSessionUseCase)
    factoryOf(::SaveSessionUseCase)
    factoryOf(::ProductUseCase)
    factoryOf(::InventoryUseCase)
    factoryOf(::StockUseCase)
    factoryOf(::DebtUseCase)
    factoryOf(::SaleUseCase)
    factoryOf(::SaleDetailUseCase)
    factoryOf(::ExpenseUseCase)
}

val repositoryModule = module {
    singleOf(::AdminRepository)
    singleOf(::UserPreferencesRepository)
    singleOf(::ProductRepository)
    singleOf(::InventoryRepository)
    singleOf(::StockRepository)
    singleOf(::DebtRepository)
    singleOf(::SalesRepository)
    singleOf(::SalesDetailRepository)
    singleOf(::BaseOfDebtRepository)
    singleOf(::ExpenseRepository)
}