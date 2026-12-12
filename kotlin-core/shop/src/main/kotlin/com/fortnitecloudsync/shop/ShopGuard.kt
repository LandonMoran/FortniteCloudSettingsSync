package com.fortnitecloudsync.shop

/**
 * Proof that one offer was asked for twice: the item with its price, then the
 * question `Buy <name> for <n> V-Bucks?`. Only [BuyGuard] makes one, so no
 * screen and no list tap can send a buy on its own.
 */
class ConfirmedBuy internal constructor(val offer: ShopOffer) {
    val offerId: String get() = offer.offerId
    val price: Int get() = offer.vbucks ?: 0
}

/**
 * The two-step buy guard.
 *
 * Step one, [ask], only opens the question and sends nothing. Step two,
 * [confirm], is the only place a [ConfirmedBuy] is made. A confirmed offer is
 * used up at once, so a second press cannot buy twice.
 */
class BuyGuard {

    /** The offer whose second question is open, or null. */
    var asking: ShopOffer? = null
        private set

    /** First press: say the item and the price, and open the question. */
    fun ask(offer: ShopOffer): ShopOffer? {
        if (offer.vbucks == null) return null
        asking = offer
        return offer
    }

    /** Step back from the question. Nothing was sent. */
    fun cancel() {
        asking = null
    }

    /** Second press: the buy may go now. */
    fun confirm(): ConfirmedBuy? {
        val offer = asking ?: return null
        asking = null
        return ConfirmedBuy(offer)
    }
}

/**
 * The question the second press answers, in the words the screen says.
 * `Buy The Best Cat for 1,200 V-Bucks?`
 */
object BuyQuestion {
    fun text(offer: ShopOffer): String {
        val price = offer.vbucks?.let { ShopName.vbucks(it) } ?: ShopOffer.NO_PRICE
        return "Buy ${offer.name} for $price?"
    }
}
