package com.fortnitecloudsync.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// The shape of the battle pass payload: offers with rewards, kept in pages.
private const val BATTLE_PASS = """
{"seasonName":"Infinite Season 1","seasonNumber":44,"maxLevel":200,
 "pages":[
  {"page":1,"rewards":[
    {"offer":{"id":"5B20A4B64DB0CA24180F9FB95EEE4D0B","currency":"AthenaBattleStar","cost":1,
              "isFreeReward":false},
     "rewards":[{"item":{"name":"Sprout Keep Farmer","description":"A farmer of sprouts.",
                      "type":{"template":"AthenaCharacter:Character_SproutKeep_Farm"},
                      "set":{"name":"Sprout"}}}]},
    {"offer":{"id":"offer-free-one","currency":"AthenaBattleStar","cost":0,"isFreeReward":true},
     "rewards":[{"item":{"name":"Free Spray","description":"A spray.",
                      "type":{"template":"AthenaSpray:spray_free"},"set":{"name":""}}}]}
  ]},
  {"page":2,"rewards":[
    {"offer":{"id":"offer-two","currency":"AthenaBattleStar","cost":5,"isFreeReward":false},
     "rewards":[{"item":{"name":"Pickaxe Thing","description":"A pickaxe.",
                      "type":{"template":"AthenaPickaxe:pickaxe_id_thing"},"set":{"name":"Set Two"}}}]}
  ]}
 ]}
"""

private const val LIST = """
[{"id":"br","name":"Battle Pass","maxLevel":200,"seasonNumber":44},
 {"id":"juno","name":"LEGO Pass","maxLevel":29,"seasonNumber":8},
 {"id":"music","name":"Music Pass","maxLevel":29,"seasonNumber":16}]
"""

class PassesTest {

    @Test
    fun the_battle_pass_keeps_the_payload_order_and_its_offers() {
        val pass = SeasonPasses.parseBattlePass(BATTLE_PASS)!!

        assertEquals("Infinite Season 1", pass.seasonName)
        assertEquals(44, pass.seasonNumber)
        assertEquals(200, pass.maxLevel)
        assertEquals(2, pass.pages.size)
        assertEquals(3, pass.rewardCount)
        assertEquals(listOf(1, 2), pass.pages.map { it.number })

        val first = pass.pages.first().rewards.first()
        assertEquals("5B20A4B64DB0CA24180F9FB95EEE4D0B", first.offerId)
        assertEquals("AthenaBattleStar", first.currency)
        assertEquals(1, first.cost)
        assertFalse(first.isFree)
        assertEquals("Sprout Keep Farmer", first.itemName)
        assertEquals("AthenaCharacter:Character_SproutKeep_Farm", first.templateId)
        assertEquals("Sprout", first.setName)
    }

    @Test
    fun the_claimed_flag_comes_from_the_profile_purchased_offers() {
        val pass = SeasonPasses.parseBattlePass(BATTLE_PASS)!!
        val marked = pass.withClaimed(setOf("5B20A4B64DB0CA24180F9FB95EEE4D0B"))

        val rewards = marked.pages.flatMap { it.rewards }
        assertTrue(rewards.first { it.offerId == "5B20A4B64DB0CA24180F9FB95EEE4D0B" }.claimed)
        assertFalse(rewards.first { it.offerId == "offer-free-one" }.claimed)
        assertFalse(rewards.first { it.offerId == "offer-two" }.claimed)
    }

    @Test
    fun a_free_reward_says_free_and_a_paid_one_names_its_stars() {
        assertEquals("free", PassesText.price(0, "AthenaBattleStar", true))
        assertEquals("free", PassesText.price(0, "AthenaBattleStar", false))
        assertEquals("5 Battle Stars", PassesText.price(5, "AthenaBattleStar", false))
    }

    @Test
    fun the_page_line_is_the_payload_grouping() {
        assertEquals("page 1 of 26", PassesText.page(1, 26))
    }

    @Test
    fun only_a_pass_he_owns_an_item_for_is_shown() {
        val summaries = SeasonPasses.parsePassList(LIST)
        assertEquals(3, summaries.size)

        val seasonItems = listOf(
            SeasonItem(
                templateId = "AthenaSeason:junoseason08pass_seasonasset",
                itemId = "leg-guid",
                level = 20,
                seasonTotal = 3,
                purchasedOffers = emptyList()
            )
        )
        val owned = SeasonPasses.ownedPasses(summaries, seasonItems)

        assertEquals(1, owned.size)
        assertEquals("LEGO Pass", owned.single().name)
        assertEquals(20, owned.single().level)
        assertEquals(29, owned.single().maxLevel)
        assertEquals("LEGO Pass, level 20 of 29", PassesText.ownedPass("LEGO Pass", 20, 29))
    }

    @Test
    fun a_pass_with_no_item_and_no_level_says_nothing() {
        val owned = SeasonPasses.ownedPasses(SeasonPasses.parsePassList(LIST), emptyList())

        assertTrue(owned.isEmpty())
    }

    @Test
    fun a_body_that_is_not_a_pass_is_refused() {
        assertEquals(null, SeasonPasses.parseBattlePass("not json"))
        assertEquals(null, SeasonPasses.parseBattlePass("""{"pages":[]}"""))
        assertTrue(SeasonPasses.parsePassList("not json").isEmpty())
    }
}
