package com.example.emptyandroidproject

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.emptyandroidproject.ui.ask.AskScreen
import com.example.emptyandroidproject.ui.interview.MockInterviewScreen
import com.example.emptyandroidproject.ui.main.MainScreen
import com.example.emptyandroidproject.ui.roast.RoastScreen
import com.example.emptyandroidproject.ui.sampling.SamplingScreen

@Composable
fun MainNavigation() {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    // Each entry gets its own ViewModels, so opening Ask again starts fresh.
    entryDecorators = listOf(
      rememberSaveableStateHolderNavEntryDecorator(),
      rememberViewModelStoreNavEntryDecorator(),
    ),
    entryProvider =
      entryProvider {
        entry<Main> {
          MainScreen(
            onAsk = { prompt -> backStack.add(Ask(prompt)) },
            onOpenSampling = { backStack.add(Sampling) },
            onOpenRoast = { backStack.add(Roast) },
            onOpenInterview = { backStack.add(MockInterview) },
          )
        }
        entry<Ask> { key ->
          AskScreen(initialPrompt = key.prompt, onBack = { backStack.removeLastOrNull() })
        }
        entry<Sampling> {
          SamplingScreen(onBack = { backStack.removeLastOrNull() })
        }
        entry<Roast> {
          RoastScreen(onBack = { backStack.removeLastOrNull() })
        }
        entry<MockInterview> {
          MockInterviewScreen(onBack = { backStack.removeLastOrNull() })
        }
      },
  )
}
