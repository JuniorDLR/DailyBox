package com.dailybox.management.di

import com.dailybox.management.data.repository.AdminRepository
import com.dailybox.management.domain.user.usecase.AdminUseCase
import com.dailybox.management.presentation.authentication.login.LoginViewModel
import com.dailybox.management.presentation.authentication.signup.SigUpViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileViewModel
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

expect val platformModule: Module

val sharedModuleVM = module {
    viewModelOf(constructor = ::LoginViewModel)
    viewModelOf(constructor = ::SigUpViewModel)
    viewModelOf(constructor = ::MainViewModel)
    viewModelOf(constructor = ::InventoryViewModel)
    viewModelOf(constructor = ::DebtViewModel)
    viewModelOf(constructor = ::SalesViewModel)
    viewModelOf(constructor = ::ReportViewModel)
    viewModelOf(constructor = ::ReceiptViewModel)
    viewModelOf(constructor = ::ProfileViewModel)
}

val useCaseModule = module {
    factory { AdminUseCase(get()) }

}

val repositoryModule = module {
    single<AdminRepository> { AdminRepository(get()) }
}