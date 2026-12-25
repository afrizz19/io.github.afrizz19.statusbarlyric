# Security policy

## Supported versions

Security fixes go into the [latest release](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/releases/latest). Older versions don't get separate fixes, so please update first.

## Reporting a vulnerability

Please don't describe a security problem in a public issue. Use the [private report form](https://github.com/afrizz19/io.github.afrizz19.statusbarlyric/security/advisories/new) instead. Only the maintainer can see it.

If the form isn't available, open an issue that asks for a private way to get in touch, without any details of the problem.

Please include:

- the app version, Android version and ROM
- the framework you use (LSPosed or Vector) and its version
- what an attacker could do, and the steps to reproduce it

This is a free project run in spare time, so replies can take a while. Please give a fix time to be released before you share the details publicly.

## What matters most here

The module runs inside the System UI process, which has more access than a normal app. Reports about these are especially useful:

- lyrics or track information that can crash System UI or run code in it
- other apps being able to read or change the module's settings
- problems with the release APKs, their signing or the update check

Problems in LSPosed, Vector, your ROM or a lyrics service should go to those projects.
