package com.campusstay.newcampusstay

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.campusstay.newcampusstay.ui.home.ChatsShortcut
import com.campusstay.newcampusstay.ui.home.LandlordHomeScreen
import com.campusstay.newcampusstay.ui.home.SavedShortcut
import com.campusstay.newcampusstay.ui.theme.CampusStayTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CampusStayUiTests {
    @get:Rule val rule = createComposeRule()

    @Test fun savedButtonShowsCountAndOpensSaved() {
        var opened = false
        rule.setContent { CampusStayTheme { SavedShortcut(count = 4, priceDrops = 1, onClick = { opened = true }) } }
        rule.onNodeWithText("Saved").assertIsDisplayed()
        rule.onNodeWithText("4", substring = false).assertIsDisplayed()
        rule.onNodeWithText("Saved").performClick()
        assertTrue(opened)
    }

    @Test fun chatsButtonShowsOnlyNewCountAndOpensChats() {
        var opened = false
        rule.setContent { CampusStayTheme { ChatsShortcut(newCount = 2, signedIn = true, onClick = { opened = true }) } }
        rule.onNodeWithText("Chats").assertIsDisplayed()
        rule.onNodeWithText("2 NEW").assertIsDisplayed()
        rule.onNodeWithText("Chats").performClick()
        assertTrue(opened)
    }

    @Test fun chatsButtonShowsNothingWhenNoNewMessages() {
        rule.setContent { CampusStayTheme { ChatsShortcut(newCount = 0, signedIn = true, onClick = {}) } }
        rule.onNodeWithText("Chats").assertIsDisplayed()
        rule.onNodeWithText("NEW", substring = true).assertDoesNotExist()
    }

    @Test fun guestLandlordPageAsksToSignIn() {
        var asked = false
        rule.setContent { CampusStayTheme { LandlordHomeScreen(signedIn = false, onSignIn = { asked = true }, onDashboard = {}, onListProperty = {}) } }
        rule.onNodeWithText("List your property free").assertIsDisplayed()
        rule.onNodeWithText("Sign in to list a property").performClick()
        assertTrue(asked)
    }

    @Test fun signedInLandlordSeesDashboardButton() {
        rule.setContent { CampusStayTheme { LandlordHomeScreen(signedIn = true, onSignIn = {}, onDashboard = {}, onListProperty = {}) } }
        rule.onNodeWithText("Open dashboard").assertIsDisplayed()
    }
}
