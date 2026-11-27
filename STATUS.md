# Status

## Completed

### Phase 0: Project setup, theme, navigation (27 Nov 2026)
- Switched the template from Views to Jetpack Compose with Material 3. Java 17, Kotlin 2.4.21 (pinned; AGP 9.4.1 bundles 2.2.10).
- Added Hilt (with KSP), Navigation Compose, Lifecycle, Coroutines and `material-icons-extended`.
- Compose BOM is `2026.09.00` (Compose 1.12.1). The newer `2026.11.01` needs compileSdk 37.1, and only `android-37.0` is installed.
- Bundled the Inter variable font (`res/font/inter_variable.ttf`, 877 KB). Licence: `docs/licenses/Inter-OFL.txt`.
- Theme package `ui/theme`: light and dark colors from the mockups, typography, shapes, spacing. Screens read colors only through `ExpenseTheme.colors`.
- Shared components in `ui/components`: page background, card surface, two-part heading, round header buttons, icon circle, segmented control, floating bottom bar with the center + button, screen layouts.
- Navigation: Home, Activity, Accounts (Accounts / Categories / Budget tabs), Reports, Settings (from the button at the top right of Home), New transaction (from +, with Expense / Income / Transfer tabs). All screens show placeholders.
- The manifest has no `INTERNET` permission, and the merged manifest confirms none was added by libraries.

Checked:
- `gradlew assembleDebug testDebugUnitTest` passes.
- Ran on the Pixel_8 emulator (API 37): every tab, the + screen, Settings, back navigation, the Accounts segments and dark mode work, with no crashes.

## In progress

### Phase 1: Accounts, transactions and transfers (code complete, testing incomplete)
Built:
- Room database (version 1, schema exported to `app/schemas`) with `accounts` and `transactions` tables. Added Room 2.8.5 and `kotlinx-coroutines-test` 1.11.0 (tests only).
- The three accounts are created on first launch with a balance of 0: MTN Mobile Money (RWF), Ecobank Rwanda (RWF), Ecobank Rwanda (USD).
- Accounts have no color. The icon depends on the type (Mobile money, Bank, Cash).
- Money as Long minor units: parsing typed amounts, formatting, and an exchange rate derived from the two legs (display only).
- Balances are calculated as opening + money in - money out, never stored.
- Transfers are two legs sharing a `transferId`. Cross-currency legs keep their own amount and currency. An optional fee is a separate expense from the source account, linked through `feeForTransferId`. Editing keeps row IDs; deleting a leg deletes the transfer and its fee; deleting a fee removes only the fee.
- An account with transactions can't be deleted or change currency.
- Screens:
  - Home: blue card with this month's RWF spending and income (until budgets in Phase 2), and account cards.
  - Accounts tab: total balance per currency, account list, Transfer button.
  - Account detail and account editor (new screens, not in the mockups).
  - New/edit transaction for expense, income and transfer, with account picker, date and time pickers, fee and amount received.
  - Activity: grouped by day with per-currency totals, All / Income / Expenses / Transfers filters.
  - Transaction detail with Edit and Delete. The category shows "Uncategorized" until Phase 2.

Checked:
- `assembleDebug` passes.
- 42 unit tests pass (money parsing and formatting, exchange rate, balances, transfer builder, Activity grouping, monthly totals, account labels).
- 3 database tests pass on the Pixel_8 emulator (seeded accounts; transfer with fee saved, edited and deleted with correct balances; account delete and currency change refused).
- The app starts and Home shows the seeded accounts with no crash.

Checked on the Pixel_8 emulator (27 Nov session, after the visual refresh):
- Home, Accounts tab, account detail and editor (opening balance 100,000 saved and shown).
- Expense (15,000), income (50,000), RWF transfer with a 200 fee, USD transfer (14,500 RWF to 10 USD, fee 100, rate 1 USD = 1,450 RWF shown). Balances, Home totals and the day total in Activity were correct each time (transfers are not counted in spending).
- Activity list and the Expenses filter, transaction detail, the Edit / Delete menu and the delete confirmation. Deleting a transfer removed its fee and restored the balances.
- Dark mode on Home and transaction detail.
- Unit tests still pass.

Not checked: editing an existing transaction, the Income and Transfers filters, dark mode on the editor screens and pickers.

Fixed while testing: cards were only about 60% wide on the account detail and transaction detail screens (`ExpenseCard` now fills the width); menus, dialogs and pickers had a lavender tint (neutral surface colors set in `Theme.kt`).

### Visual refresh
- Palette changed to white and blue: pure white background, neutral greys, accent `#1456D6`, neutral shadows, neutral near-black in dark mode. `docs/mockups/01-home.svg` is the reference; the other mockups still use the old bluish palette.
- Small text sizes raised by 1 to 1.5sp in `Type.kt`.

Known cosmetic issues: long transfer titles are cut off in the Activity list ("MTN Mobile Money -> Ec..."); the amount field shows no thousands separators while typing; the launcher icon gradient was not checked.

Phase 1 is closed once editing and the remaining filters are checked. It was committed on 27 Nov (`83924e9`).

### Phase 2: Categories and budgets (code complete, 27 Nov 2026, not committed)
Built:
- Room database version 2 with a migration (`MIGRATION_1_2`): `categories`, `budgets` and `month_plans` tables. The migration SQL was checked against the generated `app/schemas/.../2.json`.
- Default categories (editable): Expense: Food & Dining, Transport, Airtime, Rent, Shopping, Utilities, Health, Hobbies, Entertainment, Education, Fees. Income: Salary, Business, Gift, Refund, Other income. Subcategories (one level only) for Food & Dining (Groceries, Restaurants, Coffee & snacks), Transport (Moto, Bus, Fuel), Shopping (Clothes, Household) and Utilities (Electricity, Water, Internet). Seeded on first launch and by the migration, with fixed IDs.
- A category nothing refers to is deleted; one with transactions, budgets or subcategories is archived (hidden from pickers, history kept, can be restored). Fees (ID 11) can't be removed.
- Transfer fees are filed under Fees automatically, so they count as spending. Existing fees were moved to Fees by the migration. Transfer legs never have a category.
- Budgets are RWF only, per top-level expense category and month, plus an expected income per month. Subcategory spending rolls up into its parent. Transfers and income never count; spending in other currencies is ignored.
- Alert states: amber from 80% of the planned amount, red "Over" from 100%.
- Copy previous month: fills categories the month doesn't have yet, keeps amounts already set, copies the expected income only when the month has none.
- Screens: Categories tab (Expense / Income, subcategory counts, add), category editor (name, icon grid, subcategories, remove or restore), Budget tab (month switcher, planned total, expected income, planned against actual per category, add, edit, remove, copy), category picker in the transaction editor and detail screen (category, then optional subcategory), Home budget card ("Left to spend") and Budget by Category list, and a category spending screen (spent, budget, by subcategory, recent).
- Activity rows still show the transaction type, not the category.

Checked:
- 57 unit tests pass (15 new: status thresholds, rounding, roll-up, transfers, income, fees, other currencies, copy month).
- 16 instrumented tests pass on the Pixel_8 emulator (13 new: seeded categories, fees filing, remove or archive, restore of a subcategory and of a parent, parent rules, planned amount set/update/remove, copy previous month, and the version 1 to 2 migration test).
- Migration test (`MigrationTest`): builds a real version 1 database with accounts, an expense, a transfer and its fee, migrates it, and checks the data is untouched, 27 default categories exist, only the fee moved to Fees, and the budget tables work. It needs `room-testing` (added, test only) and a test-only override of kotlinx-serialization-core to 1.8.1 in `app/build.gradle.kts`, because something else pins 1.7.3, which crashes Room's schema reader.
- Also installed over a real Phase 1 database on the emulator: the migration kept all accounts and transactions.
- On the emulator: Categories tab, Budget tab (set expected income, plan Food & Dining, edit and remove amounts), amber 93% and red Over states, copy November's plan into December, picking Food & Dining > Groceries on a transaction, Home budget card and list, category spending screen.
- Category screens on the emulator: add a category with an icon, rename it, remove an unused one (deleted), add subcategories under Food & Dining, remove a used one (archived, shown under Archived), restore it (comes back with its subcategories). Dark mode on the Categories list, the editor, the Budget tab and the add-category sheet.

Fixed while testing the category screens: the parent editor's subcategory list didn't refresh after adding a subcategory; restoring an archived parent didn't bring its subcategories back; an archived category's editor still offered "Add subcategory".

Not checked: the Income side of the Categories tab, and renaming a subcategory.

## Next
- Check editing and the remaining filters from Phase 1.
- Phase 3: auto categorization rules. Plan to be approved first.

## Open questions
- None. SMS samples and statement samples (MoMo history, Ecobank statement) are needed before Phase 4.

## Notes
- The Android Studio MCP server in `~/.kiro/settings/mcp.json` wasn't available in the agent session, so testing used the SDK's `emulator` and `adb` directly.
