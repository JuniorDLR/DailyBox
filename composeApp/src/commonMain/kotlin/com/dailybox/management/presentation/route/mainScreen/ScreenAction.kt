package com.dailybox.management.presentation.route.mainScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_config
import dailybox.composeapp.generated.resources.ic_dollar
import dailybox.composeapp.generated.resources.ic_download
import dailybox.composeapp.generated.resources.ic_sort_19
import dailybox.composeapp.generated.resources.ic_sort_91
import dailybox.composeapp.generated.resources.ic_sort_az
import dailybox.composeapp.generated.resources.ic_sort_za
import dailybox.composeapp.generated.resources.ic_stock_log
import dailybox.composeapp.generated.resources.ic_top_seller
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


sealed interface ScreenAction {
    val text: String
    val icon: Painter
        @Composable
        get
}

sealed class DashBoardOption(
    override val text: String,
    private val iconResource: DrawableResource
) : ScreenAction {

    override val icon: Painter
        @Composable
        get() = painterResource(resource = iconResource)


    object TopSellingProducts : DashBoardOption(text = "Productos mas vendidos", iconResource = Res.drawable.ic_top_seller)
    object DownloadReports : DashBoardOption(text = "Descargar reportes", iconResource = Res.drawable.ic_download)
    object CustomLayout : DashBoardOption(text = "Personalizar", iconResource = Res.drawable.ic_config)

}


sealed class InventoryOption(
    override val text: String,
    private val iconResource: DrawableResource
) : ScreenAction {

    override val icon: Painter
        @Composable
        get() = painterResource(resource = iconResource)

    object NameAZ : InventoryOption(text = "Nombre (A-Z)", iconResource = Res.drawable.ic_sort_az)
    object NameZA : InventoryOption(text = "Nombre (Z-A)", iconResource = Res.drawable.ic_sort_za)
    object PriceLowToHigh : InventoryOption(text = "Precio (Menor a Mayor)", iconResource = Res.drawable.ic_dollar)
    object PriceHighToLow : InventoryOption(text = "Precio (Mayor a menor)", iconResource = Res.drawable.ic_dollar)
    object AmountLowToHigh : InventoryOption(text = "Cantidad (Menor a Mayor)", iconResource = Res.drawable.ic_sort_19)
    object AmountHighToLow : InventoryOption(text = "Cantidad (Mayor a Menor)", iconResource =Res.drawable.ic_sort_91)
    object InventoryMovement : InventoryOption(text = "Movimientos de inventario", iconResource =Res.drawable.ic_stock_log)


}