package com.bansi.hisaab.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {
    @Serializable
    data object ProfileSetup : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data class CustomerDetail(val customerId: Long) : Screen

    @Serializable
    data class AddOrder(val customerId: Long) : Screen

    @Serializable
    data class AddAdvance(val customerId: Long) : Screen

    @Serializable
    data class InvoicePreview(val customerId: Long) : Screen
}
