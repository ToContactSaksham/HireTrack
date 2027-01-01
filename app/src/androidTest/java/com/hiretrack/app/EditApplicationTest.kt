package com.hiretrack.app

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.hiretrack.app.ui.edit.EditApplicationActivity
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EditApplicationTest {
    @Test
    fun missingJobTitleShowsError() {
        ActivityScenario.launch(EditApplicationActivity::class.java).use {
            onView(withId(R.id.company)).perform(replaceText("Acme"))
            onView(withId(R.id.saveButton)).perform(scrollTo(), click())
            onView(withText(R.string.error_required)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }
}
