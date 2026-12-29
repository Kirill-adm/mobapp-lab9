package com.example.tasks

import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskListScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<com.example.tasks.MainActivity>()

    @Test
    fun taskList_homeScreen_showsAddButton() {
        composeRule.onNodeWithContentDescription("Новая задача").assertExists()
    }

    @Test
    fun taskList_addButton_opensEntryScreen() {
        composeRule.onNodeWithContentDescription("Новая задача").performClick()
        composeRule.onNodeWithContentDescription("Назад").assertExists()
    }
}
