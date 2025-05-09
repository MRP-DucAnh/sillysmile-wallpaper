package com.ads.admob.billing.factory

import android.app.Activity
import android.app.Application
import android.util.Log
import com.ads.admob.data.IapItem
import com.ads.admob.dialog.IapDialog
import com.ads.admob.listener.BillingClientConnectionListener
import com.ads.admob.listener.PurchaseListener
import com.ads.admob.listener.PurchaseServiceListener
import com.ads.admob.widget.DataWrappers
import com.ads.admob.widget.Security
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.AcknowledgePurchaseResponseListener
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesResult
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.queryPurchasesAsync
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList

internal class IapFactoryImpl(application: Application, iapList: List<IapItem>, private val debugMode: Boolean = false) : IapFactory,
    PurchasesUpdatedListener, AcknowledgePurchaseResponseListener {
    private var billingClient: BillingClient
    private val billingClientConnectionCallback: CopyOnWriteArrayList<BillingClientConnectionListener> =
        CopyOnWriteArrayList()
    private val purchaseServiceListeners: CopyOnWriteArrayList<PurchaseServiceListener> =
        CopyOnWriteArrayList()
    private val productDetails = mutableMapOf<String, ProductDetails?>()
    private var decodedKey: String? = null
    private val listIapOwned = mutableListOf<DataWrappers.PurchaseInfo>()
    private var isConsumable = false

    init {
        val contextLocal = application.applicationContext ?: application
        billingClient =
            BillingClient.newBuilder(contextLocal).setListener(this).enablePendingPurchases()
                .build()
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingServiceDisconnected() {
                Log.d(TAG, "onBillingServiceDisconnected: ")
            }

            override fun onBillingSetupFinished(billingResult: BillingResult) {
                Log.d(TAG, "onBillingSetupFinishedOkay: billingResult: $billingResult")

                when {
                    billingResult.isOk() -> {
                        Log.e(TAG, "onBillingSetupFinished: e2 ${billingClient.isReady}")
                        invokeBillingClientConnectionListener {
                            it.onConnected(true, billingResult.responseCode)
                        }
                        iapList.filter { it.type == BillingClient.ProductType.INAPP }
                            .syncPurchaseItemsToListProduct(onDone = {
                                iapList.filter { it.type == BillingClient.ProductType.SUBS }
                                    .syncPurchaseItemsToListProduct(onDone = {
                                        Log.e(
                                            TAG,
                                            "onBillingSetupFinished: ${productDetails.size}",
                                        )
                                        CoroutineScope(Dispatchers.IO).launch {
                                            queryPurchases()
                                        }
                                    })
                            })
                    }

                    else -> {
                        Log.e(TAG, "onBillingSetupFinished: ")
                        invokeBillingClientConnectionListener {
                            it.onConnected(false, billingResult.responseCode)
                        }
                    }
                }
            }

        })
    }

    private fun BillingResult.isOk(): Boolean {
        return this.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun List<IapItem>.syncPurchaseItemsToListProduct(onDone: () -> Unit) {
        if (!billingClient.isReady) {
            Log.d(TAG, "queryProductDetails. Google billing service is not ready yet.")
            onDone()
            return
        }
        if (this.isEmpty()) {
            Log.d(TAG, "syncPurchaseItemsToListProduct: Data Empty")
            onDone()
            return
        }
        val productList = mutableListOf<QueryProductDetailsParams.Product>()
        this.forEach {
            Log.e(TAG, "syncPurchaseItemsToListProduct: ${it.itemId}")
            productList.add(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.itemId)
                    .setProductType(it.type)
                    .build()
            )
        }
        Log.e(TAG, "syncPurchaseItemsToListProduct: ${productList.size}")

        val params = QueryProductDetailsParams.newBuilder().setProductList(productList)

        billingClient.queryProductDetailsAsync(params.build()) { billingResult, productDetailsList ->
            if (billingResult.isOk()) {
                invokeBillingClientConnectionListener {
                    it.onConnected(
                        true,
                        billingResult.responseCode
                    )
                }
                productDetailsList.forEach {
                    Log.e(TAG, "syncPurchaseItemsToListProduct: ")
                    productDetails[it.productId] = it
                }

                productDetails.mapNotNull { entry ->
                    entry.value?.let {
                        when (it.productType) {
                            BillingClient.ProductType.SUBS -> {
                                entry.key to (it.subscriptionOfferDetails?.getOrNull(0)?.pricingPhases?.pricingPhaseList?.map { pricingPhase ->
                                    DataWrappers.ProductDetails(
                                        title = it.title,
                                        description = it.description,
                                        priceCurrencyCode = pricingPhase.priceCurrencyCode,
                                        price = pricingPhase.formattedPrice,
                                        priceAmount = pricingPhase.priceAmountMicros.div(1000000.0),
                                        billingCycleCount = pricingPhase.billingCycleCount,
                                        billingPeriod = pricingPhase.billingPeriod,
                                        recurrenceMode = pricingPhase.recurrenceMode
                                    )
                                } ?: listOf())
                            }

                            else -> {
                                entry.key to listOf(
                                    DataWrappers.ProductDetails(
                                        title = it.title,
                                        description = it.description,
                                        priceCurrencyCode = it.oneTimePurchaseOfferDetails?.priceCurrencyCode,
                                        price = it.oneTimePurchaseOfferDetails?.formattedPrice,
                                        priceAmount = it.oneTimePurchaseOfferDetails?.priceAmountMicros?.div(
                                            1000000.0
                                        ),
                                        billingCycleCount = null,
                                        billingPeriod = null,
                                        recurrenceMode = ProductDetails.RecurrenceMode.NON_RECURRING
                                    )
                                )
                            }
                        }
                    }
                }.let {
                    updatePrices(it.toMap())
                }
            }
            onDone()
        }

    }

    private fun updatePrices(toMap: Map<String, List<DataWrappers.ProductDetails>>) {
        toMap.forEach { key ->
            Log.e(TAG, "updatePrices: ${toMap}")
        }
    }

    private fun launchBillingFlow(
        activity: Activity,
        sku: String,
        type: String,
        obfuscatedAccountId: String?,
        obfuscatedProfileId: String?
    ) {
        sku.toProductDetails(type) { productDetails ->
            if (productDetails != null) {
                if (debugMode) {
                    activity.runOnUiThread {
                        IapDialog(
                            activity,
                            type,
                            productDetails,
                            object : PurchaseListener {
                                override fun onProductPurchased(purchaseInfo: DataWrappers.PurchaseInfo) {
                                    invokePurchaseServiceListener {
                                        it.onProductPurchased(null)
                                    }
                                    if (type == BillingClient.ProductType.SUBS) {
                                        subscriptionOwned(purchaseInfo, false)
                                    } else {
                                        productOwned(purchaseInfo, false)
                                    }
                                }

                                override fun displayErrorMessage(errorMsg: String?) {
                                    invokePurchaseServiceListener {
                                        it.onPurchaseFailed(null, null)
                                    }
                                }

                                override fun onUserCancelBilling() {
                                    invokePurchaseServiceListener {
                                        it.onPurchaseFailed(null, null)
                                    }
                                }
                            }
                        ).show()
                    }
                } else {
                    val productDetailsParamsList =
                        mutableListOf<BillingFlowParams.ProductDetailsParams>()
                    val builder = BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)

                    if (type == BillingClient.ProductType.SUBS) {
                        productDetails.subscriptionOfferDetails?.getOrNull(0)?.let {
                            builder.setOfferToken(it.offerToken)
                        }
                    }
                    productDetailsParamsList.add(builder.build())
                    val billingFlowParamsBuilder = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(productDetailsParamsList)
                    if (obfuscatedAccountId != null) {
                        billingFlowParamsBuilder.setObfuscatedAccountId(obfuscatedAccountId)
                    }
                    if (obfuscatedProfileId != null) {
                        billingFlowParamsBuilder.setObfuscatedProfileId(obfuscatedProfileId)
                    }
                    val billingFlowParams = billingFlowParamsBuilder.build()
                    val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)
                    Log.d(TAG, "launchBillingFlow: $billingResult")
                }
            }
        }
    }

    /**
     * Get Sku details by sku and type.
     * This method has cache functionality.
     */
    private fun String.toProductDetails(
        type: String,
        done: (productDetails: ProductDetails?) -> Unit = {}
    ) {
        if (!billingClient.isReady) {
            log("buy. Google billing service is not ready yet.(mBillingClient is not ready yet - 001)")
            done(null)
            return
        }

        val productDetailsCached = productDetails[this]
        if (productDetailsCached != null) {
            done(productDetailsCached)
            return
        }

        val productList = mutableListOf<QueryProductDetailsParams.Product>()
        this.forEach {
            productList.add(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.toString())
                    .setProductType(type)
                    .build()
            )
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(productList)
        billingClient.queryProductDetailsAsync(params.build()) { billingResult, productDetailsList ->
            when {
                billingResult.isOk() -> {
                    invokeBillingClientConnectionListener {
                        it.onConnected(
                            true,
                            billingResult.responseCode
                        )
                    }
                    val productDetails: ProductDetails? =
                        productDetailsList.find { it.productId == this }
                    // productDetails[this] = productDetails
                    done(productDetails)
                }

                else -> {
                    log("launchBillingFlow. Failed to get details for sku: $this")
                    done(null)
                }
            }
        }
    }

    override fun buySubscription(activity: Activity, subId: String) {
        if (!subId.isProductReady()) {
            log("buy. Google billing service is not ready yet. (SKU is not ready yet -2)")
            return
        }
        launchBillingFlow(activity, subId, BillingClient.ProductType.SUBS, null, null)
    }

    override fun buyIap(activity: Activity, iapId: String, isConsumable: Boolean) {
        this.isConsumable = isConsumable
        if (!iapId.isProductReady()) {
            log("buy. Google billing service is not ready yet. (SKU is not ready yet -2)")
            return
        }
        launchBillingFlow(activity, iapId, BillingClient.ProductType.INAPP, null, null)
    }

    override fun getPriceById(skuId: String, type: String): String? {
        var price: String? = null
        skuId.toProductDetails(type) {
            if (type == BillingClient.ProductType.INAPP) {
                price = it?.oneTimePurchaseOfferDetails?.formattedPrice
            } else {
                val subsDetail = it?.subscriptionOfferDetails
                val pricingPhaseList = subsDetail?.last()?.pricingPhases?.pricingPhaseList
                price = pricingPhaseList?.first()?.formattedPrice
            }
        }
        return price
    }


    override fun registerBillingClientConnectionListener(adCallback: BillingClientConnectionListener) {
        billingClientConnectionCallback.add(adCallback)
    }

    override fun unregisterAllBillingClientConnectionListener() {
        billingClientConnectionCallback.clear()
    }


    override fun unregisterBillingClientConnectionListener(adCallback: BillingClientConnectionListener) {
        billingClientConnectionCallback.remove(adCallback)
    }

    private fun invokeBillingClientConnectionListener(action: (adCallback: BillingClientConnectionListener) -> Unit) {
        billingClientConnectionCallback.forEach(action)
    }

    override fun registerPurchaseServiceListener(adCallback: PurchaseServiceListener) {
        purchaseServiceListeners.add(adCallback)
    }

    override fun unregisterPurchaseServiceListener(adCallback: PurchaseServiceListener) {
        purchaseServiceListeners.remove(adCallback)
    }

    override fun unregisterAllPurchaseServiceListener() {
        purchaseServiceListeners.clear()
    }

    private fun invokePurchaseServiceListener(action: (adCallback: PurchaseServiceListener) -> Unit) {
        purchaseServiceListeners.forEach(action)
    }

    companion object {
        private val TAG = IapFactoryImpl::class.simpleName
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        val responseCode = billingResult.responseCode
        val debugMessage = billingResult.debugMessage
        Log.d(TAG, "onPurchasesUpdated: responseCode:$responseCode debugMessage: $debugMessage")
        if (!billingResult.isOk()) {
            updateFailedPurchases(purchases?.map { getPurchaseInfo(it) }, responseCode)
        }
        when (responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                Log.d(TAG, "onPurchasesUpdated. purchase: $purchases")
                processPurchases(purchases)
            }

            BillingClient.BillingResponseCode.USER_CANCELED ->
                log("onPurchasesUpdated: User canceled the purchase")

            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                log("onPurchasesUpdated: The user already owns this item")
                //item already owned? call queryPurchases to verify and process all such items
                CoroutineScope(Dispatchers.IO).launch {
                    queryPurchases()
                }
            }

            BillingClient.BillingResponseCode.DEVELOPER_ERROR ->
                Log.e(
                    TAG, "onPurchasesUpdated: Developer error means that Google Play " +
                            "does not recognize the configuration. If you are just getting started, " +
                            "make sure you have configured the application correctly in the " +
                            "Google Play Console. The SKU product ID must match and the APK you " +
                            "are using must be signed with release keys."
                )
        }
    }

    private fun processPurchases(purchasesList: List<Purchase>?, isRestore: Boolean = false) {
        if (!purchasesList.isNullOrEmpty()) {
            Log.d(TAG, "processPurchases: " + purchasesList.size + " purchase(s)")
            purchases@ for (purchase in purchasesList) {
                // The purchase is considered successful in both PURCHASED and PENDING states.
                val purchaseSuccess = purchase.purchaseState == Purchase.PurchaseState.PURCHASED
                        || purchase.purchaseState == Purchase.PurchaseState.PENDING

                if (purchaseSuccess && purchase.products[0].isProductReady()) {
                    if (!isSignatureValid(purchase)) {
                        log("processPurchases. Signature is not valid for: $purchase")
                        updateFailedPurchase(getPurchaseInfo(purchase))
                        continue@purchases
                    }

                    // Grant entitlement to the user.
                    val productDetails = productDetails[purchase.products[0]]
                    when (productDetails?.productType) {
                        BillingClient.ProductType.INAPP -> {
                            // Consume the purchase
                            when {
                                purchase.purchaseState == Purchase.PurchaseState.PURCHASED -> {
                                    if (isConsumable) {
                                        tryConsume(purchase)
                                    } else {
                                        acknowledgePurchase(purchase)
                                    }
                                }
                            }
                        }

                        BillingClient.ProductType.SUBS -> {
                            subscriptionOwned(getPurchaseInfo(purchase), isRestore)
                        }
                    }

                    // If the state is PURCHASED, acknowledge the purchase if it hasn't been acknowledged yet.
                    if (!purchase.isAcknowledged && purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken).build()
                        billingClient.acknowledgePurchase(acknowledgePurchaseParams, this)
                    }
                } else {
                    Log.e(
                        TAG, "processPurchases failed. purchase: $purchase " +
                                "purchaseState: ${purchase.purchaseState} isSkuReady: ${purchase.products[0].isProductReady()}"
                    )
                    updateFailedPurchase(getPurchaseInfo(purchase))
                }
            }
        } else {
            log("processPurchases: with no purchases")
        }

    }

    private fun tryConsume(purchase: Purchase) {
        billingClient.consumeAsync(
            ConsumeParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken).build()
        ) { billingResult, _ ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    productOwned(getPurchaseInfo(purchase), false)
                }

                else -> {
                    Log.d(
                        TAG,
                        "Handling consumables : Error during consumption attempt -> ${billingResult.debugMessage}"
                    )
                    updateFailedPurchase(
                        getPurchaseInfo(purchase),
                        billingResult.responseCode
                    )
                }
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken).build()
        billingClient.acknowledgePurchase(acknowledgePurchaseParams) { result ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                productOwned(getPurchaseInfo(purchase), false)
            } else {
                Log.d(
                    TAG,
                    "Handling consumables : Error during consumption attempt -> ${result.debugMessage}"
                )
                updateFailedPurchase(
                    getPurchaseInfo(purchase),
                    result.responseCode
                )
            }
        }
    }

    override fun isProductPurchased(): Boolean {
        return listIapOwned.isNotEmpty()
    }

    override fun getProductPurchaseList(): List<DataWrappers.PurchaseInfo> {
        return listIapOwned
    }


    private fun subscriptionOwned(purchaseInfo: DataWrappers.PurchaseInfo, isRestore: Boolean) {
        listIapOwned.add(purchaseInfo)
        if (isRestore) {
            invokePurchaseServiceListener {
                it.onProductRestored(purchaseInfo)
            }
        } else {
            invokePurchaseServiceListener {
                it.onProductPurchased(purchaseInfo)
            }
        }
    }

    private fun productOwned(purchaseInfo: DataWrappers.PurchaseInfo, isRestore: Boolean) {
        listIapOwned.add(purchaseInfo)
        if (isRestore) {
            invokePurchaseServiceListener {
                it.onProductRestored(purchaseInfo)
            }
        } else {
            invokePurchaseServiceListener {
                it.onProductPurchased(purchaseInfo)
            }
        }
    }

    private fun isSignatureValid(purchase: Purchase): Boolean {
        val key = decodedKey ?: return true
        return Security.verifyPurchase(key, purchase.originalJson, purchase.signature)
    }

    private fun getPurchaseInfo(purchase: Purchase): DataWrappers.PurchaseInfo {
        return DataWrappers.PurchaseInfo(
            purchase.purchaseState,
            purchase.developerPayload,
            purchase.isAcknowledged,
            purchase.isAutoRenewing,
            purchase.orderId,
            purchase.originalJson,
            purchase.packageName,
            purchase.purchaseTime,
            purchase.purchaseToken,
            purchase.signature,
            purchase.products[0],
            purchase.accountIdentifiers
        )
    }

    /**
     * Query Google Play Billing for existing purchases.
     * New purchases will be provided to the PurchasesUpdatedListener.
     */
    private suspend fun queryPurchases() {
        val inAppResult: PurchasesResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )
        processPurchases(inAppResult.purchasesList, isRestore = true)
        val subsResult: PurchasesResult = billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        processPurchases(subsResult.purchasesList, isRestore = true)
    }


    private fun log(message: String) {
        Log.d(TAG, message)
    }

    private fun String.isProductReady(): Boolean {
        return productDetails.containsKey(this) && productDetails[this] != null
    }

    private fun updateFailedPurchases(
        purchaseInfo: List<DataWrappers.PurchaseInfo>?,
        responseCode: Int
    ) {
        purchaseInfo?.forEach { purchase ->
            invokePurchaseServiceListener { it.onPurchaseFailed(purchase, responseCode) }
        }
    }

    private fun updateFailedPurchase(
        purchaseInfo: DataWrappers.PurchaseInfo? = null,
        billingResponseCode: Int? = null
    ) {
        invokePurchaseServiceListener { it.onPurchaseFailed(purchaseInfo, billingResponseCode) }
    }

    override fun onAcknowledgePurchaseResponse(billingResult: BillingResult) {
        log("onAcknowledgePurchaseResponse: billingResult: $billingResult")
        if (!billingResult.isOk()) {
            updateFailedPurchase(billingResponseCode = billingResult.responseCode)
        }
    }
}