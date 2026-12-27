package com.northfield.bayscope.data.billing

enum class AppTier {
    FREE,
    PRO,
}

enum class PlanOption(
    val productId: String,
    val title: String,
    val fallbackPrice: String,
    val subtitle: String,
    val isBestValue: Boolean = false,
) {
    MONTHLY(
        productId = "bayscope_pro_monthly",
        title = "Monthly Workshop",
        fallbackPrice = "$4.99/mo",
        subtitle = "Cancel anytime on Google Play",
    ),
    YEARLY(
        productId = "bayscope_pro_yearly",
        title = "Annual Pro",
        fallbackPrice = "$34.99/yr",
        subtitle = "Save 42% vs monthly",
        isBestValue = true,
    ),
    LIFETIME(
        productId = "bayscope_pro_lifetime",
        title = "Lifetime Unlock",
        fallbackPrice = "$69.99",
        subtitle = "One-time purchase, forever yours",
    ),
}

data class BillingProductUi(
    val option: PlanOption,
    val formattedPrice: String,
    val isAvailableFromStore: Boolean,
)

data class EntitlementState(
    val tier: AppTier = AppTier.FREE,
    val activeProductId: String? = null,
    val isBillingLive: Boolean = false,
    val isPendingPurchase: Boolean = false,
    val isDebugPreview: Boolean = false,
    val products: List<BillingProductUi> = PlanOption.entries.map {
        BillingProductUi(option = it, formattedPrice = it.fallbackPrice, isAvailableFromStore = false)
    },
    val statusMessage: String = "Free Tier active — offline OBD-II & visual wear tools ready.",
) {
    val isPro: Boolean
        get() = tier == AppTier.PRO
}
