# Yo‘lchi

An Android app for preparing for Uzbekistan's driving licence theory exam, in Uzbek and Russian. It works fully offline, is free, and has no ads or accounts.

## What's inside

- **Lesson path.** Short lessons (6 questions) that unlock one after another, mixing the exam's eight topics.
- **Question bank.** Practise any topic freely, run a mixed session, or work only on your mistakes.
- **Mock exam.** The real format: 20 questions, 25 minutes, pass with at most 2 mistakes. Answer in any order, then pick and confirm each answer.
- **Road signs trainer.** A catalogue of 31 signs, all drawn in code, with a quick quiz.
- **Game features.** XP, a daily XP goal, streaks, an exam countdown, readiness score and a weak-topics report.
- **Spaced repetition.** Every answer goes into a Leitner box. Wrong answers come back the same day, then after 1, 3, 7 and 16 days as you get them right.

## Build

Open the project in Android Studio (Ladybug or newer) and press Run, or from a terminal:

```
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. Every push also builds an APK on GitHub Actions (see the "Build APK" workflow's artifacts).

Stack: Kotlin 2.0, Jetpack Compose (Material 3), Navigation Compose, kotlinx.serialization. Min SDK 26, target SDK 34. No network permission.

## Adding questions

Questions live in `app/src/main/assets/questions.json`. Add an entry and rebuild; no code changes needed.

```json
{
  "id": "int_09",
  "topic": "intersections",
  "sign": "p_main",
  "q":       { "uz": "Savol matni", "ru": "Текст вопроса" },
  "options": [ { "uz": "Javob A", "ru": "Ответ A" }, { "uz": "Javob B", "ru": "Ответ B" } ],
  "answer":  1,
  "explain": { "uz": "Izoh", "ru": "Пояснение" }
}
```

- `topic` is one of: `signs`, `intersections`, `signals`, `maneuvers`, `special`, `general`, `transport`, `safety`.
- `sign` is optional and must be an id from `data/Signs.kt` (it is drawn above the question).
- `answer` is the zero-based index of the correct option. Entries with an unknown topic or a bad index are skipped.
- Lessons are rebuilt automatically from the bank, in chunks of 6 per topic.

Every sign in `Signs.kt` also becomes a "What does this sign mean?" question automatically. To add a sign, add it to `Signs.kt` and a matching drawing branch in `ui/components/SignArt.kt`.

## Content and sources

The questions are **original**, written for this app from the Traffic Rules of the Republic of Uzbekistan (Cabinet of Ministers Resolution No. 172 of 12 April 2022, [lex.uz](https://lex.uz/uz/docs/-5953883)). They are not the official exam bank. The exam format (20 questions, 25 minutes, at most 2 mistakes) comes from public guides such as [osonprava.uz](https://osonprava.uz/ru/blog/pravila-teoreticheskogo-ekzamena) and [infoedu.uz](https://infoedu.uz/avtotest-imtihon-qoidalari).

Third-party question sites (for example osonprava.uz) state that their questions, images and explanations are their intellectual property, so none of their content is copied here. Road signs are drawn in code rather than copied from image sets.

## Licences

- Geist and Geist Mono fonts: SIL Open Font License 1.1 (see `app/src/main/assets/GEIST_LICENSE.txt`).
