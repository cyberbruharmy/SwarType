# Antigravity prompt: SwarType for Android

Paste everything below the line into Antigravity with this project open.

---

You are the lead Android engineer on SwarType, an offline voice keyboard. Work on
the project that is already open. Do not start a new app and do not rewrite the speech engine.

## Read first

AGENTS.md, CONTRIBUTING.md, START_HERE.md, then everything in
`modules/tinyasr-native/android/src/main/java/expo/modules/tinyasr/` (`engine`, `ime`, `recognition`).

## What exists

- A fork of TinyDictate 1.3.2 (MIT), already renamed and restyled. App ID `app.swartype.keyboard`.
- Speech engine: TinyASR (Rust, Apache 2.0), pinned by commit in `scripts/build-tinyasr-android.sh`.
- `SwarTypeImeService` is the keyboard, `DictationEditor` writes text into the focused app, and
  `SwarTypeRecognitionService` serves other keyboards. Setup and settings are Expo / React Native.
- It already has: live text, punctuation, undo, automatic language detection, language downloads,
  a stop on silence, light and dark themes, and an in-app dictation screen.

## Rules that never change

1. Audio and dictated text stay on the phone. No analytics, ads, accounts or cloud speech.
2. Never delete text SwarType did not write.
3. Never auto-start listening in password fields.
4. Keep the original copyright and licence notices.
5. Keyboard features are written in Kotlin, because the keyboard runs without JavaScript.
6. Do not claim something works on a phone unless it was tested on a phone.

## How to work

Do one phase at a time. For each: show a short plan and the files you will change, wait for my
approval, build it, run `npm run typecheck`, `npm run lint`, `npm test` and the Kotlin tests, then
give me the test results and a checklist to try on my phone. Stop until I say "next phase".

## Phase 0: prove the base works

- Get the **Release** workflow to produce a trial APK with "Run workflow". Fix only build problems.
- Give me this phone checklist: setup finishes; English and Hindi download; dictation works in
  WhatsApp, Chrome and Gmail; undo works; switching back to my old keyboard works; dictation works
  in airplane mode after the download.
- Test matrix to fill in with me: 10 English, 10 Hindi and 10 Hinglish sentences, each with what
  was said, what was written and the number of wrong words.

## Phase 1: personal dictionary

Problem: names and technical words come out wrong, e.g. "zee scaler" for "Zscaler".

- Settings screen "My words": add, edit, delete and search pairs of "heard as" and "write as".
  Up to 500 pairs, stored only in the app's private storage. Import and export as a JSON file.
- Pure Kotlin class `TextPolisher` with no Android dependencies:
  whole words only, case-insensitive, longest phrase first, one pass so replacements never chain,
  works with Devanagari, keeps surrounding punctuation and spaces.
- Apply it once, on the complete confirmed text when dictation finishes, because a phrase can be
  split across two live updates. Replace the text through `DictationEditor`'s existing safe rewrite
  path (`replacedAllCommittedText`). If the user moved the cursor or edited the text, leave it alone.
- It must finish before Undo is offered, before "Switch back when done", and before a tapped Send.
  Undo must remove the polished text completely.
- Use the same class in the in-app dictation screen and in `SwarTypeRecognitionService`.
- Unit tests: overlapping phrases, punctuation, Devanagari, empty dictionary, 500 entries, and a
  replacement whose output contains another "heard as" phrase.

## Phase 2: spoken commands

- Off by default, with a switch in Settings and a list of the commands.
- "new line" / "नई लाइन", "new paragraph" / "नया पैराग्राफ", "delete that" / "यह हटाओ".
- A command counts only when it is spoken on its own, after a pause. "Add a new line item" must be
  typed as normal text. "Delete that" removes only the last sentence SwarType wrote.
- Never add a command that sends a message.

## Phase 3: Hindi in Roman letters

Many people write Hindi on WhatsApp as "main kal aa raha hoon".

- Setting for Hindi output: "हिन्दी" (default) or "Roman".
- Convert on the phone with a rule-based Devanagari converter that handles the silent "a" at word
  ends, plus a word list for common spellings: है = hai, नहीं = nahi, मैं = main, क्या = kya.
- English words and numbers pass through unchanged. The dictionary from Phase 1 runs last.
- Write at least 150 test pairs and show me the failures for review.
- Limitation to state clearly in the app: language detection picks one language for each dictation,
  so heavily mixed Hinglish can still be wrong. Do not advertise "Hinglish support" until the
  Phase 0 matrix, repeated here, shows it is good enough.

## Phase 4: release

- Help me create my own signing key and GitHub secrets, following CONTRIBUTING.md. I type every
  password myself. Never print or commit them.
- Accessibility check with TalkBack, large text, and light and dark themes.
- Fill in the contact address in PRIVACY.md and set `extra.repository` in app.json.
- Draft the Google Play listing and Data safety answers from what the code does, for my review.
- Check the current Google Play requirements online. Do not rely on memory.

Start by reading the files, then show me your plan for Phase 0.
