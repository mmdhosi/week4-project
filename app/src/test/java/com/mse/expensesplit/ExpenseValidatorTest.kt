package com.mse.expensesplit

import com.mse.expensesplit.data.ExpenseValidator
import com.mse.expensesplit.data.Member
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ExpenseValidatorTest {
    private val sara = Member(id = "sara", name = "Sara")
    private val members = listOf(sara)

    @Test
    fun validate_zeroAmount_returnsAmountError() {
        val errors = ExpenseValidator.validate("Taxi", "0", sara.id, setOf(sara.id), members)
        assertNotNull(errors.amount)
    }

    @Test
    fun validate_noParticipants_returnsParticipantsError() {
        val errors = ExpenseValidator.validate("Taxi", "90000", sara.id, emptySet(), members)
        assertNotNull(errors.participants)
    }

    @Test
    fun validate_mixedGroupAndUnknownParticipants_returnsParticipantsError() {
        val errors = ExpenseValidator.validate("Taxi", "90000", sara.id, setOf(sara.id, "outsider"), members)
        assertNull(errors.title)
        assertNull(errors.amount)
        assertNull(errors.payer)
        assertNotNull(errors.participants)
    }

    @Test
    fun validate_titleOver100Characters_returnsTitleError() {
        assertNull(ExpenseValidator.validate("x".repeat(100), "90000", sara.id, setOf(sara.id), members).title)
        val errors = ExpenseValidator.validate("x".repeat(101), "90000", sara.id, setOf(sara.id), members)
        assertNull(errors.amount)
        assertNull(errors.payer)
        assertNull(errors.participants)
        assertNotNull(errors.title)
    }
}
