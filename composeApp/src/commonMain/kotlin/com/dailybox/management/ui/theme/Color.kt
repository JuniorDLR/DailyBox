package com.dailybox.management.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush


// PALETA DE COLORES DE LA APLICACIÓN DAILYBOX


// PANTALLA DE SPLASH
val splashBackground = Color(0xFF10B981) // Fondo verde de la pantalla de carga
val splashIconBackground = Color(0xFFFFFFFF) // Fondo blanco del icono en splash
val splashIconColor = Color(0xFF10B981) // Color verde del icono en splash
val splashTitleColor = Color(0xFFFFFFFF) // Color blanco del título en splash
val splashSubtitleColor = Color(0xFFE5E7EB) // Color gris claro del subtítulo en splash

// PANTALLA DE LOGIN Y REGISTRO
val authIconBackground = Color(0xFFB8F8D5) // Fondo verde claro del icono en login/registro
val authIconColor = Color(0xFF10B981) // Color verde del icono en login/registro
val authTitleColor = Color(0xFF10B981) // Color verde del título en login/registro
val authSubtitleColor = Color(0xFF6B7280) // Color gris del subtítulo en login/registro
val inputBorderColor = Color(0xFFD1D5DB) // Color gris del borde de inputs
val inputFocusRingColor = Color(0xFF10B981) // Color verde del ring de focus en inputs
val inputIconColor = Color(0xFF9CA3AF) // Color gris de los iconos en inputs
val inputIconFocusColor = Color(0xFF10B981) // Color verde de iconos en focus
val inputIconErrorColor = Color(0xFFEF4444) // Color rojo de iconos en error
val loginButtonBackground = Color(0xFF10B981) // Fondo verde del botón de login
val loginButtonHoverBackground = Color(0xFF059669) // Fondo verde oscuro en hover
val loginButtonTextColor = Color(0xFFFFFFFF) // Color blanco del texto del botón
val secondaryButtonTextColor = Color(0xFF6B7280) // Color gris del texto de botones secundarios
val secondaryButtonHoverBackground = Color(0xFFF3F4F6) // Fondo gris claro en hover
val linkTextColor = Color(0xFF10B981) // Color verde de los enlaces

// NAVEGACIÓN INFERIOR
val bottomNavBackground = Color(0xFFFFFFFF) // Fondo blanco de la navegación inferior
val navItemInactiveColor = Color(0xFF9CA3AF) // Color gris de elementos inactivos
val navItemActiveColor = Color(0xFF10B981) // Color verde del elemento activo

// BOTÓN FLOTANTE DE ACCIÓN
val fabBackground = Color(0xFF10B981) // Fondo verde del botón flotante
val fabTextColor = Color(0xFFFFFFFF) // Color blanco del icono del FAB
val fabShadowColor = Color(0x1A000000) // Color de sombra del FAB

// MODALES
val modalOverlayBackground = Color(0x80000000) // Fondo negro con transparencia del overlay
val modalBackground = Color(0xFFFFFFFF) // Fondo blanco de los modales
val modalTitleColor = Color(0xFF1F2937) // Color gris oscuro de títulos de modales
val modalTextColor = Color(0xFF6B7280) // Color gris del texto de modales
val modalCloseButtonColor = Color(0xFF9CA3AF) // Color gris del botón de cerrar
val modalCloseButtonHoverColor = Color(0xFF6B7280) // Color gris oscuro en hover

// BOTONES DE MODALES
val modalPrimaryButtonBackground = Color(0xFF10B981) // Fondo verde de botones principales
val modalPrimaryButtonHoverBackground = Color(0xFF059669) // Fondo verde oscuro en hover
val modalPrimaryButtonTextColor = Color(0xFFFFFFFF) // Color blanco del texto
val modalSecondaryButtonBackground = Color(0xFFF3F4F6) // Fondo gris claro de botones secundarios
val modalSecondaryButtonTextColor = Color(0xFF6B7280) // Color gris del texto
val modalDangerButtonBackground = Color(0xFFEF4444) // Fondo rojo de botones de peligro
val modalDangerButtonHoverBackground = Color(0xFFDC2626) // Fondo rojo oscuro en hover

// CARDS Y ELEMENTOS INTERACTIVOS
val cardHoverBackground = Color(0xFFE2E8F0) // Fondo gris claro en hover de cards
val cardActiveBackground = Color(0xFFE2E8F0) // Fondo gris claro en estado activo
val cardShadowColor = Color(0x1A000000) // Color de sombra de cards

// FILTROS Y BOTONES DE FILTRO
val filterButtonBackground = Color(0xFFF3F4F6) // Fondo gris claro de botones de filtro
val filterButtonTextColor = Color(0xFF6B7280) // Color gris del texto de filtros
val filterButtonBorderColor = Color(0xFFE5E7EB) // Color gris del borde de filtros
val filterButtonActiveBackground = Color(0xFF10B981) // Fondo verde de filtros activos
val filterButtonActiveTextColor = Color(0xFFFFFFFF) // Color blanco de filtros activos
val filterButtonHoverBackground = Color(0xFFE5E7EB) // Fondo gris en hover de filtros

// TABLAS
val tableHeaderBackground = Color(0xFFF9FAFB) // Fondo gris muy claro de headers de tabla
val tableHeaderTextColor = Color(0xFF374151) // Color gris oscuro del texto de headers
val tableRowTextColor = Color(0xFF6B7280) // Color gris del texto de filas
val tableBorderColor = Color(0xFFE5E7EB) // Color gris de bordes de tabla

// GRÁFICOS
val chartBorderColor = Color(0xFF10B981) // Color verde del borde del gráfico
val chartBackgroundColor = Color(0x1A10B981) // Color verde con transparencia del área del gráfico

// ESTADOS DE VALIDACIÓN
val inputErrorBorderColor = Color(0xFFEF4444) // Color rojo del borde en error
val inputErrorIconColor = Color(0xFFEF4444) // Color rojo del icono en error

// LOADING SPINNER
val spinnerBorderColor = Color(0xFFF3F3F3) // Color gris del borde del spinner
val spinnerActiveColor = Color(0xFF3498DB) // Color azul del spinner activo

// TOAST NOTIFICATIONS
val toastSuccessBackground = Color(0xFF10B981) // Fondo verde de toast de éxito
val toastSuccessTextColor = Color(0xFFFFFFFF) // Color blanco del texto de toast

// FONDO PRINCIPAL DE LA APLICACIÓN
val appBackgroundColor = Color(0xFFF3F4F6) // Fondo gris claro de toda la aplicación

// BRUSHES PARA CARDS
val dashboardCardBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF10B981), // Verde principal
        Color(0xFF059669)  // Verde más oscuro
    )
)

//Stock
val backgroundTypeContainer = Color(0xFFF0FDFA)
val borderTypeContainer = Color(0xFFB2F5EA)
val backgroundIconType = Color(0xFFCCFBF1)
val iconType = Color(0xFF0D9488)
val textTypeLabel = Color(0xFF6B7280)
val textTypeValue = Color(0xFF1F2937)

val backgroundStockContainer = Color(0xFFEFF6FF)
val borderStockContainer = Color(0xFFDBEAFE)
val backgroundIconStock = Color(0xFFDBEAFE)
val iconStock = Color(0xFF2563EB)
val textStockLabel = Color(0xFF6B7280)
val textStockValue = Color(0xFF1F2937)
val textStockAccent = Color(0xFF2563EB)
val backgroundDateContainer = Color(0xFFF0FDF4)
val borderDateContainer = Color(0xFFBBF7D0)
val backgroundIconDate = Color(0xFFBBF7D0)
val iconDate = Color(0xFF16A34A)
val textDateLabel = Color(0xFF6B7280)
val textDateValue = Color(0xFF1F2937)
val textDateAccent = Color(0xFF16A34A)

val backgroundField = Color(0xFFFFFFFF)
val borderField = Color(0xFFE5E7EB)

// SOMBRAS
val shadowDark = Color(0x80000000) // Negro con transparencia para sombras oscuras
val shadowLight = Color(0x1A000000) // Negro con baja transparencia para sombras suaves

// FOCUS RING
val focusRingColor = Color(0xFF10B981) // Color verde del ring de focus
val focusRingLightColor = Color(0x1A10B981) // Color verde con transparencia del ring de focus

