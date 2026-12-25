# Contributing to Status Bar Lyric

Thanks for helping out! Bug reports, translations and code are all welcome.

## Reporting a problem or suggesting something

[Open an issue](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/issues/new/choose) and pick the form that fits. For questions, use [Discussions](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/discussions). Please report security problems privately, as described in [SECURITY.md](SECURITY.md).

For bugs, the LSPosed / Vector log helps the most. Lines from this module contain `StatusBarLyric16`. The log also shows which songs you played, so remove anything you don't want to share.

## Changing the code

You need **JDK 21** and the Android SDK (**API 36**). The [README](README.md#technical-details--building) explains how the module works and how to build it.

1. Fork the repo and create a branch from `master`.
2. Make your change. Keep each pull request to one topic.
3. Run the tests and lint:

   ```bash
   ./gradlew testDebugUnitTest lintDebug
   ```

4. Open a pull request against `master`. GitHub runs the unit tests and builds the APKs.

For a large change, please open an issue first so we can agree on the approach.

### Things to know

- **The hook runs inside System UI.** A crash there can take the whole status bar down, so handle failures and keep network calls off the main thread.
- **No new runtime libraries in the hook.** It uses only Android framework classes, so nothing extra is loaded into System UI.
- **Add unit tests** when you change lyrics fetching, parsing, syncing or saved settings.
- **Test on a real device** if you change what is drawn on screen, and mention the device, ROM and Android version in the pull request.

## Translating

The app's text is in `app/src/main/res/values/strings.xml`. To add a language:

1. Copy that file to `app/src/main/res/values-<language>/strings.xml` and translate the text. Keep the names and placeholders such as `%1$s` unchanged.
2. Add the language's own name to every `strings.xml` and to the picker list in `ui/AppLocale.kt`.

When you add or change English text, update the existing translations too if you can. If you can't, say so in the pull request.

## License

Contributions are released under the project's [GPL-3.0 license](LICENSE).

By taking part you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
