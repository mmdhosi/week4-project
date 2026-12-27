package com.mse.expensesplit.data

/** A null message means that field is valid. */
data class ExpenseErrors(
    val title: String? = null,
    val amount: String? = null,
    val payer: String? = null,
    val participants: String? = null
) {
    val isValid: Boolean
        get() = title == null && amount == null && payer == null && participants == null
}

object ExpenseValidator {
    fun validate(
        title: String,
        amountText: String,
        payerId: String?,
        participantIds: Set<String>,
        members: List<Member>,
        currentTotal: Long = 0L
    ): ExpenseErrors = ExpenseErrors(
        title = when {
            title.isBlank() -> "Enter a title."
            title.trim().length > 100 -> "Use a title of 100 characters or fewer."
            else -> null
        },
        amount = if ((amountText.toLongOrNull() ?: 0L) <= 0L) "Enter a positive whole-toman amount." else null,
        payer = if (members.none { it.id == payerId }) "Choose who paid." else null,
        participants = when {
            participantIds.isEmpty() -> "Choose at least one participant."
            participantIds.any { id -> members.none { it.id == id } } -> "Choose participants from this group only."
            else -> null
        }
    )
}
