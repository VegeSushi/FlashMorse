package online.sushiware.flashmorse

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {
    val morseCodeMap = mapOf(
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..",
        '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-", '5' to ".....",
        '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.", '0' to "-----",
        ' ' to "/"
    )

    fun stringToMorse(text: String): String {
        return text.uppercase().map { char ->
            morseCodeMap[char] ?: "?"
        }.joinToString(" ")
    }

    private var cameraManager: CameraManager? = null
    private var cameraId: String? = null
    private var flashJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cameraId = cameraManager?.cameraIdList?.firstOrNull {
            cameraManager?.getCameraCharacteristics(it)
                ?.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }

    fun onFlashButtonClick(view: android.view.View) {
        val messageInput = findViewById<EditText>(R.id.messageInput)
        val message = messageInput.text.toString()
        val morse = stringToMorse(message)
        startFlashing(morse)
    }

    private fun setFlashlight(state: Boolean) {
        try {
            cameraId?.let { cameraManager?.setTorchMode(it, state) }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    private fun startFlashing(morse: String) {
        flashJob?.cancel()
        val unit = 200L

        flashJob = CoroutineScope(Dispatchers.Main).launch {
            for (symbol in morse) {
                when (symbol) {
                    '.' -> flashUnit(unit)
                    '-' -> flashUnit(3 * unit)
                    ' ' -> delay(3 * unit)
                    '/' -> delay(7 * unit)
                }
            }
        }
    }

    private suspend fun flashUnit(duration: Long) {
        setFlashlight(true)
        delay(duration)
        setFlashlight(false)
        delay(200L)
    }
}