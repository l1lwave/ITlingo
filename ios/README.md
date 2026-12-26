# ITlingo for iPhone (SwiftUI)

Native client for the ITlingo backend. The web project lives in the repository root.

## Build and run

Needs Xcode 26 and XcodeGen (`brew install xcodegen`).

```bash
cd ios
xcodegen generate                      # creates ITlingo.xcodeproj from project.yml
open ITlingo.xcodeproj                 # then pick an iPhone simulator and press Run
```

Command-line build check:

```bash
xcodebuild -project ITlingo.xcodeproj -scheme ITlingo -destination 'platform=iOS Simulator,name=iPhone 17' build
```

## Server

The default server is `http://localhost:8081`: the backend on the same Mac, which the simulator can reach. Start it as
described in the [main README](../README.md).

A real iPhone cannot reach `localhost` on the Mac, so it needs an https address. One way is an ngrok tunnel to the
frontend's preview server, which passes `/api` on to the backend:

```bash
cd frontend && npm ci && npm run build && npm run preview
```

```bash
ngrok http 4173
```

Then tap **Server** on the sign-in screen and enter the ngrok address (`https://<name>.ngrok-free.app`). The address is
stored on the device.

The Privacy Policy and Terms links open pages of the web app, so they work only when the server address also serves the
frontend, as in the ngrok setup above.

## What the app does

- **Sign-in:** registration and sign-in with email and password. The session token is kept in the Keychain.
- **Path:** course switcher, topics with progress, and the list of questions of each topic.
- **Exercises:** all types: choice, listen, translate, transcribe, word bank and match, with explanations and XP.
  Listening uses the speech synthesis of iOS.
- **Practice:** review of mistakes, and flashcards with English IT terms. Known cards are remembered on the device.
- **Theory:** the Java chapters with code, tables and images. Tapping a word shows its Russian translation.
- **Glossary:** English words in the exercises can be tapped for a translation.
- **Profile:** streak, XP, interface language (English or Russian) and sign-out.

## Limitations

- Google sign-in works only on the web.
- The app needs a connection to the server; there is no offline mode.
- There are no automated tests for the app yet.
