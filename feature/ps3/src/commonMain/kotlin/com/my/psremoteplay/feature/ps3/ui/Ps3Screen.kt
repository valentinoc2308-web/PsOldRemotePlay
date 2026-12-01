package com.my.psremoteplay.feature.ps3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.my.psremoteplay.core.streaming.ConnectionStatus
import com.my.psremoteplay.core.ui.components.LogPanel
import com.my.psremoteplay.core.ui.components.VideoSurface
import com.my.psremoteplay.feature.ps3.presentation.Ps3Intent
import com.my.psremoteplay.feature.ps3.presentation.Ps3State

private val RemoteNight = Color(0xFF080D18)
private val RemotePanel = Color(0xFF111A2B)
private val RemoteAccent = Color(0xFF42A5F5)
private val RemoteMuted = Color(0xFF9EACC2)

@Composable
fun Ps3Screen(
    state: Ps3State,
    onIntent: (Ps3Intent) -> Unit,
    currentFrame: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = RemoteAccent,
            secondary = Color(0xFF8BC8FF),
            background = RemoteNight,
            surface = RemotePanel,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = modifier.fillMaxSize(), color = RemoteNight) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(listOf(Color(0xFF14233A), RemoteNight, Color(0xFF060912)))
                )
            ) {
                val wide = maxWidth >= 850.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            RemoteHeader(state)
                            Spacer(Modifier.height(12.dp))
                            Ps3ControlPanel(
                                state = state,
                                onIntent = onIntent,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                                    .background(RemotePanel, RoundedCornerShape(20.dp)).padding(14.dp)
                            )
                        }
                        Column(Modifier.weight(2f).fillMaxHeight()) {
                            VideoSurface(
                                title = "PS3 REMOTE PLAY",
                                statusText = state.statusText,
                                packetCount = state.videoPacketCount,
                                currentFrame = currentFrame,
                                idleContent = { RemoteIdle(state.statusText) },
                                modifier = Modifier.weight(0.64f).fillMaxWidth()
                                    .background(Color(0xFF050912), RoundedCornerShape(20.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            LogPanel(
                                logs = state.logs,
                                onCopy = { onIntent(Ps3Intent.CopyLogs) },
                                onClear = { onIntent(Ps3Intent.ClearLogs) },
                                modifier = Modifier.weight(0.36f).fillMaxWidth()
                                    .background(RemotePanel, RoundedCornerShape(20.dp))
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        RemoteHeader(state)
                        Spacer(Modifier.height(12.dp))
                        VideoSurface(
                            title = "PS3 REMOTE PLAY",
                            statusText = state.statusText,
                            packetCount = state.videoPacketCount,
                            currentFrame = currentFrame,
                            idleContent = { RemoteIdle(state.statusText) },
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                                .background(Color(0xFF050912), RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Ps3ControlPanel(
                            state = state,
                            onIntent = onIntent,
                            modifier = Modifier.fillMaxWidth()
                                .background(RemotePanel, RoundedCornerShape(20.dp)).padding(14.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        LogPanel(
                            logs = state.logs,
                            onCopy = { onIntent(Ps3Intent.CopyLogs) },
                            onClear = { onIntent(Ps3Intent.ClearLogs) },
                            modifier = Modifier.fillMaxWidth().height(210.dp)
                                .background(RemotePanel, RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RemoteHeader(state: Ps3State) {
    val connected = state.connectionStatus == ConnectionStatus.Connected ||
        state.connectionStatus == ConnectionStatus.Streaming
    Row(
        modifier = Modifier.fillMaxWidth().background(RemotePanel, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("PLAYSTATION 3", color = RemoteMuted, fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Remote Play", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            Text(state.ps3Nickname.ifBlank { "Consola sin conectar" }, color = RemoteMuted, fontSize = 12.sp)
        }
        Surface(
            color = if (connected) Color(0xFF123D32) else Color(0xFF263247),
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(7.dp).background(
                    if (connected) Color(0xFF43D9A3) else Color(0xFFFFC56B), RoundedCornerShape(50)
                ))
                Spacer(Modifier.width(7.dp))
                Text(if (connected) "CONECTADA" else "EN ESPERA",
                    fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun RemoteIdle(statusText: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("PS3", color = RemoteAccent, fontSize = 36.sp, fontWeight = FontWeight.Black, letterSpacing = 5.sp)
        Spacer(Modifier.height(8.dp))
        Text("La pantalla de tu consola aparecerá aquí", color = RemoteMuted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Text(statusText, color = Color(0xFF8BC8FF), fontSize = 11.sp)
    }
}
