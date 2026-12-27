package com.mse.expensesplit

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mse.expensesplit.data.Group
import com.mse.expensesplit.data.GroupStore
import com.mse.expensesplit.ui.screens.GroupScreen
import com.mse.expensesplit.ui.theme.ExpenseSplitTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GroupScreenValidationTest {
    @get:Rule
    val rule = createComposeRule()

    private lateinit var group: Group

    @Before
    fun setUp() {
        GroupStore.resetForTests()
        group = GroupStore.createGroup("Week4 UI")
        listOf("Sara", "Ali", "Nima").forEach { GroupStore.addMember(group.id, it) }
        rule.setContent { ExpenseSplitTheme { GroupScreen(group.id) } }
    }

    @After
    fun tearDown() {
        GroupStore.resetForTests()
    }

    @Test
    fun incompleteExpense_showsVisibleFieldErrors_andLeavesReceiptEmpty() {
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()
        listOf("titleError", "amountError", "payerError", "participantsError").forEach {
            rule.onNodeWithTag(it).performScrollTo().assertIsDisplayed()
        }
        rule.onNodeWithTag("receiptEmpty").performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithTag("receiptRow").assertCountEquals(0)
    }

    @Test
    fun savedExpenses_settleTheEntireHistory() {
        saveExpense("Taxi", "90000", "Sara")
        rule.onNodeWithTag("receiptTotal").performScrollTo().assertTextEquals("Total: 90,000 tomans")
        rule.onNodeWithText("Ali pays Sara 30,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Sara 30,000 tomans").performScrollTo().assertIsDisplayed()
        saveExpense("Dinner", "60000", "Ali")
        rule.onNodeWithTag("receiptTotal").performScrollTo().assertTextEquals("Total: 150,000 tomans")
        rule.onAllNodesWithTag("receiptRow").assertCountEquals(2)
        rule.onNodeWithText("Nima pays Sara 40,000 tomans").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Nima pays Ali 10,000 tomans").performScrollTo().assertIsDisplayed()
    }

    private fun saveExpense(title: String, amount: String, payer: String) {
        rule.onNodeWithTag("expenseTitle").performScrollTo().performTextInput(title)
        rule.onNodeWithTag("expenseAmount").performScrollTo().performTextInput(amount)
        rule.onNodeWithTag("payer").performScrollTo().performClick()
        rule.onNode(hasText(payer) and hasAnyAncestor(isPopup()), useUnmergedTree = true).performClick()
        listOf("Sara", "Ali", "Nima").forEach {
            rule.onNodeWithTag("participant_$it").performScrollTo().performClick()
        }
        rule.onNodeWithTag("saveExpense").performScrollTo().performClick()
    }
}
