# Week 4 — 40131009

Branch: `week4-40131009`

The form now uses the pure `ExpenseValidator` for its existing title, positive
whole-toman `Long`, payer, and participant checks. Errors stay beside fields.
Three additional features were developed in separate red/green pairs:

1. Reject a participant set containing any member outside the current group.
2. Limit the trimmed expense title to 100 characters, with a title field error.
3. Reject an expense if adding it would overflow the group's `Long` total.
   The form supplies its current saved total; validation compares before addition.

The `GroupStoreOrderTest` fixture resets only the in-memory singleton before
and after each test. Original behavior assertions and ordering remain intact.
This helper is not called by the app UI.

## Verification

```sh
./gradlew assembleDebug
./gradlew :app:testDebugUnitTest -PincludeFlaky
./gradlew :app:testDebugUnitTest -PincludeFlaky --tests com.mse.expensesplit.GroupStoreOrderTest
./gradlew :app:connectedDebugAndroidTest
./gradlew installDebug
```

Instrumented tests cover an incomplete submission (four visible field errors,
empty receipt) and Taxi/Dinner saving with correct full-history settlement.
The existing smoke test remains unchanged. Locked calculator, inputs, buttons,
theme, dependencies, wrapper and SDK configuration remain unchanged.

Actual logs, screenshots, scenario report and ADB demo are kept outside the
public repository in the submission evidence, not embedded here.
