package com.arbdevai.gemasrush.ui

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
import com.arbdevai.gemasrush.data.Missions
import com.arbdevai.gemasrush.data.ProgressStore
import com.arbdevai.gemasrush.data.RunResult

@Composable
fun GemasApp() {
    val context = LocalContext.current
    val store = remember { ProgressStore(context.applicationContext) }
    var progress by remember { mutableStateOf(store.load()) }
    var playing by remember { mutableStateOf(false) }
    var lastXpGain by remember { mutableStateOf(0) }
    var lastScore by remember { mutableStateOf<Int?>(null) }

    fun update(transform: (com.arbdevai.gemasrush.data.Progress) -> com.arbdevai.gemasrush.data.Progress) {
        progress = transform(progress)
        store.save(progress)
    }

    Scaffold { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            if (playing) {
                GameScreen(
                    startWorld = progress.nextWorld,
                    skinId = progress.selectedSkin,
                    soundOn = progress.soundOn,
                    vibrateOn = progress.vibrateOn,
                    bestScore = progress.bestScore,
                    onFinish = { result: RunResult, replay: Boolean ->
                        val (next, gain) = store.recordRun(progress, result)
                        progress = next
                        lastXpGain = gain
                        lastScore = result.score
                        playing = replay
                    },
                    onExit = { playing = false }
                )
            } else {
                MenuScreen(
                    progress = progress,
                    onPlay = { playing = true },
                    onSelectSkin = { id -> update { cur -> cur.copy(selectedSkin = id) } },
                    onToggleSound = { v -> update { cur -> cur.copy(soundOn = v) } },
                    onToggleVibrate = { v -> update { cur -> cur.copy(vibrateOn = v) } },
                    onClaimMission = { id ->
                        val mission = Missions.all.firstOrNull { it.id == id }
                        if (mission != null && id !in progress.claimedMissions &&
                            progress.missionValue(id) >= mission.target
                        ) {
                            update { cur ->
                                cur.copy(
                                    xp = cur.xp + mission.rewardXp,
                                    claimedMissions = cur.claimedMissions + id
                                )
                            }
                        }
                    },
                    extraPanels = {
                        ExtraPanels(
                            progress = progress,
                            lastScore = lastScore,
                            lastXpGain = lastXpGain,
                            onImportProgress = { imported ->
                                progress = imported
                                store.save(imported)
                            }
                        )
                    }
                )
            }
        }
    }
}
