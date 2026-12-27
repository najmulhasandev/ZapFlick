# Architecture

## Downloads

`DownloadQueueManager` owns the queue. Room is the source of truth for every item's state
(`QUEUED`, `RUNNING`, `PAUSED`, `COMPLETED`, `FAILED`, `CANCELLED`); the manager owns the coroutines
that move items between states, and runs as many at once as Settings allows (`QueueConfig`, 1 to 4, default 2). Live progress is kept
in memory only. `DownloadService` is a thin foreground service: it mirrors the queue into a
notification and stops itself when nothing is queued or running.

Each download works in its own folder under the app's private storage until it is saved. Partial
files survive a pause and a network failure, so retry resumes them. They are deleted on cancel,
on other failures, and after a successful save.

## Settings

Settings live in a DataStore behind the `SettingsRepository` interface (`domain/settings`). The queue
reads the concurrency limit and the Wi-Fi gate every time it decides what to start, so changes apply at
once.

| Setting | What it does |
|---|---|
| Download location | Default: `Movies/ZapFlick` and `Music/ZapFlick` through MediaStore. Or a folder picked with the system folder picker (`OpenDocumentTree`, permission persisted), saved through `TreeUriSaver`. No storage permission either way. |
| Sync to gallery | **On:** finished files go through MediaStore and show in the gallery. **Off:** they stay in `filesDir/library`, hidden from other apps, and are deleted when Noirframe is uninstalled. They play in the in-app player. A chosen folder takes priority over this switch. |
| Wi-Fi only | A default-network callback (`NetworkMonitor`) decides between Wi-Fi/unmetered, mobile data and offline. On mobile data running downloads are paused and waiting ones are not started; when Wi-Fi returns, exactly the downloads the app paused are resumed (ones you paused yourself stay paused). |
| Downloads at once | 1 to 4. |
| Default quality | Ask every time, or a fixed quality that skips the sheet. |
| File name | One of four styles (title and id, title, uploader and title, date and title), turned into a yt-dlp template. A fixed list on purpose: free text could produce a broken template. |
| Language | Opens the system per-app language page (Android 13+). Only English ships, so `locales_config.xml` lists only `en`; add `values-bn/strings.xml` and a `bn` entry to offer Bangla. |
| Theme, dynamic color | System, dark or light (default dark). Dynamic color is off by default so the brand colors win. |
| yt-dlp | Shows the installed version, and *Update yt-dlp* downloads the stable or nightly build in place. |

## Browser

- Tabs: `TabManager` keeps the list (`TabList`, at most 20, always at least one). Only the tab on screen
  has a live `WebView`; leaving a tab saves its page state in memory and coming back restores it. The
  list (where each tab was, not its page history) is written to DataStore, so tabs survive the app being
  killed.
- Favorite sites and history are Room tables (`favorite_sites`, `browser_history`). The default sites
  are added once; deleting them all does not bring them back. History keeps one row per address, at most
  500, and records nothing while *Recently used websites* is off.
- **Ad blocking** matches a request's host (and its parent domains) against `assets/adblock_hosts.txt`
  in `shouldInterceptRequest` and answers with an empty response. The list is read from the app and
  **never downloaded at runtime**. Source: [StevenBlack/hosts](https://github.com/StevenBlack/hosts),
  unified hosts file, **MIT licence**, 72,233 domains, fetched 2026-10-05 and reduced to one host per
  line. To refresh it, replace the file with a newer copy in the same format. Hosts lists block whole
  domains, so some pages may look different; switch *Block ads* off in Settings if one breaks.
- Pop-ups: opened only after a tap, and then in the same tab. Camera, microphone and location are never
  granted to a page. Bad certificates are refused. Links to other apps (`intent:`, `market:`) are ignored.
- Load errors show a page with a Retry button. Fullscreen video uses an overlay with the system bars
  hidden and landscape allowed; Back leaves it.
- The browser still shares cookies, user agent and referer with yt-dlp, except for YouTube.

## Private Vault

- Open it from Home or the Library lock icon. The first time you set a 4-digit PIN (enter, then
  confirm); afterwards you enter it. Fingerprint or face unlock is an optional switch in Settings.
- The PIN is stored as **PBKDF2WithHmacSHA256, random 16-byte salt, 120,000 iterations**, compared in
  constant time. Wrong tries are counted: two are free, then the app locks for 30 seconds, 1 minute,
  5 minutes and 15 minutes, and the counter is stored, so restarting the app does not reset it.
- Moving a file copies it into `filesDir/private/<random>.<ext>`, checks the copy, then removes the public
  copy (and its MediaStore row, so it leaves the gallery). *Restore* puts it back through the normal
  saver. Private items never appear in Home, Library or Downloads and are not touched by "Clear".
- Private videos and audio open in an in-app player, so the file is never handed to another app.
- The PIN and private screens block screenshots and the recents preview (`FLAG_SECURE`; a switch in
  Settings turns it off). The folder locks by itself after the app has been in the background for more
  than 30 seconds.
- **The PIN is a privacy gate, not encryption.** The files are ordinary files in the app's private
  storage: anyone who can read that storage (a rooted phone, a backup tool, a forensic tool) can read them.
  Encryption at rest (for example Tink streaming AEAD with a Keystore key) is deliberately **not** part of
  this version; it is planned as a separate step.

## PDF and HTML viewer

Noirframe can open files handed to it by other apps. Tap a `.pdf`, `.html`, `.htm` or `.xhtml` file in
Files, Downloads, WhatsApp, Gmail or Chrome and Noirframe appears in the "Open with" chooser. The file
opens in `ViewerActivity`, a separate Activity from `MainActivity` (launch mode `standard`, so Back
returns to the app the file came from). Nothing is copied to shared storage and no storage permission
is used.

The Activity answers four kinds of Intent: `ACTION_VIEW` with a PDF type, `ACTION_VIEW` with an HTML
type, `ACTION_VIEW` for file managers that send no type or `*/*` (matched by file name, including names
with extra dots and upper-case extensions), and `ACTION_SEND` of a PDF or HTML file (read from
`EXTRA_STREAM`). `DocumentTypeResolver` trusts a specific mime type and falls back to the extension.

How the PDF viewer works:

- `PdfSessionFactory` opens the file with `ContentResolver.openFileDescriptor`. `PdfRenderer` needs a
  seekable descriptor; if the provider hands over a pipe, the file is copied into `cacheDir` and the
  copy is deleted when the viewer closes (stale copies older than a day are swept on the next open).
- `PdfSession` renders one page at a time behind a `Mutex` on `Dispatchers.IO` (`PdfRenderer` allows a
  single open page) and always closes the page in `finally`. Rendered bitmaps live in an `LruCache`
  sized from a fraction of the heap, and bitmap size is capped (4096 px per edge, 8 million pixels) so a
  huge page or a high zoom cannot cause an out-of-memory crash.
- Zoom (pinch, or double tap) makes the pages wider and re-renders them at the new width. The list
  state and zoom are saved, so rotating the phone keeps your place.
- A password-protected or damaged PDF shows a message and an "Open in another app" button.

How the HTML viewer works:

- **Every HTML file is treated as hostile.** The `WebView` has JavaScript off, network loads blocked,
  and file, content and file-URL access off. DOM storage, geolocation and pop-up windows are off too,
  and mixed content is never allowed.
- Two switches in the toolbar menu, **Enable scripts** and **Allow online content**, are off for every
  file and are *not* remembered: they live in the ViewModel only, never in storage. The page reloads
  when one changes. A warning bar stays visible while either is on.
- The file is read as text (10 MB cap, enforced while reading, not only from the reported size) and
  given to the `WebView` with `loadDataWithBaseURL(null, ...)`. Because there is no base address,
  **images and style sheets stored next to the file do not load**; the screen says so. Inline
  (`data:`) images and styles inside the file work.
- `CharsetDetector` picks the encoding: byte order mark first, then a `<meta charset>` or
  `http-equiv` tag in the first 4 KB, then UTF-8. As in browsers, "iso-8859-1" and similar mean
  Windows-1252, and a UTF-16 label in a readable meta tag means UTF-8.
- Links: `http` and `https` open in the phone's browser, jumps within the page (`#section`) stay, every
  other scheme (`javascript:`, `file:`, `content:`, `intent:`, `mailto:`, `data:` and so on) is blocked
  (`HtmlLinkPolicy`).
- **View source** shows the file as selectable monospace text (first 100,000 characters of a large file).
- Back leaves the source view first, then goes back in the page, then closes the viewer. The `WebView`
  is paused with the screen, and stopped and destroyed when the viewer closes. If the page's renderer
  process is killed, the viewer shows a message instead of crashing the app.

Both viewers:

- The opened `Uri` is kept in `SavedStateHandle`. The read permission that came with the Intent does
  not survive process death, so when the system kills the app and later restores the screen, the
  viewer shows "Open the file again" instead of crashing.
- A `file:` link that points into Noirframe's own private storage is refused, so another app cannot use
  the viewer to read Noirframe's files.
- Android 10+ hides most of shared storage from a plain `file:` link. Apps that still send one cannot
  be read without a storage permission; Noirframe says so instead of asking for the permission.

Unit tests for the pure logic: `DocumentTypeResolverTest`, `PdfMathTest`, `CharsetDetectorTest`,
`HtmlLinkPolicyTest`, `HtmlViewOptionsTest`, `SourcePreviewerTest`.

## Storage

By default files go through MediaStore, so the app needs no storage permission (see Settings for the
chosen-folder and app-storage options). On Android 8-9 (API 26-28),
MediaStore writes need a legacy permission, so downloads there are saved to the app's own folder
(`Android/data/com.najmulcodes.zapflick/files/Movies`) instead.

## Database

Room is at **version 2**. The migration from 1 (`MigrationSql.V1_TO_V2`) adds `downloads.is_private`
(default 0, so every existing download stays public) and the two browser tables. There is no destructive
fallback: a schema change must ship with a migration, or the history would be wiped. The SQL is checked
by `MigrationSqlTest` (it must never drop or delete anything and must use the names Room expects).

## Project layout

```
app/src/main/java/com/najmulcodes/zapflick/
  domain/   models, use cases, the queue (DownloadQueueManager) and the interfaces it depends on;
            pure logic for settings, tabs, ad-block matching, selection, PIN and the viewers
  data/     YoutubeDlEngine (the only file that touches the library, including the yt-dlp updater),
            Room database and migrations, savers (MediaStore, chosen folder, app storage), DataStore
            settings and PIN store, network monitor, ad blocker, PDF session (PdfRenderer)
  service/  DownloadService, notifications, the Android side of the queue
  ui/       theme, navigation (Browse, Home, Downloads, Library, Settings), browser, settings, progress, finished, security
            (PIN and Private Vault), player, background setup, viewer (ViewerActivity)
  di/       Hilt bindings
```
