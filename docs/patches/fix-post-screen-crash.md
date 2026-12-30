<!-- SPDX-FileCopyrightText: 2026 JoanComasFdz -->
<!-- SPDX-License-Identifier: GPL-3.0-only -->
<!-- scenarios: -->

# Fix post screen crash

A post's screen no longer crashes when Android restarts it while the post loads.

- Android restarts a screen when something like dark mode or the text size changes. When a post was still loading,
  BaconReader could stop with "The application's PagerAdapter changed the adapter's contents without calling
  PagerAdapter#notifyDataSetChanged!".

No settings.
