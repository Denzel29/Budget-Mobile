# Expense Tracker: Incremental Build Guide for Claude Code

Build the app one phase at a time. Each phase is a short prompt you paste into a fresh Claude Code session. Commit when a phase builds and its tests pass.

## Before you start

1. Create an empty folder for the project and open it in Claude Desktop with Claude Code.
2. Make a `docs/design` folder and put your app screenshots in it.
3. Make a `docs/sms-samples` folder and put your redacted MoMo and bank messages in it, one text file per sender.
4. Create a Firebase project and keep the `google-services.json` file handy for Phase 6.
5. Copy the CLAUDE.md block below into a file named `CLAUDE.md` in the project root.

## CLAUDE.md (copy into the project root)

```
# Expense Tracker (working name)

Native Android app in Kotlin. Tracks expenses and income across multiple
accounts, reads SMS to create transactions, supports budgets with spending
estimates, and categorizes automatically using user defined rules.

## Stack
Kotlin, Jetpack Compose with Material 3, Room, Hilt, WorkManager,
Kotlin Coroutines and Flow, Firebase Auth and Firestore (Phase 6 only).
Min SDK 26. Single module to start, organized by feature packages.

## Architecture rules
1. MVVM with a repository layer. UI talks to ViewModels, ViewModels to repositories, repositories to Room.
2. Room is the source of truth. Firestore is a sync target, never read directly by the UI.
3. Money is stored as Long in minor units with a currency code. Never use Float or Double for money.
4. A transfer is two linked transactions sharing a transferId, one out of the source account and one into the destination. Transfers are excluded from income and expense reports and from budgets.
5. Raw SMS text stays on the device. Only parsed transactions are synced.
6. The SMS parser and the rules engine are pure Kotlin with no Android imports, so they can be unit tested easily.

## Design
Screenshots in docs/design are the visual reference. Match their layout,
spacing, colors and component style. Keep all colors, typography and
shapes in one theme package. Never hardcode colors in screens.

## Working agreement
1. Work on one phase at a time. Do not build features from later phases.
2. Before writing code for a phase, show a short plan and wait for my approval.
3. Write unit tests for the parser, rules engine and balance calculations.
4. After each phase, make sure the project builds, tests pass, and summarize what changed.
5. Keep a running STATUS.md with completed phases and open questions.
6. Never commit google-services.json, keystores or secrets. Keep them in .gitignore.
7. Ask me before adding any new dependency.

## Domain notes
Currency defaults to RWF, which has no decimals. Support other currencies
per account. Mobile money and bank SMS formats vary by sender, so each
sender gets its own parser behind a common interface. Samples live in
docs/sms-samples.
```

## Phase prompts

### Phase 0: Project setup and theme

```
Read CLAUDE.md and look at every screenshot in docs/design. Create the
Android project with the stack described. Build a theme package with the
colors, typography and shapes you can extract from the screenshots, and
a bottom navigation shell with empty placeholder screens matching the
tabs you see. Show me your plan first, including the tab list you
inferred from the screenshots.
```

### Phase 1: Accounts, transactions and transfers

```
Implement accounts (name, type, currency, opening balance, color), manual
transactions (amount, type, category placeholder, account, date, note) and
transfers between accounts using the linked pair design in CLAUDE.md.
Account balances must be computed correctly. Build the screens to match
the screenshots, with add and edit flows. Include unit tests for balance
and transfer logic.
```

### Phase 2: Categories and budgets

```
Add income and expense categories with icons and colors, plus default
categories I can edit. Add monthly budgets with an expected income, a
planned amount per category, and planned against actual progress. Alert
states at 80 percent and 100 percent. Add copy previous month. Transfers
must never count toward a budget. Match the budget screens in docs/design.
```

### Phase 3: Auto categorization rules

```
Build the rules engine as pure Kotlin. A rule has conditions and an
action. Conditions can match recipient name, merchant or till code, phone
number, SMS sender, message keyword, amount range and money in or out,
using contains, equals or starts with, combined with all or any. Actions
set category, account, display name, or mark as transfer. Rules run in
priority order and the first match wins. Add a rules screen with
reordering, a "create rule from this transaction" shortcut, and an option
to apply a rule to existing transactions. Write thorough unit tests.
```

### Phase 4: SMS import

```
Read the samples in docs/sms-samples. Create a parser interface with one
implementation per sender, starting with MTN MoMo and the banks I
provided. Request the READ_SMS permission with a clear explanation
screen. Import existing messages once, then listen for new ones. Parsed
items go to a review screen before becoming transactions, run through the
rules engine, and skip duplicates. Unparseable messages go to a separate
list. Write unit tests using the real samples.
```

### Phase 5: Reports

```
Add reports by category for expenses and for income, with monthly and
custom date ranges, plus per account views and budget against actual.
Use charts that match the style in docs/design. Transfers are excluded.
```

### Phase 6: Firebase sync

```
Add Firebase Auth sign in and Firestore sync for accounts, transactions,
categories, budgets and rules. Room stays the source of truth. Handle
offline use, conflict resolution by last updated time, and first sync on
a new device. Write Firestore security rules so each user can only access
their own data. Never sync raw SMS text. I will place google-services.json
myself.
```

### Phase 7: Polish and release

```
Compare every screen against docs/design and list the differences. Fix
them, then handle empty states, error states, dark mode, and a database
export and backup option. Prepare a release build checklist.
```

## Tips for working with Claude Code

1. Start each phase in a fresh session so the context stays clean. CLAUDE.md carries the rules forward.
2. Ask for a plan first, then approve it. This catches wrong guesses about your screenshots early.
3. Commit after every passing phase. If a phase goes wrong, you can roll back cleanly.
4. If a parser misreads a message, add that message to `docs/sms-samples` and ask Claude Code to add a failing test first, then fix it.
5. When a decision changes, update CLAUDE.md instead of repeating yourself in prompts.
