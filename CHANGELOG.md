# 25-Day Challenge Log

Each day has one commit and one tag (`day-NN`) marking the project state at the end of that day.

## Day 01 — 2026-12-06

- Starting point: the Gemini Learning app as it was before this log began (Day 1 is the first day of the challenge).
- Git set up for the project; `.gitignore` extended for Kotlin cache and signing/Firebase files.
- Learned to set up Firebase AI Logic in the app: Firebase project and `google-services.json`, the Firebase BoM plus the `firebase-ai` dependency, and a shared Gemini model created through `Firebase.ai`.
- App Check added (debug provider for development, Play Integrity for release).

### What I learned

- One commit + one tag per day: `git diff day-01 day-02`
- Firebase AI Logic: call Gemini via Firebase SDK, no API key in app
- Setup: Firebase project, `google-services.json` in `app/`, Google Services plugin, Firebase BoM
- Model: `Firebase.ai(...).generativeModel(name)`, lazy, shared
- `google-services.json` + signing files stay out of git
- App Check: debug provider local, Play Integrity release

## Day 02 — 2026-12-13

- Starting point: `day-01` (end of Day 01).
- Ask screen now streams the reply as it is generated (`generateContentStream`) instead of waiting for the full response.
- Added a Stop button to cancel a streaming reply; the text received so far is kept.
- Shows timing stats under the reply: TTFT (time to first token) and total time.
- Prompt token count now runs in parallel with the stream so it doesn't delay the first token.
- App name changed to "Gemini Chat".

### What I learned

- `generateContentStream` = Flow of chunks; append text to state, reply shows live
- TTFT = feels responsive; total = full wait. Use `TimeSource.Monotonic`, not wall clock
- Cancel: keep `Job`, call `cancel()`; catch `CancellationException`, update state, rethrow
- Catch `CancellationException` before `Exception`, else Stop looks like error
- `async` for token count in parallel; `await()` before finish
- UI state immutable: `_uiState.update { it.copy(...) }`, UI derived from state only

## Day 03 — 2026-12-13

- Starting point: `day-02` (end of Day 02).
- New offline Sampling playground screen: shows how temperature, Top-K and Top-P choose the next word, no network needed.
- `Sampler` turns raw word scores into probabilities (softmax with temperature), shortlists with Top-K then Top-P, and picks a word by weighted random draw. Unit tests in `SamplerTest`.
- `SamplingViewModel` holds the state; `SamplingScreen` shows the controls and word probabilities.
- Home screen has a new "Sampling playground" card; `Sampling` added as a navigation destination.

### What I learned

- Temperature: softmax of `score / temperature`; low = sharper, high = flatter
- Subtract the max score before `exp()` so low temperatures don't overflow
- Top-K keeps the K likeliest words; Top-P keeps the smallest set whose probability adds up to P
- After shortlisting, renormalize so probabilities add up to 1 again, then pick randomly by weight

## Day 04 — 2026-12-13

- Starting point: `day-03` (end of Day 03).
- New "Roast my code" screen: paste Kotlin, get a short roast, a fix and a score out of 10 from "Captain Barnacle".
- Three prompt styles to compare: Plain (no system instruction), Persona (system instruction), and Persona + examples (few-shot).
- Reply streams in; `parseRoast` splits it into Roast / Fix / Score by label and never throws. Unit tests in `RoastParserTest`.
- Roast result is drawn as a card that can be shared as a PNG through the share sheet (`FileProvider` + `file_paths.xml`).
- Home screen has a new "Roast my code" card; `Roast` added as a navigation destination.

### What I learned

- System instruction sets persona and rules; few-shot examples lock the output format
- Same model, three styles: compare Plain vs Persona vs Persona + examples
- Parse model text by labels (`Roast:`, `Fix:`, `Score:`); handle missing parts and code fences
- Share an image: save bitmap to cache, `FileProvider` URI, `ACTION_SEND` with `FLAG_GRANT_READ_URI_PERMISSION`
- Keep `roastedCode` in state so the card shows what was roasted, not what is typed now

## Day 05 — 2026-12-13

- Starting point: `day-04` (end of Day 04).
- New Mock Interviewer: pick a topic (Compose, Coroutines, Architecture, Performance, Testing) and a level (Junior, Mid, Senior), answer 5 Android questions from a Gemini interviewer, then get a scorecard.
- Live chat with Gemini through `startChat(history)`. `Interview` keeps the history and only remembers a turn after a good reply, so a failed request never pollutes it.
- Token meter and cost estimate from `usageMetadata`, shown per request and in total.
- Answer 5 is scored twice in parallel, once with full memory and once with only the last 3 turns, so you can compare score and input tokens.
- `parseScorecard` reads Score / Strongest / Weakest / Study next and returns null if any is missing, so the plain reply is shown instead. Unit tests in `ScorecardParserTest`.
- Failed requests can be retried: the answer goes back into the box and the bubble is removed.
- Scorecard can be shared as a PNG (`FileProvider`, new `interview/` cache path). Keyboard resizes the screen (`adjustResize`).
- Home screen has a new "Mock Interviewer" card; `MockInterview` added as a navigation destination.

### What I learned

- `startChat(history)` is stateless per call: you decide what history each request sees
- Add a turn to history only after a successful reply; retry must not duplicate it
- Full memory vs last 3 turns: same question, compare score and input tokens
- `usageMetadata`: prompt tokens in, candidates + thoughts tokens out; cost = tokens × price
- The app counts "Answer N of 5"; don't ask the model to count
- `async` inside `supervisorScope` runs two requests in parallel; one failing doesn't cancel the other
