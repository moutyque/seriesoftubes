# ADR 0008: The Android app opens the website; it is not another host

- Status: proposed
- Date: 2026-12-29

## Context

The iPhone and iPad app bundles the game (ADR 0007), because iOS has no way for an app to show a website as its own.
Android has one: a Trusted Web Activity, where the player's browser shows the site full screen inside the app.

## Decision

- **The app (`android/`) opens https://seriesoftub.es and carries no copy of the game.** GitHub Pages stays the only host
  (ADR 0001), and `src/` has no code for the app.
- **The website vouches for the app** with one static file, `site/.well-known/assetlinks.json`. `release.yml` uploads
  hidden files for it, since the Pages upload action leaves out names that start with a dot.
- **CI never publishes to Google Play.** Uploading there is a manual step. A run started by hand can send an APK to
  testers through Firebase App Distribution, which hosts the APK, never the game.

## Consequences

- App players are never a version behind, and Multimode sees the origin it already knows.
- In Chrome, saves are the browser's: shared with the website, and gone if the player clears the site's data.
- The first start needs a connection. Offline play after that is the service worker's, as on the website.
- Without a browser that supports Trusted Web Activities, or without the right fingerprint in `assetlinks.json`, the
  game still opens, with an address bar.
