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

The default server is `http://localhost:8081` (the backend on the same Mac; the simulator reaches it).
On a real iPhone, change the **Server** field on the login screen to a public address, for example the ngrok
URL of the frontend's preview server (`https://<name>.ngrok-free.app`) or a backend address that the phone can reach.
The address is stored on the device.

## Scope (first version)

- Sign in and registration (email and password).
- Courses and topics, progress per topic.
- Quiz for choice and listen questions, with answer checks, explanations and XP.
- Profile with XP, streak and sign-out.

Not yet: other question types (translate, transcribe, word bank, match), flashcards, mistakes review,
Google sign-in, glossary.

The session token is kept in the Keychain.
