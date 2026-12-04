package ru.profitsw2000.simpletestsscreen.utils

import android.view.View
import android.widget.ProgressBar
import androidx.annotation.DrawableRes
import androidx.test.espresso.matcher.BoundedMatcher
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher
import org.robolectric.Shadows.shadowOf

class CustomMatcher {

    fun withProgress(expectedProgress: Int): Matcher<View> {
        return object : BoundedMatcher<View, ProgressBar>(ProgressBar::class.java) {
            override fun matchesSafely(progressBar: ProgressBar): Boolean {
                return progressBar.progress == expectedProgress
            }

            override fun describeTo(description: Description) {
                description.appendText("with progress: $expectedProgress")
            }
        }
    }

    fun withMax(expectedMax: Int): Matcher<View> {
        return object : BoundedMatcher<View, ProgressBar>(ProgressBar::class.java) {
            override fun matchesSafely(progressBar: ProgressBar): Boolean {
                return progressBar.max == expectedMax
            }

            override fun describeTo(description: Description) {
                description.appendText("with max: $expectedMax")
            }

        }
    }

    fun withBackgroundDrawable(@DrawableRes expectedResId: Int): Matcher<View> {
        return object : TypeSafeMatcher<View>() {
            override fun matchesSafely(view: View): Boolean {
                val background = view.background ?: return false
                val actualResId = shadowOf(background).createdFromResId

                return actualResId == expectedResId
            }

            override fun describeTo(description: Description) {
                description.appendText("with background drawable resource ID: $expectedResId")
            }

        }
    }

}