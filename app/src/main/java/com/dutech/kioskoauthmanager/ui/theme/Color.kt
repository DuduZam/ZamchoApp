package com.dutech.kioskoauthmanager.ui.theme

import androidx.compose.ui.graphics.Color

//val Purple80 = Color(0xFFD0BCFF)
//val PurpleGrey80 = Color(0xFFCCC2DC)
//val Pink80 = Color(0xFFEFB8C8)
//
//val Purple40 = Color(0xFF6650a4)
//val PurpleGrey40 = Color(0xFF625b71)
//val Pink40 = Color(0xFF7D5260)

// ==========================================
// Colores Base
// ==========================================
val Primary = Color(0xFFAD89B5)        // Violet Gray (El color de tu TopAppBar)
val Secondary = Color(0xFFA81F53)      // Deep Red
val Tertiary = Color(0xFFDDCB50)       // Golden Mustard
val Error = Color(0xFFB00020)          // Material Error Red
val Neutral = Color(0xFFF3E5F5)        // Light Lavender
val NeutralVariant = Color(0xFFD1C4E9) // Soft Purple
val OnPrimary = Color(0xFFFFFFFF)      // White

// ==========================================
// Light Theme Colors
// ==========================================
val OnSecondaryLight = Color(0xFFFFFFFF) // Texto blanco sobre fondo rojo
val OnTertiaryLight = Color(0xFF383000)  // Texto oscuro sobre mostaza para leer bien
val OnErrorLight = Color(0xFFFFFFFF)

// Fondos neutros y limpios para el modo claro
val BackgroundLight = Color(0xFFFFFBFF)
val OnBackgroundLight = Color(0xFF1C1B1F)
val SurfaceLight = Color(0xFFFFFBFF)
val OnSurfaceLight = Color(0xFF1C1B1F)

// Variantes de superficie usando tus tonos neutros
val SurfaceVariantLight = Neutral
val OnSurfaceVariantLight = Color(0xFF49454F)

// ==========================================
// Dark Theme Colors
// ==========================================
// En modo oscuro usamos NeutralVariant como Primary para que no lastime la vista
val PrimaryDark = NeutralVariant
val OnPrimaryDark = Color(0xFF381E43)

val SecondaryDark = Color(0xFFFFB2BF)
val OnSecondaryDark = Color(0xFF670029)

val TertiaryDark = Color(0xFFE5D55A)
val OnTertiaryDark = Color(0xFF383000)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)

// Fondos oscuros para el modo Dark
val BackgroundDark = Color(0xFF1C1B1F)
val OnBackgroundDark = Color(0xFFE6E1E5)
val SurfaceDark = Color(0xFF1C1B1F)
val OnSurfaceDark = Color(0xFFE6E1E5)

val SurfaceVariantDark = Color(0xFF49454F)
val OnSurfaceVariantDark = Color(0xFFCAC4D0)
