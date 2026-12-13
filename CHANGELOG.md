# 25-Day Challenge Log

Each day has one commit and one tag (`day-NN`) marking the project state at the end of that day.

## Day 01 — 2026-12-06

- Starting point: `day-00` (baseline before the challenge).
- Git set up for the project; `.gitignore` extended for Kotlin cache and signing/Firebase files.
- Progress for today: _to be filled in_

## Day 02 — 2026-12-13

- Starting point: `day-01` (end of Day 01).
- Ask screen now streams the reply as it is generated (`generateContentStream`) instead of waiting for the full response.
- Added a Stop button to cancel a streaming reply; the text received so far is kept.
- Shows timing stats under the reply: TTFT (time to first token) and total time.
- Prompt token count now runs in parallel with the stream so it doesn't delay the first token.
- App name changed to "Gemini Chat".
