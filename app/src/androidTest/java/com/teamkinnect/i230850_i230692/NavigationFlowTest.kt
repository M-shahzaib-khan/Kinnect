package com.teamkinnect.i230850_i230692

import android.app.Activity
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.Espresso.pressBackUnconditionally
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.RootMatchers.isDialog
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Espresso tests for two critical user workflows.
 * Run them from Android Studio (right-click this file → Run) on a device or emulator;
 * turning off system animations in Developer options makes them more reliable.
 */
@RunWith(AndroidJUnit4::class)
class NavigationFlowTest {

    /** Home → Comments → Back returns to Home. */
    @Test
    fun homeToCommentsAndBack() {
        ActivityScenario.launch(HomeActivity::class.java).use {
            onView(withId(R.id.btnComment)).perform(scrollTo(), click())
            onView(withId(R.id.commentList)).check(matches(isDisplayed()))

            pressBack()

            onView(withId(R.id.feedScroll)).check(matches(isDisplayed()))
        }
    }

    /** Log in → Menu tab → Log out lands on Log in, and Back then leaves the app (empty back stack). */
    @Test
    fun loginThenMenuLogOutClearsBackStack() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            onView(withId(R.id.btnLogin)).perform(scrollTo(), click())
            onView(withId(R.id.tabMenu)).perform(click())

            onView(withId(R.id.btnLogOut)).perform(scrollTo(), click())
            // Confirm in the "Log out of Kinnect?" dialog
            onView(withId(android.R.id.button1)).inRoot(isDialog()).perform(click())

            onView(withId(R.id.btnLogin)).check(matches(isDisplayed()))

            // Log in is now the only screen: Back closes the app instead of returning to Menu or Home
            pressBackUnconditionally()
            assertTrue("Nothing should be left on the back stack", resumedActivities().isEmpty())
        }
    }

    private fun resumedActivities(): Collection<Activity> {
        var resumed: Collection<Activity> = emptyList()
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            resumed = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
        }
        return resumed
    }
}
