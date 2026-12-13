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
