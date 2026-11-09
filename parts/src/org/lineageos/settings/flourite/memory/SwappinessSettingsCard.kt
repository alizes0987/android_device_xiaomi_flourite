/* SPDX-License-Identifier: Apache-2.0 */
package org.lineageos.settings.flourite.memory

import android.os.SystemProperties
import android.os.UserHandle
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.lineageos.settings.flourite.R
import org.lineageos.settings.flourite.ui.*
import java.io.File

internal object SwappinessSettingsSession {
    private const val REQUEST = "sys.flouriteparts.swappiness"
    private const val PERSIST = "persist.sys.flouriteparts.swappiness"
    const val MIN = 0
    const val MAX = 200

    val control = SwappinessSettingsManager(object : SwappinessSettingsIo {
        override fun readCurrent() = runCatching {
            File("/proc/sys/vm/swappiness").readText().trim().toInt()
        }.getOrNull()
        override fun readSaved() = SystemProperties.get(PERSIST, "").toIntOrNull()
        override fun request(value: Int) {
            if (UserHandle.myUserId() != UserHandle.USER_SYSTEM) return
            SystemProperties.set(REQUEST, value.toString())
        }
        override fun save(value: Int) {
            if (UserHandle.myUserId() != UserHandle.USER_SYSTEM) return
            SystemProperties.set(PERSIST, value.toString())
        }
        override fun supported() = UserHandle.myUserId() == UserHandle.USER_SYSTEM
    })
}

internal interface SwappinessSettingsIo {
    fun readCurrent(): Int?
    fun readSaved(): Int?
    fun request(value: Int)
    fun save(value: Int)
    fun supported(): Boolean
}

internal class SwappinessSettingsManager(private val io: SwappinessSettingsIo) {
    fun current() = io.readCurrent()
    fun saved() = io.readSaved()
    fun available() = io.supported()
    @Synchronized fun apply(value: Int): Boolean {
        if (!available()) return false
        val v = value.coerceIn(SwappinessSettingsSession.MIN, SwappinessSettingsSession.MAX)
        io.request(v)
        io.save(v)
        var confirmed = false
        repeat(26) { attempt ->
            if (io.readCurrent() == v) {
                confirmed = true
                return@repeat
            }
            if (attempt < 25) {
                try { Thread.sleep(40) } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return false
                }
            }
        }
        return confirmed
    }
}

@Composable
internal fun SwappinessSettingsCard(resumed: Boolean) {
    val context = LocalContext.current
    val control = SwappinessSettingsSession.control
    val scope = rememberCoroutineScope()
    var value by remember { mutableStateOf<Int?>(null) }
    var available by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var applied by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(resumed, busy) {
        if (!resumed || busy) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            value = control.current() ?: control.saved() ?: 60
            available = control.available()
        }
    }

    PartsPreferenceGroup(title = stringResource(R.string.swappiness_title)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            color = MaterialTheme.colorScheme.surfaceBright,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.swappiness_current, value ?: 0),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Slider(
                    value = (value ?: 60).toFloat(),
                    onValueChange = { value = it.toInt() },
                    onValueChangeFinished = {
                        val target = value
                        if (target != null) {
                            busy = true
                            scope.launch {
                                val result = withContext(Dispatchers.IO) { control.apply(target) }
                                failed = !result
                                if (result) {
                                    applied = target
                                    delay(300)
                                    withContext(Dispatchers.IO) { value = control.current() ?: target }
                                }
                                busy = false
                            }
                        }
                    },
                    valueRange = SwappinessSettingsSession.MIN.toFloat()..SwappinessSettingsSession.MAX.toFloat(),
                    enabled = resumed && available && !busy,
                )
                Text(
                    text = stringResource(R.string.swappiness_range),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    PartsInfoCard(body = stringResource(when {
        failed -> R.string.swappiness_failed
        !available -> R.string.swappiness_unavailable
        applied != null && applied != value -> R.string.swappiness_pending
        else -> R.string.swappiness_info
    }))
}
