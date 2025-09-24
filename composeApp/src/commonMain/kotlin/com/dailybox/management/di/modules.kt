package com.dailybox.management.di

import com.dailybox.management.ui.authentication.login.LoginViewModel
import com.dailybox.management.ui.authentication.signup.SigUpViewModel
import com.dailybox.management.ui.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.ui.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.ui.route.mainScreen.MainViewModel
import com.dailybox.management.ui.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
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
}