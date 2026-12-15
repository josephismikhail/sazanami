<p align="center">
  <img src="docs/assets/readme/branding/app-icon.png" width="120" alt="Sazanami+ app icon">
</p>

<h1 align="center">Sazanami+</h1>

<p align="center">
  <strong>English</strong> | <a href="README.es.md">Español</a>
</p>

<p align="center">
  <strong>An offline, privacy-first Android music player for your own music library.</strong>
</p>

<p align="center">
  <img alt="Android 8.0+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white">
  <img alt="License GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-blue">
</p>

<p align="center">
  <a href="https://github.com/josephismikhail/sazanami/releases/download/v1.4.0-pixel.3/Sazanami-Plus-1.4.0-pixel.3-arm64-v8a.apk"><strong>Download Sazanami+ for arm64 Android</strong></a>
  ·
  <a href="https://github.com/rsgarrido/sazanami/releases">Original Sazanami releases</a>
</p>

**Sazanami+** is a fork of [Sazanami 1.4.0](https://github.com/rsgarrido/sazanami/releases/tag/v1.4.0). It indexes your library faster and speeds up saving and restoring large queues. You can install it alongside the original player. Both apps read the same audio files and keep separate playlists and listening histories.

---

## Sazanami+

Sazanami+ is a local Android music player built for people who own and manage their own music files.

It combines a modern music library with deeply customizable player interfaces, nostalgic hardware-inspired themes, multiple persistent queues, Smart Playlists, real file-tag editing, listening statistics, local lyrics, audio tools, Android Auto, and home-screen widgets.

Adaptive layouts make better use of supported tablets and larger screens, with two additional player themes for compatible tablets in landscape. Offline lyrics include embedded lyrics, Enhanced LRC, and a built-in editor.

Sazanami+ is designed around local playback and privacy. Your music library does not require a streaming service or an account, and Sazanami+ does not track or sell your listening data.

## Highlights

- **Your local music library** — Browse songs, albums, artists, playlists, folders, and genres with sorting, filtering, ratings, favorites, search, and recently played/added views.
- **Six standard player experiences, plus two tablet-landscape themes** — Choose between the customizable Sazanami Default player and five retro-inspired interfaces, with Pocket Advance and Pocket Horizon for supported tablets in landscape. Save your Default-player setup as My Player.
- **Adaptive layouts** — Navigation, library views, and supporting screens make better use of supported tablets and larger displays, with expanded-player landscape arrangements where supported.
- **English and Spanish** — Use the app in English or neutral Latin American Spanish, with a language choice independent of your device language.
- **Multiple persistent queues** — Create, rename, switch between, preview, and reorder separate playback queues without losing your place.
- **Manual and Smart Playlists** — Build traditional playlists or create rule-based collections using metadata, ratings, listening history, dates, play counts, and more.
- **Real metadata editing** — Edit supported tags and artwork directly in your music files rather than maintaining app-only metadata.
- **Advanced audio tools** — Graphic and parametric equalization, ReplayGain, crossfade, album-transition preservation, audio offload, waveform seeking, and a sleep timer.
- **Experimental USB Direct playback** — Play supported FLAC files through compatible USB DACs using a native output path, with an explicit opt-in and standard Android audio as the fallback.
- **Listening statistics** — Explore listening time, play counts, trends, top tracks, artists, and albums across configurable time ranges.
- **Offline lyrics and editor** — Read external `.lrc` files or supported embedded lyrics, from plain text to line synchronization and Enhanced LRC karaoke highlighting. Create and refine lyrics with the built-in editor.
- **Android integration** — Background playback, notification and lock-screen controls, Bluetooth/media buttons, Android Auto, and resizable home-screen widgets.
- **Backup and restore** — Export and restore supported Sazanami+ library data, history, ratings, playlists, preferences, and other app state.

## Player Themes

Sazanami+ includes six standard expanded-player designs built on the same playback system. Each standard theme has its own mini player, interactions, visual identity, and transition into the full player.

Pocket Advance and Pocket Horizon provide two additional player experiences for supported tablet-landscape configurations.

<table>
  <tr>
    <td align="center" valign="top">
      <strong>Sazanami Default</strong><br><br>
      <img src="docs/assets/readme/themes/default.webp" height="480" alt="Sazanami Default theme"><br><br>
      Highly customizable
    </td>
    <td align="center" valign="top">
      <strong>Classic Wheel</strong><br><br>
      <img src="docs/assets/readme/themes/classic-wheel.webp" height="480" alt="Classic Wheel theme"><br><br>
      Wheel-driven portable-player interface
    </td>
    <td align="center" valign="top">
      <strong>Retro Rack</strong><br><br>
      <img src="docs/assets/readme/themes/retro-rack.webp" height="480" alt="Retro Rack theme"><br><br>
      Rack-style player with a live spectrum and queue
    </td>
  </tr>
  <tr>
    <td align="center" valign="top">
      <strong>Pocket Flip</strong><br><br>
      <img src="docs/assets/readme/themes/pocket-flip.webp" height="480" alt="Pocket Flip theme"><br><br>
      Handheld-inspired controls and reactive track data
    </td>
    <td align="center" valign="top">
      <strong>Pocket Cassette</strong><br><br>
      <img src="docs/assets/readme/themes/pocket-cassette.webp" height="480" alt="Pocket Cassette theme"><br><br>
      Cassette-inspired reels, tape motion, and transport controls
    </td>
    <td align="center" valign="top">
      <strong>Pocket Disc</strong><br><br>
      <img src="docs/assets/readme/themes/pocket-disc.webp" height="480" alt="Pocket Disc theme"><br><br>
      Digital portable-player layout with reactive levels
    </td>
  </tr>
</table>

### Make the Default player yours

The Sazanami Default player can be customized with different artwork layouts, seekbar styles, waveform density, backgrounds, progress colors, artwork shape and sizing, control styles, metadata alignment, layout density, and more.

Your custom configuration is saved as **My Player**, so you can return to it after trying any of the four built-in presets.

Retro themes also provide their own configurable color schemes.

<p align="center">
  <img src="docs/assets/readme/animations/player-transition.webp" alt="Sazanami+ mini player to expanded player transition" width="360">
</p>

Player transitions are interactive rather than simple screen changes. Artwork and selected interface elements move between the mini player and expanded player as you drag.

### Adaptive tablet and landscape layouts

On supported tablets and larger screens, adaptive navigation and content layouts give your music more room. A side navigation rail, improved library arrangements, and layouts adapted for Home, search, Queue Hub, and lyrics make better use of the available display.

The Sazanami Default expanded player offers **Balanced**, with artwork beside playback information and controls, and **Wide Waveform**, with a dedicated wider waveform and progress area, when there is enough room. Available arrangements depend on screen space and text size. Landscape availability also depends on your device and Android version; it is not supported universally on phones or tablets.

### Tablet-landscape themes

**Pocket Advance** and **Pocket Horizon** are separate choices under **Tablet Landscape Theme**. They require a supported tablet in full-screen landscape with enough room for the interface. Phone, split-screen/multi-window, foldable, and desktop/external-display configurations are not supported for these themes. Other configurations use your normally selected player theme.

#### Pocket Advance

A handheld-inspired console interface with an interactive D-pad and playback controls, integrated Songs, Albums, and Artists browsing, and customizable console, LCD, and control colors.

<p align="center">
  <img src="docs/assets/readme/themes/pocket-advance-landscape.webp" width="800" alt="Pocket Advance player on a tablet in landscape, with album artwork, track information, and console controls"><br>
  <em>Pocket Advance — handheld-inspired playback on supported tablets in landscape.</em>
</p>

#### Pocket Horizon

A widescreen handheld-inspired interface with an interactive D-pad, analog stick, face buttons, and shoulder controls. Browse your music, follow playback with a waveform-inspired progress display, and customize console finishes, LCD palettes, and background wave effects.

<p align="center">
  <img src="docs/assets/readme/themes/pocket-horizon-landscape.webp" width="800" alt="Pocket Horizon player on a tablet in landscape, with music browsing tabs, playback controls, and a waveform-inspired progress bar"><br>
  <em>Pocket Horizon — widescreen browsing and playback on supported tablets in landscape.</em>
</p>

## Lyrics

Lyrics 2.0 brings your own lyrics into the listening experience, entirely offline.

### Sources and formats

Use external `.lrc` files from your selected lyrics folders or read embedded lyrics from supported audio metadata. Sazanami+ displays plain-text unsynchronized lyrics, follows line-synchronized lyrics, and highlights individual words or segments when reliable Enhanced LRC timing is available. Embedded synchronization requires LRC-formatted text in a supported lyrics field.

### Built-in lyrics editor

Create or refine lyrics in **Plain Text**, **Synchronize**, or **Raw LRC** mode. Listen while stamping line timestamps, replay a line, and adjust its timing to improve synchronization.

Import local lyrics documents and export the current content as `.txt` or `.lrc`, depending on its timing. Recover unfinished drafts and include saved lyrics edits in Sazanami+ backups; drafts are not included in backups.

**Saving keeps your edits locally in Sazanami+.** Reading embedded lyrics does not mean edits are written back to audio metadata, and saving does not overwrite original external LRC files. Export is a separate action to a destination you choose; it does not save edits in the app.

<p align="center">
  <img src="docs/assets/readme/screens/lyrics-editor.webp" width="360" alt="Sazanami+ lyrics editor in Synchronize mode, showing line timestamps and playback-assisted timing controls">
</p>

## Explore Sazanami+

### Home and Library

Quickly return to pinned music, recently played tracks, recently added music, and favorites from Home, then browse and manage the full library through Songs, Albums, Artists, Playlists, Folders, and Genres.

<p align="center">
  <img src="docs/assets/readme/screens/home.webp" width="42%" alt="Sazanami+ Home screen">
  &nbsp;&nbsp;
  <img src="docs/assets/readme/screens/library-songs.webp" width="42%" alt="Sazanami+ song library">
</p>

### Albums and Playlists

Album pages combine large artwork, album metadata, technical audio information, playback actions, and the full track listing.

Manual playlists support custom ordering and artwork, while Smart Playlists can build dynamic collections from rules based on metadata, ratings, listening history, play counts, dates, and more.

<p align="center">
  <img src="docs/assets/readme/screens/album-detail.webp" width="42%" alt="Sazanami+ album detail">
  &nbsp;&nbsp;
  <img src="docs/assets/readme/screens/playlists.webp" width="42%" alt="Sazanami+ playlists">
</p>

### Smart Playlists

Build reusable rules, choose how matching songs are sorted, optionally limit the result count, and preview the matches before saving.

<p align="center">
  <img src="docs/assets/readme/screens/smart-playlist-editor.webp" width="360" alt="Sazanami+ Smart Playlist editor">
</p>

### Multiple Queues

Sazanami+ is not limited to one temporary playback queue.

Create and name multiple queues, preview another queue before switching to it, reorder upcoming songs, and return to a queue with its playback state preserved.

<p align="center">
  <img src="docs/assets/readme/screens/queue-hub.webp" width="360" alt="Sazanami+ Queue Hub">
</p>

### Listening Statistics

Track how you listen over Today, 7 days, 30 days, This month, This year, All time, or a custom range.

See recorded listening time, qualified plays, completion counts, trends, and your top tracks, artists, and albums.

<p align="center">
  <img src="docs/assets/readme/screens/statistics-overview.webp" width="42%" alt="Sazanami+ listening statistics overview">
  &nbsp;&nbsp;
  <img src="docs/assets/readme/screens/statistics-top-listening.webp" width="42%" alt="Sazanami+ top listening statistics">
</p>

### Equalizer

Sazanami+ includes Graphic and Parametric EQ modes with presets, import/export support, configurable preamp, automatic headroom, response analysis, and an optional sample-peak limiter.

<p align="center">
  <img src="docs/assets/readme/screens/equalizer.webp" width="360" alt="Sazanami+ parametric equalizer">
</p>

### Experimental USB Direct Playback

Sazanami+ offers an optional native USB audio path for compatible USB DACs. It supports stereo FLAC files in **16-bit at 44.1/48 kHz** and **24-bit at 48/96 kHz**. USB Direct uses its own playback queue and supports player controls, seeking, and track navigation.

To try it, open **Settings → USB Audio**, enable **Experimental USB Direct playback**, acknowledge the warning, and select USB Direct as the audio output. The feature is **off by default**; regular Android audio playback remains available, including with USB DACs.

**USB Direct is experimental.** Compatibility and uninterrupted playback are not guaranteed: audio may stutter or stop on some devices. Bit-perfect output has not been independently verified.

### Edit Your Music Files

Edit supported metadata such as title, artist, album, album artist, date/year, genre, composer, publisher, BPM, disc information, comments, copyright, and artwork.

Changes are written to supported music files instead of existing only inside Sazanami+.

<p align="center">
  <img src="docs/assets/readme/screens/metadata-editor.webp" width="360" alt="Sazanami+ metadata editor">
</p>

### Home Screen Widgets

Sazanami+ provides resizable widgets with Previous, Play/Pause, and Next controls.

Widget appearances can follow the current player theme or use Sazanami Default, System/Dynamic, Retro Rack, Pocket Cassette, Classic Wheel, Pocket Flip, or Pocket Disc styling.

<p align="center">
  <img src="docs/assets/readme/screens/home-screen-widgets.webp" width="360" alt="Sazanami+ home-screen widgets">
</p>

## Privacy and Offline Use

Sazanami+ is built around music stored on your device.

- No Sazanami+ account is required.
- No streaming subscription is required.
- Your listening history and library data are stored locally.
- Sazanami+ does not track your listening for advertising or sell your listening data.
- Local artwork, metadata, lyrics, playlists, ratings, queues, and statistics are managed as part of your own library experience.

Sazanami+ intentionally focuses on local music ownership rather than turning your library into another online service.

## Feature Overview

<details>
<summary><strong>Library and organization</strong></summary>

- Songs, Albums, Artists, Playlists, Folders, and Genres
- List and grid views
- Adaptive navigation and content layouts for supported tablets and larger screens
- Library sorting and filtering
- Favorites
- 1–5 star ratings
- Recently Added
- Recently Played
- Most Played
- Search across songs, albums, artists, and playlists
- Up to four pinned Home items
- Custom artist pictures
- Playlist artwork and automatic collages
- Playlist folders
- M3U import and M3U8 export

</details>

<details>
<summary><strong>Playback and queues</strong></summary>

- Background playback
- Previous / Next
- Play / Pause
- Shuffle
- Repeat Off / All / One
- Play Next
- Add to current queue
- Add to another queue
- Play in a new queue
- Multiple named persistent queues
- Queue reordering
- Playback-position restoration
- Jump to the current song's album from Now Playing in supported player themes
- Crossfade
- Album-transition preservation
- Smooth play/pause
- ReplayGain
- Audio offload when compatible
- Sleep timer

</details>

<details>
<summary><strong>Playlists</strong></summary>

- Manual Playlists
- Smart Playlists
- Smart Playlist rules based on listening behavior, metadata, and library/file information
- Match-all / match-any rule behavior
- Sort field and direction
- Optional song limits
- Live result preview
- Generated playlist suggestions
- Playlist folders
- Custom ordering for manual playlists
- Playlist artwork
- M3U import
- M3U8 export

</details>

<details>
<summary><strong>Audio and lyrics</strong></summary>

- Graphic equalizer
- Parametric equalizer
- EQ presets
- EQ text/file import and export
- Preamp control
- Automatic headroom
- Sample-peak limiter
- A/B EQ comparison
- ReplayGain
- Waveform seeking
- Experimental USB Direct FLAC playback with compatible DACs
- External `.lrc` files and embedded lyrics in supported audio metadata
- Plain-text unsynchronized and line-synchronized lyrics
- Enhanced LRC word- or segment-level karaoke highlighting
- Lyrics folder scanning
- Built-in lyrics editor: Plain Text, Synchronize, and Raw LRC
- Playback-assisted line timestamp editing
- Local lyrics import/export and draft recovery
- Saved lyrics edits stored in Sazanami+ and included in app backups

</details>

<details>
<summary><strong>Personalization</strong></summary>

- Six standard player themes, plus Pocket Advance and Pocket Horizon for supported tablets in landscape
- Separate tablet-landscape theme selection and appearance customization
- Balanced and Wide Waveform layouts for the Default player where supported
- Four built-in Default-player presets
- Saved custom Default-player configuration: My Player
- System / Light / Dark app appearance
- App language: System default / English / Español
- Multiple artwork-transition styles
- Seekbar and waveform customization
- Artwork sizing, shape, fit, and shadow
- Background styles and blur controls
- Playback-control styles and sizing
- Metadata alignment and layout density
- Album-derived colors
- Custom retro-theme colors
- Sazanami / Space Grotesk font
- Device-default font
- Theme-aware mini players
- Theme-specific player transitions
- Multiple home-screen widget styles

</details>

<details>
<summary><strong>Listening history and statistics</strong></summary>

- Listening-time tracking
- Qualified play counts
- Completion counts
- Listening trends
- Top tracks
- Top artists
- Top albums
- Multiple date ranges
- Custom date range
- Spotify Extended Streaming History import
- Manual matching between imported history and local tracks

</details>

<details>
<summary><strong>Android integration</strong></summary>

- Media notification
- Lock-screen controls
- Bluetooth/headset media controls
- Background Media3 playback service
- Android Auto browsing and playback
- Home-screen widgets
- Playback restoration

</details>

## Download and Installation

### GitHub Releases

The Sazanami+ APK is available for arm64 Android devices.

**[Download Sazanami+](https://github.com/josephismikhail/sazanami/releases/download/v1.4.0-pixel.3/Sazanami-Plus-1.4.0-pixel.3-arm64-v8a.apk)** · [Original Sazanami stable release](https://github.com/rsgarrido/sazanami/releases/latest)

Sazanami+ requires **Android 8.0 (API 26) or newer**.

To install:

1. Download the latest Sazanami+ APK from GitHub Releases.
2. Open the downloaded APK on your Android device.
3. If Android asks, allow your browser or file manager to install apps from that source.
4. Install Sazanami+.
5. Open the app and grant access to the music you want Sazanami+ to use.

### Updating

Open the new Sazanami+ APK and choose **Update** to keep your playlists, settings, and history.

Backups are still recommended before major updates or when moving to another device.

## Technology

Sazanami+ is primarily written in **Kotlin** and uses **Jetpack Compose** and **Material 3** for its interface.

Core technologies include:

- **Media3 / ExoPlayer** — playback, MediaSession integration, background audio, and Android Auto
- **Room** — playlists, listening history, ratings, persistent queues, and other structured app data
- **DataStore** — application preferences
- **Jetpack Glance** — Android home-screen widgets
- **MediaStore and Storage Access Framework** — local library and user-selected file/folder access
- **C++ / Android media APIs** — offline waveform analysis and native USB Direct FLAC playback

Sazanami+ uses a `MediaLibraryService` so playback and external controls remain independent of the main Compose UI.

## Building from Source

Clone the repository:

```bash
git clone https://github.com/josephismikhail/sazanami.git
cd sazanami
```

Open the project in Android Studio and allow Gradle to synchronize the project.

Build the Sazanami+ APK for arm64 Android with Gradle.

```bash
./gradlew :app:assemblePixelTest
```

On Windows:

```powershell
.\gradlew.bat :app:assemblePixelTest
```

## Documentation

Additional technical documentation will be added under [`docs/`](docs/).

## Feedback and Issues

Bug reports, feature requests, and change suggestions are welcome through GitHub Issues. Use the dedicated templates to share the details:

- [Bug report](https://github.com/rsgarrido/sazanami/issues/new?template=bug_report.md) — Describe the problem, steps to reproduce it, and your app and Android versions.
- [Feature request or change suggestion](https://github.com/rsgarrido/sazanami/issues/new?template=feature_request.md) — Describe your idea and how it would improve Sazanami.

## License

Sazanami+ is licensed under the **GNU General Public License v3.0**.

See [`LICENSE`](LICENSE) for the full license text.

Bundled fonts and third-party resources retain their respective licenses. See [Third-Party Notices](docs/THIRD_PARTY_NOTICES.md) for libFLAC attribution and licensing information.

## Acknowledgements

Sazanami+ is built with open-source Android technologies and libraries including Jetpack Compose, AndroidX Media3, Room, Glance, Coil, and Jaudiotagger.

The default Sazanami+ typeface is **Space Grotesk**, distributed under the Open Font License.

Some player designs are inspired by the visual language of classic portable music hardware and desktop media players. Sazanami+ is an independent project and is not affiliated with the manufacturers or developers of those products.
