# 25-Day Challenge Log

Each day has one commit and one tag (`day-NN`) marking the project state at the end of that day.

## Day 01 — 2026-12-06

- Starting point: the Gemini Learning app as it was before this log began (Day 1 is the first day of the challenge).
- Git set up for the project; `.gitignore` extended for Kotlin cache and signing/Firebase files.
- Learned to set up Firebase AI Logic in the app: Firebase project and `google-services.json`, the Firebase BoM plus the `firebase-ai` dependency, and a shared Gemini model created through `Firebase.ai`.
- App Check added (debug provider for development, Play Integrity for release).

### What I learned

- One commit plus one tag per day (`day-NN`) makes each day's work easy to diff: `git diff day-01 day-02`.
- **Firebase AI Logic** lets the app call Gemini through the Firebase SDK, so no Gemini API key ships inside the app.
- **Setup steps:** create/link a Firebase project, add `google-services.json` to `app/`, apply the Google Services plugin, and add the Firebase BoM so library versions stay in sync.
- **Model creation:** `Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(name)`, created once (lazy) and shared by the screens.
- **`google-services.json` stays out of git** (it is in `.gitignore`), along with signing files.
- **App Check** protects the backend from abuse: the debug provider for local builds, Play Integrity for release builds.

## Day 02 — 2026-12-13

- Starting point: `day-01` (end of Day 01).
- Ask screen now streams the reply as it is generated (`generateContentStream`) instead of waiting for the full response.
- Added a Stop button to cancel a streaming reply; the text received so far is kept.
- Shows timing stats under the reply: TTFT (time to first token) and total time.
- Prompt token count now runs in parallel with the stream so it doesn't delay the first token.
- App name changed to "Gemini Chat".

### What I learned

- **Streaming vs. one-shot:** `generateContentStream` returns a `Flow` of chunks; collecting it and appending each chunk's text to the UI state makes the reply appear as it is generated instead of after the full wait.
- **TTFT vs. total time:** time to first token is what the user feels as "responsive"; total time is how long the whole answer takes. Measure both with a monotonic clock (`TimeSource.Monotonic.markNow()` / `elapsedNow()`), not wall-clock time.
- **Cancelling coroutines:** keep the `Job` from `launch` and call `cancel()` to stop a stream. The cancel surfaces as a `CancellationException` inside the coroutine; update state there, then rethrow it (don't swallow it) so cancellation still propagates.
- **Order of catch blocks:** catch `CancellationException` before the generic `Exception`, otherwise a user pressing Stop looks like an error.
- **Parallel work with `async`:** the token count runs alongside the stream so it doesn't delay the first token; `await()` it before marking the request finished.
- **Immutable UI state:** every change goes through `_uiState.update { it.copy(...) }`, and the UI derives what to show (loading spinner vs. partial reply vs. error) purely from that state.

