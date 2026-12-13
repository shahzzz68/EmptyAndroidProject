package com.example.emptyandroidproject

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

/** The Ask screen; [prompt] pre-fills the prompt field (from a Home starter card). */
@Serializable data class Ask(val prompt: String = "") : NavKey

/** Offline playground for temperature, Top-K and Top-P. */
@Serializable data object Sampling : NavKey

/** Paste code, get a roast card you can share. */
@Serializable data object Roast : NavKey

/** Practice interview with fake questions, a token meter and a scorecard. */
@Serializable data object MockInterview : NavKey
