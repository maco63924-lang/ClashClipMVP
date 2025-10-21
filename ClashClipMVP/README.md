# ClashClipMVP (Android skeleton)

Dieses Repository enthält ein **minimal** lauffähiges Android-Studio-Projekt (Kotlin + Jetpack Compose) mit:
- Video-Import (Datei-Auswahl)
- ExoPlayer-Preview
- Demo Trim & Export via FFmpegKit (mobile-ffmpeg style)
- Einfache Compose UI

## Setup
1. Öffne Android Studio (Electric Eel oder neuer empfohlen).
2. File -> Open... und wähle den Ordner `ClashClipMVP`.
3. Warte bis Gradle sync beendet ist.
4. Baue und starte die App auf einem Gerät (emulator kann Probleme mit Media-Codecs haben).

## Hinweise
- In `app/build.gradle` sind die Abhängigkeiten für ExoPlayer und `ffmpeg-kit-full` eingetragen.
- FFmpegKit ist groß — es ist in diesem Demo-Projekt als `full` Variante gesetzt für maximale Kompatibilität. Für Produktion wähle eine schlankere Variante.
- Die App kopiert importierte Videos in den Cache (vereinfachtes Beispiel) — das ist nicht optimal für große Dateien.
- Android 11+ hat Scoped Storage; in einem echten Release solltest du Storage-APIs und Berechtigungen korrekt handhaben.

## Was du noch tun solltest
- Ersetze ffmpeg-kit Version ggf. mit einer neuen LTS-Version.
- Ersetze `getPathFromUri` mit robusteren ContentResolver-Handling (z.B. MediaStore queries).
- Implementiere On-device Highlight Detection (TFLite) — ich kann das gerne als nächsten Schritt liefern.

Viel Erfolg — sag Bescheid wenn ich den Code nachträglich erweitern oder eine ausführbare APK bauen soll.


## CI: Automatischer Debug-APK Build via GitHub Actions


Du kannst jetzt die Debug-APK automatisch bauen lassen (ohne Android Studio) — GitHub Actions erledigt das und stellt die APK als Artefakt zum Download bereit.

### Schritte:
1. Erstelle ein neues Repository auf GitHub und push den Inhalt dieses Projekts (alle Dateien).
2. Die Workflow-Datei `.github/workflows/android-build-debug.yml` ist bereits enthalten.
3. Gehe im GitHub-Repository zur Seite **Actions** und starte den Workflow manuell (`Run workflow`) oder pushe in den `main`-Branch.
4. Nach erfolgreichem Lauf findest du unter **Artifacts** die herunterladbare `app-debug-apk` (Datei: `app-debug.apk` oder `app-debug-unsigned.apk` je nach Build).
5. Lade die APK herunter und installiere sie auf deinem Android 14 Gerät:
   - Aktiviere in den Einstellungen: `Install unknown apps` für den Browser oder Dateimanager.
   - Öffne die APK-Datei und installiere sie.

Hinweis: Die GitHub Actions-Umgebung verwendet die Standard-Debug-Signatur (kein Play-Store-Signing). Die so erzeugte Debug-APK ist ideal zum Testen.
