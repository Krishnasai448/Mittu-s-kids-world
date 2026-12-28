package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.content.AbcAndMathContent
import com.example.content.AnimalsAndDailyLifeContent
import com.example.content.AppStrings
import com.example.content.Class1Content
import com.example.content.StoriesAndSongsContent
import com.example.core.model.AppLanguage
import com.example.core.model.FlowerType
import com.example.core.model.WorldId
import com.example.data.local.MittuDatabase
import com.example.data.local.MittuPreferences
import com.example.data.local.MittuRepository
import com.example.data.local.PinSecurity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MittuKidsWorldTest {
    private lateinit var context: Context
    private lateinit var db: MittuDatabase
    private lateinit var repo: MittuRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MittuDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = MittuRepository(context, db.mittuDao(), MittuPreferences(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches Mittu Kids World`() {
        assertEquals("Mittu Kids World", context.getString(R.string.app_name))
    }

    @Test
    fun `all four languages contain complete core content`() {
        assertEquals(26, AbcAndMathContent.letters.size)
        assertTrue(AnimalsAndDailyLifeContent.animals.size >= 12)
        assertTrue(AnimalsAndDailyLifeContent.dailyLessons.size >= 6)
        assertTrue(Class1Content.questions.size >= 12)
        assertTrue(StoriesAndSongsContent.stories.size >= 4)
        assertTrue(StoriesAndSongsContent.songs.size >= 6)

        AppLanguage.entries.forEach { lang ->
            assertTrue(AppStrings.welcomeGreeting.get(lang).isNotBlank())
            assertTrue(AppStrings.abcGarden.get(lang).isNotBlank())
            assertTrue(AppStrings.numberLand.get(lang).isNotBlank())
            AbcAndMathContent.letters.forEach { l ->
                assertTrue(l.meaning.get(lang).isNotBlank())
                assertTrue(l.sentence.get(lang).isNotBlank())
            }
        }
    }

    @Test
    fun `parent PIN hashing and bedtime window logic work accurately`() {
        val hash = PinSecurity.hashPin("4826")
        assertTrue(PinSecurity.isValidFormat("4826"))
        assertFalse(PinSecurity.isValidFormat("12a4"))
        assertTrue(PinSecurity.verifyPin("4826", hash))
        assertFalse(PinSecurity.verifyPin("1234", hash))

        assertTrue(PinSecurity.isBedtimeNow(22, 21, 6))
        assertTrue(PinSecurity.isBedtimeNow(3, 21, 6))
        assertFalse(PinSecurity.isBedtimeNow(14, 21, 6))
    }

    @Test
    fun `room progress stars missions badges and garden flow persist`() = runBlocking {
        repo.ensureTodayMissions()
        val missionsBefore = repo.observeTodayMissions().first()
        assertTrue(missionsBefore.isNotEmpty())

        val earned1 = repo.recordActivityComplete(WorldId.ABC_GARDEN, "letter_A", stars = 3)
        val earned2 = repo.recordActivityComplete(WorldId.ABC_GARDEN, "letter_B", stars = 3)
        val earnedDup = repo.recordActivityComplete(WorldId.ABC_GARDEN, "letter_A", stars = 2)

        assertEquals(3, earned1)
        assertEquals(3, earned2)
        assertEquals(0, earnedDup) // Duplicate lower score should not re-award stars

        val totalStars = repo.totalActivityStarsFlow.first()
        assertEquals(6, totalStars)

        // Rising star badge unlocks at 5 stars
        val badges = repo.badgesFlow.first()
        assertTrue(badges.any { it.badgeId == "badge_first_star" && it.unlocked })

        // Plant & water flower to bloom
        val planted = repo.plantFlower(FlowerType.SUNFLOWER, availableStars = totalStars)
        assertTrue(planted)
        val flower = repo.gardenFlowersFlow.first().first()
        assertFalse(flower.bloomed)
        assertFalse(repo.waterFlower(flower.id))
        assertFalse(repo.waterFlower(flower.id))
        assertTrue(repo.waterFlower(flower.id))
    }
}
