# ADR 0003: Russian and English, chosen by the user

Date: 2026-12-01. Status: accepted.

## Context

Users must be able to use ITlingo in Russian or English. Two kinds of text are involved:
the interface (buttons, headings, messages) in the React app, and the learning content (topics,
questions, answer options, explanations) stored in the database and served by the API. Translating only
the interface would leave the quiz in English. Only two languages are planned.

## Decision

1. **Interface:** a small in-house module in `frontend/src/i18n/` — typed dictionaries `en.ts` and
   `ru.ts` (the Russian dictionary must satisfy the English one's type, so a missing key fails the
   build), a `LanguageProvider` React context, a `useI18n()` hook returning `{ lang, setLang, t }`, and
   a `LanguageSwitch` component. No i18n library.
2. **Choice of language:** stored in `localStorage` key `itlingo.lang` (`'ru' | 'en'`). On first visit
   the default is Russian if `navigator.language` starts with `ru`, otherwise English.
   `document.documentElement.lang` follows the choice. The switch is on the login screen and in the
   app's top bar.
3. **Content:** the API takes an optional `lang` query parameter (`ru` or `en`, default `en`, anything
   else treated as `en`) on `GET /api/topics`, `GET /api/topics/{slug}/questions` and `POST /api/answers`
   (the explanation). Russian text is stored next to the English text (nullable Russian columns on the
   existing tables); when a Russian value is missing the English one is returned. The correct answer is
   still identified by index, so option order is the same in both languages.
4. **Existing databases:** the seeder fills in missing Russian translations for the known starter
   content on startup, idempotently, without touching user data.

## Consequences

- No new dependencies; both languages are checked at compile time on the frontend.
- Adding a third language later means new columns and a new dictionary; if that happens, move content
  translations to a separate translations table in a new ADR.
- Technical terms (`final`, `HAVING`, `git switch -c`) stay as they are in the Russian content.
