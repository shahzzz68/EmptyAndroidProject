package com.example.emptyandroidproject

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

/** The Ask screen; [prompt] pre-fills the prompt field (from a Home starter card). */
@Serializable data class Ask(val prompt: String = "") : NavKey
