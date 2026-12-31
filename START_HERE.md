# Get SwarType onto your phone

You do not need Android Studio. GitHub builds the APK for you.

1. Unzip this project and open the folder in Antigravity.
2. Create an empty GitHub repository named `SwarType`. Public repositories get free build minutes.
3. Ask Antigravity: "Commit this project and push it to the main branch of my SwarType repository."
   Use git, not GitHub's web upload, so the hidden `.github` folder is included.
4. On GitHub open **Actions → Release → Run workflow**.
5. When it finishes, open that run and download **SwarType-trial**. Unzip it to get `SwarType.apk`.
6. Copy the APK to your phone, open it and allow the install. Follow the setup screens.

If step 4 fails, copy the red error text into Antigravity and ask it to fix the build.

The trial APK is signed with a public test key. Use it to test, not to share. Before publishing,
create your own signing key: see "Signing key" in CONTRIBUTING.md. A build signed with a new key
cannot update the trial app, so uninstall the trial version first.

After pushing, you can set `extra.repository` in `app.json` to your GitHub address. That turns on
the privacy policy, source code and update links in Settings.

To add features, paste `ANTIGRAVITY_PROMPT.md` into Antigravity.
