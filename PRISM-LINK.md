# Prism Link for Android TV

This experimental build uses the official YouTube for Android TV app for online playback. Browse and search in Prism Link, then press OK on a track. YouTube opens with its own active profile. To manage that profile, open YouTube on the TV. The account shortcut in Link opens the official YouTube Music launcher.

- The link contains the public video ID and, where applicable, a public playlist identifier. The fork does not read or transfer the official app’s credentials.
- Signing in to YouTube leaves Prism’s library separate. Playback controls, recommendations, lyrics and the queue are subject to the official player. A local queue or a shuffled selection supplies the starting track. YouTube chooses what plays next.
- Install YouTube for Android TV for playback and the YouTube Music TV launcher for the account shortcut. A missing player produces a single message. The application does not fall back to a second network playback attempt.

## Build

Use JDK 17 and Android SDK 37 as in [the upstream build instructions](CONTRIBUTING.md). The normal app build retains Prism playback. Only the side-by-side application ID below enables handoff.

~~~sh
./gradlew :app:assembleDebug -PsideBySide=ytbridge "-PsideByLabel=Prism Link"
./gradlew :app:testDebugUnitTest --tests com.prism.music.TvYouTubeTest -PsideBySide=ytbridge "-PsideByLabel=Prism Link"
adb install -r app/build/outputs/apk/debug/app-debug.apk
~~~

The test package is `com.prism.music.ytbridge`. It can coexist with the original Prism. Updates must use the same signing key.

Based on [Yigder/Prism v1.9.0](https://github.com/Yigder/Prism/tree/v1.9.0). Fork changes are covered by the [upstream license](LICENSE). This is an independent experiment.
