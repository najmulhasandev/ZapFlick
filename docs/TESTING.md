# Testing

## Unit tests and CI

`./gradlew testDebugUnitTest` runs the unit tests: pure logic only (settings, Wi-Fi policy, tabs, host
blocklist, PIN hashing and lockout, selection, storage, charset detection, link policy, the queue and
its Wi-Fi gate, library use cases, migration SQL). The GitHub Actions workflow builds the debug APK
first and uploads it, then runs the tests, so a failing test never blocks installing a build.

## Noirframe upgrade and UI checklist

Use a test device with a previous build signed with the same key. Keep a backup of important
files. Install the matching variant with `adb install -r` and keep app data intact.

- [ ] Compare saved downloads, favorites, tabs, custom folder, theme and PIN before and after upgrade.
- [ ] Check the legacy, adaptive, round and Android 13 themed icons. Cold-start with animations on and off.
      Launch from a share and a download notification as well as from the launcher.
- [ ] Compare device storage with Android Settings. Check the empty state, then save four files and
      verify that Home shows the three most recently updated public downloads.
- [ ] Switch between Browse and Home with zero loaded pages, several tabs and a full tab list.
      Rotate, switch destinations, return to a page, verify Back and Forward, and exit fullscreen.
- [ ] Pause, resume, cancel and retry a transfer. Check progress and notification actions in the
      background. Test the Wi-Fi preference and a failed transfer.
- [ ] Find a file by title and filename, toggle sorting, filter audio and video, switch layouts,
      and check which items are selected before confirming a bulk action.
- [ ] With disposable media, move a file into Private Vault. Verify that Home, Downloads and Library
      no longer show it. Check wrong PIN, lockout, biometric cancellation and successful unlock.
      Lock manually and background the player for over 30 seconds. Check screenshot blocking
      and Recents with the privacy setting enabled. Restore the file and check public lists again.
- [ ] Check dark, light and system modes, large fonts, TalkBack, landscape, tablet layouts,
      keyboard navigation, and gesture and three-button system bars.

## PDF and HTML viewer checklist

`samples/` has `sample.pdf` (3 pages), `200-pages.pdf` (mixed page sizes), `locked.pdf` (password
`zapflick`, which Noirframe does not support, so it must show the error screen), `sample.html` (script,
online image, relative image, links), `latin1.html` (Windows-1252 with a meta tag) and
`utf8-bom-bangla.html` (UTF-8 with a byte order mark and no meta tag).

First check that Android knows about the viewer. Both commands must list the installed Noirframe package:

```
adb shell cmd package query-activities --brief -a android.intent.action.VIEW -t application/pdf
adb shell cmd package query-activities --brief -a android.intent.action.VIEW -t text/html
```

PDF:

- [ ] `adb push samples/sample.pdf /sdcard/Download/`, open it from the Files app, confirm Noirframe
      appears in the chooser, choose "Always", reboot, open it again and confirm it still opens in Noirframe
- [ ] Open a PDF whose name has extra dots (`adb push samples/sample.pdf /sdcard/Download/my.report.v2.pdf`)
- [ ] `200-pages.pdf` scrolls end to end without an out-of-memory crash, and the "Page n / 200" label follows
- [ ] Rotate while on page 50: the same page stays on screen
- [ ] Pinch and double tap zoom in and out; zoomed pages get sharper after you lift your fingers
- [ ] Open `locked.pdf`: a clear message and an "Open in another app" button, no crash
- [ ] Share and "Open with another app" (overflow menu) work, and the second chooser does not list Noirframe
- [ ] Open a PDF from Gmail and from a WhatsApp attachment
- [ ] Open a PDF, press Home, kill Noirframe from Recents or `adb shell am kill com.najmulcodes.zapflick.debug`,
      return to the viewer: either it reloads or it shows "Open the file again", never a crash

HTML:

- [ ] `adb push samples/sample.html /sdcard/Download/`, open it from Files, confirm Noirframe is in the
      chooser (also try `my.page.v2.html` and `PAGE.HTM`), choose "Always", reboot, confirm it still opens
- [ ] `sample.html`: "Scripts: OFF", the `noscript` box is visible, the online and relative images are
      missing, the inline blue square shows
- [ ] Menu, **Enable scripts**: the page reloads, the text says "ON", the `noscript` box disappears,
      a red warning bar appears. Switch it off again and it goes back
- [ ] Menu, **Allow online content**: the online image appears (the relative one still does not)
- [ ] Open another file and then this one again: both switches are off again
- [ ] Links: the `https` link opens the browser; "Jump to the bottom" scrolls and Back returns to the top;
      the `mailto:`, `javascript:` and `file:` links do nothing
- [ ] `latin1.html` shows "Café" and curly quotes; `utf8-bom-bangla.html` shows Bangla with no stray characters
- [ ] **View source** shows the markup, text can be selected and copied; Back closes it and the page is as left
- [ ] Rotate with scripts on: the switches stay on and the page stays
- [ ] Too large: `head -c 12000000 /dev/zero | tr '\0' 'a' > big.html`, push it, open it: a "larger than 10 MB"
      message and an "Open in another app" button
- [ ] Open an HTML attachment from Gmail and from WhatsApp

## Phone checklist (0.3.0)

Run these on the phone after installing the CI build (the first install with a new signing key needs one
`adb uninstall com.najmulcodes.zapflick.debug`; after that `adb install -r` works).

1. [ ] Open a `.pdf` and a `.html` from the Files app: Noirframe is in "Open with" and both render. The
       HTML page's script does nothing until *Enable scripts* is on.
2. [ ] The bottom bar shows **Browse, Home, Downloads, Library**. Open the tabs drawer, open and close 3 tabs, then
       kill the app (`adb shell am force-stop com.najmulcodes.zapflick.debug`) and reopen it: the tabs are back.
3. [ ] Add a favorite site, remove one, move one earlier or later (long-press a tile). *Recently used websites*
       shows pages you visited only while that setting is on.
4. [ ] On a page full of ads, *Block ads* reduces ads and pop-ups and the shield counter goes up.
       Check that YouTube, Vimeo and TikTok still load and that the Download button still finds videos.
5. [ ] Play a video fullscreen (tap the fullscreen button), rotate, press Back: it leaves fullscreen cleanly and the
       bottom bar returns.
6. [ ] Start a download, turn the screen off for 10 minutes: it keeps going. The Downloads banner
       "Improve download stability" disappears once the battery exemption is granted.
7. [ ] Turn on **Wi-Fi only**, switch Wi-Fi off (mobile data on): running downloads pause and Downloads says it is
       waiting for Wi-Fi. Switch Wi-Fi on: they resume. A download you paused yourself stays paused.
8. [ ] Library: long-press, select three items, delete: the files are gone from the Files app. The storage
       bar at the bottom matches *Settings, Storage* on the phone.
9. [ ] Select a file and tap the lock icon: first time you are asked to set a PIN. Move a file: it is gone from
       the gallery and from Library. Open the Private Vault (PIN required), play it, restore it, delete another.
       Enter a wrong PIN three times: a 30-second lockout, and force-stopping the app does not reset it.
       Leave the app 40 seconds and come back: the PIN is asked again. The recents preview of the PIN screen is blank.
10. [ ] **Settings, yt-dlp, Update yt-dlp** shows the new version, and a download still works afterwards.
11. [ ] Settings: change the download location to a folder, download something, confirm it is in that folder;
        turn **Sync to gallery** off, download again: the file is not in the gallery and plays in the app.
12. [ ] *Default quality* set to a fixed value skips the quality sheet. *Downloads at once* of 1 starts one at a time.
13. [ ] Rotate each screen (Browse, Home, Downloads, Library, Settings, PIN) and check dark and light themes.
