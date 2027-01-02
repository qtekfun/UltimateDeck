<!--
SPDX-FileCopyrightText: 2026 UltimateDeck contributors
SPDX-License-Identifier: GPL-3.0-or-later
-->

# Changelog

All notable changes are listed here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions follow [Semantic Versioning](https://semver.org).

## [Unreleased]

### Added
- A link to the source code, in Settings. The code is public again.
- Every release also carries the app bundle for Google Play (`.aab`), signed with the upload key. It cannot be
  installed on a phone: use the APK.

## [1.0.0] - 2026-12-30

It gathers everything of the release candidates of 1.0.0.

### Added
- "Hide its icon", next to robust mode: opens the Android setting that takes the notification's icon out of the status bar.
- On phones, tabs with the name and card count of each column: one tap takes you there.
- On phones, a button on each card moves it to the next column, with "Undo".
- The header of a board says how many cards are overdue and due today.
- Tablets and wide screens show the columns side by side, sharing the width.
- On tablets, the boards are always at hand in a bar on the side.
- From a card, choose another column to move it there.
- Delete a whole table from the card editor with the new "Delete table" button.
- Reminders guide in Settings → Reminders: tells if notifications are blocked and opens your phone maker's auto-start screens (ColorOS/OxygenOS, Xiaomi, Huawei/Honor, vivo, Samsung), with the app info page as fallback; robust mode is recommended on those phones.
- Heartbeat: while a reminder is pending, a silent alarm every 30 minutes sets the reminders again and brings back missed ones, for phones that freeze the app.
- Real test reminder: a button sends a reminder through the same path as real ones a minute later and tells whether it arrived on time, late or not at all.
- Robust mode (optional, in Settings → Reminders): a foreground service keeps the app alive on phones that stop background apps, so reminders are not lost. It uses no network.
- Missed reminders: when the system stops the app and its alarms never ring, reminders of the last 24 hours are shown late as "Did not arrive on time" when the app starts, after a sync and when any reminder comes in. Can be turned off in Settings → Reminders; it is part of the settings backup.
- Sign in with Nextcloud's Login Flow v2; the app password is encrypted with the Android Keystore.
- Offline-first sync with Nextcloud Deck: local database, operation queue with retries and backoff, change detection with ETags, periodic sync, pull to refresh.
- Conflict handling: title and description conflicts are shown to choose a version; other fields keep the latest change.
- Boards: side-by-side columns, drag and drop, favorite board, side menu, archived cards with restore; create boards and columns, and delete them once allowed in Settings.
- Cards: create, edit in place (WYSIWYG Markdown description), move, archive, delete; due date and time, labels, assignees.
- Attachments: add from camera, gallery or files, background upload with retries, on-demand download, delete.
- Due date reminders with exact alarms and an optional alarm-clock mode.
- Settings: theme, AMOLED black, dynamic colors, language, account; export and restore them, optionally with the sessions sealed by a password.
- English and Spanish.

### Changed
- New package name: `com.alforjadigital.ultimatedeck`. Android sees a new app: it installs next to the old one and does not take its data.
- The name under the icon follows the phone's language: Tableros in Spanish.
- The fixed notification of robust mode no longer shows on the lock screen.
- The icon on the home screen now says Boards. The app keeps its full name, UltimateDeck, in the system settings and inside the app.
- New app icon: a hand of three cards, the front one with its task done. It also has its own version for themed icons and notifications.
- The list of boards has a large title and each board shows its initial on its color. An open card takes the color of its board.
- The whole board takes its color, not just the header, with a larger title. The "Material You" setting now colors only the screens outside a board.
- On phones one column fills the screen instead of letting the next one peek in, and "Add card" is a floating button that adds to the column in view. "Add column" is in the board's menu.
- Cards of a column read as one block, and overdue cards are filled with the error color.
- A new look: neutral grey backgrounds, board colors in the header, labels filled with their color, a fixed color for each person and bolder titles. Dynamic colors now only change buttons and accents.
- Landscape and tablets: the card editor shows the card's fields and attachments on the left and the description with its toolbar on the right, each with its own scroll, so the description stays visible with the keyboard open.
- Settings are centred and capped in width on wide screens.
- Built, signed and published from the project's own server.

### Removed
- The card screen no longer shows the "stored Markdown" check at the foot, a leftover from the editor prototype.

### Fixed
- Writing a card description works again as expected: Enter at the end goes to a new line, `#` makes headings on any line, and the first letter of an empty description no longer closes the keyboard.
- `#`, `>` and `-` stay in sight until you write something after them.
- You can write below a table or a code block that ends the description.
- With robust mode on, the settings always show how its notification stands. If you had hidden its icon or switched the notification off, the option no longer disappears: it says so and takes you to the system settings to change it.
- Going back to a board no longer shows the refresh indicator: it only appears when you pull to refresh.
- Going back from a card keeps the column and scroll position of the board.
- After you allowed local network access, or after a run of failed syncs, opening the app or pulling to refresh could do nothing for a long while (up to hours), because the app waited for the retry delay of the failed syncs. Now it syncs at once.
- On Android 17 the app could not reach a server on your local network (for example a home server reached through split DNS), and every sync timed out. Now, only when your server is on the local network, the app explains why it needs the "Nearby devices" permission and asks for it.
- The card editor no longer leaves a black gap above the keyboard: the "Saved Markdown" bar now rides right above it and the description uses all the space left.
- The editor is no longer squashed at the top with a keyboard-sized gap when the keyboard opens.
- Text typed right after a task checkbox no longer lands inside its brackets and breaks the task; tapping beside the box places the cursor instead of ticking it.

### Security
- The app only opens a secure web page when you sign in to Nextcloud, whatever the server asks for.

