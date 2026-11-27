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

Phase 1 is closed once editing and the remaining filters are checked.

## Next
- Check editing and the remaining filters, then plan Phase 2 (categories with subcategories, budgets).

## Open questions
- None. SMS samples and statement samples (MoMo history, Ecobank statement) are needed before Phase 4.

## Notes
- The Android Studio MCP server in `~/.kiro/settings/mcp.json` wasn't available in the agent session, so testing used the SDK's `emulator` and `adb` directly.
