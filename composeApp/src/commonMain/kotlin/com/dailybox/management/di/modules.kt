package com.dailybox.management.di

import com.dailybox.management.data.repository.AdminRepository
import com.dailybox.management.data.repository.BaseOfDebRepository
import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.data.repository.InventoryRepository
import com.dailybox.management.data.repository.ProductRepository
import com.dailybox.management.data.repository.SalesDetailRepository
import com.dailybox.management.data.repository.SalesRepository
import com.dailybox.management.data.repository.StockRepository
import com.dailybox.management.data.repository.UserPreferencesRepository
import com.dailybox.management.domain.baseOfDeb.BaseOfDebUseCase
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
import com.dailybox.management.data.repository.ExpenseRepositoryImpl
import com.dailybox.management.domain.repository.ExpenseRepository
import com.dailybox.management.domain.usecase.expense.AddExpenseUseCase
import com.dailybox.management.domain.usecase.expense.UpdateExpenseUseCase
import com.dailybox.management.domain.usecase.expense.GetExpensesUseCase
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
    viewModelOf(constructor = ::DashboardViewModel)
}

val useCaseModule = module {
    factory<AdminUseCase> { AdminUseCase(adminRepository = get()) }
    factory<LogoutUseCase> { LogoutUseCase(userPreferencesRepository = get()) }
    factory<CheckUserSessionUseCase> { CheckUserSessionUseCase(userPreferencesRepository = get()) }
    factory<SaveSessionUseCase> { SaveSessionUseCase(userPreferencesRepository = get()) }
    factory<ProductUseCase> { ProductUseCase(productRepository = get()) }
    factory<InventoryUseCase> { InventoryUseCase(inventoryRepository = get()) }
    factory<StockUseCase> { StockUseCase(stockRepository = get()) }
    factory<DebtUseCase> { DebtUseCase(debtRepository = get(), salesRepository = get()) }
    factory<SaleUseCase> { SaleUseCase(salesRepository = get()) }
    factory<SaleDetailUseCase> { SaleDetailUseCase(salesDetailRepository = get()) }
    factory<BaseOfDebUseCase> { BaseOfDebUseCase(baseOfDebRepository = get()) }
    factory<AddExpenseUseCase> { AddExpenseUseCase(expenseRepository = get()) }
    factory<UpdateExpenseUseCase> { UpdateExpenseUseCase(expenseRepository = get()) }
    factory<GetExpensesUseCase> { GetExpensesUseCase(expenseRepository = get()) }


}

val repositoryModule = module {
    single<AdminRepository> { AdminRepository(adminDao = get()) }
    single<UserPreferencesRepository> { UserPreferencesRepository(dataStore = get()) }
    single<ProductRepository> { ProductRepository(productDao = get()) }
    single<InventoryRepository> { InventoryRepository(inventoryDao = get()) }
    single<StockRepository> { StockRepository(stockDao = get()) }
    single<DebtRepository> { DebtRepository(debtorDao = get()) }
    single<SalesRepository> { SalesRepository(saleDao = get()) }
    single<SalesDetailRepository> { SalesDetailRepository(salesDetailDao = get()) }
    single<BaseOfDebRepository> { BaseOfDebRepository(baseOfDebtDao = get()) }
    single<ExpenseRepository> { ExpenseRepositoryImpl(expenseDao = get()) }
}