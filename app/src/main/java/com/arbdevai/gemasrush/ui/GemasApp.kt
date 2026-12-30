package com.arbdevai.gemasrush.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.arbdevai.gemasrush.data.Daily
import com.arbdevai.gemasrush.data.Economy
import com.arbdevai.gemasrush.data.Progress
import com.arbdevai.gemasrush.data.ProgressStore
import com.arbdevai.gemasrush.data.Rewards
import com.arbdevai.gemasrush.data.RunResult

@Composable
fun GemasApp() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context.applicationContext) }
    var progress by remember { mutableStateOf(store.load()) }
    var playing by remember { mutableStateOf(false) }
    var tab by remember { mutableStateOf(GemasTab.HOME) }
    var lastXpGain by remember { mutableStateOf(0) }
    var lastScore by remember { mutableStateOf<Int?>(null) }

    fun update(transform: (Progress) -> Progress) {
        progress = transform(progress)
        store.save(progress)
    }

    fun claim(result: Pair<Progress, Int>?): Boolean {
        if (result == null) return false
        progress = result.first
        store.save(progress)
        return true
    }

    BackHandler(enabled = !playing && tab != GemasTab.HOME) { tab = GemasTab.HOME }

    Scaffold(
        bottomBar = {
            if (!playing) GemasBottomNav(tab) { tab = it }
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            if (playing) {
                GameScreen(
                    progress = progress,
                    previewRun = { result -> store.previewRun(progress, result) },
                    startWorld = progress.selectedWorld,
                    skinId = progress.selectedSkin,
                    soundOn = progress.soundOn,
                    vibrateOn = progress.vibrateOn,
                    reducedMotion = progress.reducedMotion,
                    bestScore = progress.bestScore,
                    onFinish = { result: RunResult, replay: Boolean ->
                        val reward = store.recordRun(progress, result)
                        progress = reward.progress
                        lastXpGain = reward.xpGain
                        lastScore = result.score
                        playing = replay
                        if (!replay) tab = GemasTab.HOME
                    },
                    onExit = {
                        playing = false
                        tab = GemasTab.HOME
                    }
                )
            } else {
                when (tab) {
                    GemasTab.HOME -> MenuScreen(
                        progress = progress,
                        onPlay = { playing = true },
                        onSelectWorld = { index ->
                            update { it.copy(selectedWorld = index, nextWorld = index) }
                        },
                        onOpenTab = { tab = it },
                        extraPanels = {
                            ExtraPanels(
                                progress = progress,
                                lastScore = lastScore,
                                lastXpGain = lastXpGain,
                                onToggleSound = { value -> update { it.copy(soundOn = value) } },
                                onToggleVibrate = { value -> update { it.copy(vibrateOn = value) } },
                                onToggleReducedMotion = { value -> update { it.copy(reducedMotion = value) } },
                                onImportProgress = { imported ->
                                    progress = imported
                                    store.save(imported)
                                }
                            )
                        }
                    )
                    GemasTab.MISSIONS -> MissionsScreen(
                        progress = progress,
                        onClaimDailyGift = { claim(Rewards.claimDailyGift(progress, Daily.today())) },
                        onClaimDailyMission = { id ->
                            claim(Rewards.claimDailyMission(progress, Daily.today(), id))
                        },
                        onClaimLifetimeMission = { id -> claim(Rewards.claimLifetimeMission(progress, id)) },
                        onClaimSticker = { id -> claim(Rewards.claimSticker(progress, id)) }
                    )
                    GemasTab.CHARACTERS -> CharactersScreen(
                        progress = progress,
                        onSelectWorld = { index ->
                            update { cur ->
                                cur.copy(
                                    selectedWorld = index, nextWorld = index,
                                    selectedCharacter = "basic"
                                )
                            }
                        },
                        onSelectSkin = { id -> update { it.copy(selectedSkin = id) } },
                        onBuyCharacter = { id -> claim(Economy.buyCharacter(progress, id)) },
                        onSelectCharacter = { id ->
                            val def = Economy.premiumCharacters.firstOrNull { it.id == id }
                            if (def != null && id in progress.ownedCharacters) {
                                update { cur ->
                                    cur.copy(
                                        selectedCharacter = id,
                                        selectedWorld = def.worldIndex,
                                        nextWorld = def.worldIndex
                                    )
                                }
                            }
                        },
                        onBuyUpgrade = { id -> claim(Economy.buyUpgrade(progress, id)) },
                        onPlay = { playing = true }
                    )
                    GemasTab.REWARDS -> RewardsScreen(
                        progress = progress,
                        onClaimDailyGift = { claim(Rewards.claimDailyGift(progress, Daily.today())) },
                        onClaimSticker = { id -> claim(Rewards.claimSticker(progress, id)) }
                    )
                }
            }
        }
    }
}
