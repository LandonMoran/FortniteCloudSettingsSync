package com.fortnitecloudsync.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fortnitecloudsync.data.PassPageLine
import com.fortnitecloudsync.data.PassRewardLine
import com.fortnitecloudsync.data.PassesUiState
import com.fortnitecloudsync.data.Session
import com.fortnitecloudsync.eosparties.UrlConnectionTransport
import com.fortnitecloudsync.progress.PassesText
import com.fortnitecloudsync.progress.SeasonPass
import com.fortnitecloudsync.progress.SeasonPassPayload
import com.fortnitecloudsync.progress.SeasonPasses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The Passes tab: read only.
 *
 * The payload gives the season name, the level, the pages and the rewards. The
 * claimed flag comes from the athena profile's purchased_offers. There is no
 * claim call here: a claim spends a Battle Star for good, and the route is not
 * proven on season 44.
 */
class PassesViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(PassesUiState())
    val state: StateFlow<PassesUiState> = _state.asStateFlow()

    private val transport = UrlConnectionTransport()
    private val payload = SeasonPassPayload(transport)
    private var pass: SeasonPass? = null
    private var noticeSeq = 0L

    private fun speak(sentence: String) {
        noticeSeq += 1
        _state.value = _state.value.copy(notice = sentence, noticeId = noticeSeq)
    }

    private fun token(): String? {
        val epic = Session.epicToken()
        if (epic.isNullOrBlank()) {
            speak(Session.lastFailureSentence() ?: "Not signed in. Sign in to read your Battle Pass.")
            return null
        }
        return epic
    }

    fun load() {
        if (_state.value.loaded || _state.value.busy) return
        refresh()
    }

    fun refresh() {
        _state.value = _state.value.copy(busy = true)
        viewModelScope.launch {
            val season = withContext(Dispatchers.IO) { payload.battlePass() }
            if (season == null) {
                _state.value = _state.value.copy(busy = false)
                speak("The Battle Pass could not be read. Check your connection, then refresh it again.")
                return@launch
            }
            val summaries = withContext(Dispatchers.IO) { payload.passes() }
            val account = Session.accountId()
            val bearer = withContext(Dispatchers.IO) { token() }
            val athena = if (account != null && bearer != null) {
                withContext(Dispatchers.IO) { AthenaQuery.read(transport, bearer, account) }
            } else {
                null
            }

            val item = athena?.battlePassItem()
            val claimed = item?.purchasedOffers.orEmpty().toSet()
            val marked = season.withClaimed(claimed)
            pass = marked

            val owned = if (athena != null) {
                SeasonPasses.ownedPasses(summaries, athena.seasonItems)
                    .mapNotNull { owned ->
                        val level = owned.level ?: return@mapNotNull null
                        val max = owned.maxLevel ?: return@mapNotNull null
                        PassesText.ownedPass(owned.name, level, max)
                    }
            } else {
                emptyList()
            }

            _state.value = _state.value.copy(
                loaded = true,
                busy = false,
                seasonName = marked.seasonName,
                levelText = item?.level?.let { PassesText.level(it) }.orEmpty(),
                starsText = item?.seasonTotal?.let { PassesText.battleStars(it) }.orEmpty(),
                pages = marked.pages.map { page ->
                    PassPageLine(
                        number = page.number,
                        label = PassesText.page(page.number, marked.pages.size),
                        rewards = page.rewards.map { reward ->
                            PassRewardLine(
                                offerId = reward.offerId,
                                name = reward.itemName.ifBlank { reward.offerId },
                                priceText = PassesText.price(reward.cost, reward.currency, reward.isFree),
                                description = reward.itemDescription,
                                claimed = reward.claimed
                            )
                        }
                    )
                },
                ownedPasses = owned
            )
        }
    }

    /** Say one reward: its name, its description and whether it is claimed. */
    fun openReward(offerId: String) {
        val row = _state.value.pages.flatMap { it.rewards }.firstOrNull { it.offerId == offerId }
        val reward = pass?.pages.orEmpty()
            .flatMap { it.rewards }
            .firstOrNull { it.offerId == offerId }
        if (row == null && reward == null) {
            speak("That reward is not in this Battle Pass. Refresh the Battle Pass.")
            return
        }
        val name = (row?.name ?: reward?.itemName).orEmpty().ifBlank { offerId }
        val description = (row?.description ?: reward?.itemDescription).orEmpty()
        val price = row?.priceText
            ?: reward?.let { PassesText.price(it.cost, it.currency, it.isFree) }
            ?: ""
        val claimed = row?.claimed ?: reward?.claimed ?: false
        val parts = ArrayList<String>()
        parts.add("Reward. $name")
        if (description.isNotBlank()) parts.add(description)
        if (price.isNotBlank()) parts.add(price)
        parts.add(if (claimed) "Claimed" else "Not claimed")
        speak(parts.joinToString(". ") + ".")
    }
}
