package com.example.domaassistente

import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.Toast
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var audioHelper: AudioHelper
    private lateinit var audioDeviceCallback: AudioDeviceCallback
    private lateinit var textToSpeech: TextToSpeech
    private lateinit var btnLerMensagem: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnLerMensagem = findViewById(R.id.btnLerMensagem)

        audioHelper = AudioHelper(this)

        val temAltoFalante = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER)
        val temFoneBluetooth = audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)

        if (!temFoneBluetooth) {
            abrirConfiguracoesBluetooth()
        }

        audioDeviceCallback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesAdded(addedDevices)
                if (audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(this@MainActivity, "Fone Bluetooth conectado", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                super.onAudioDevicesRemoved(removedDevices)
                if (!audioHelper.audioOutputAvailable(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)) {
                    Toast.makeText(this@MainActivity, "Fone Bluetooth desconectado", Toast.LENGTH_SHORT).show()
                }
            }
        }

        audioHelper.registerAudioCallback(audioDeviceCallback)

        // Inicializa o TextToSpeech
        textToSpeech = TextToSpeech(this, this)

        btnLerMensagem.setOnClickListener {
            lerMensagem("Você tem uma nova notificação da equipe Doma. Reunião às 15 horas.")
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val resultado = textToSpeech.setLanguage(Locale("pt", "BR"))
            if (resultado == TextToSpeech.LANG_MISSING_DATA || resultado == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Idioma pt-BR não suportado pelo TTS", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Falha ao iniciar o TextToSpeech", Toast.LENGTH_SHORT).show()
        }
    }

    private fun lerMensagem(texto: String) {
        textToSpeech.speak(texto, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    private fun abrirConfiguracoesBluetooth() {
        val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            putExtra("EXTRA_CONNECTION_ONLY", true)
            putExtra("EXTRA_CLOSE_ON_CONNECT", true)
            putExtra("android.bluetooth.devicepicker.extra.FILTER_TYPE", 1)
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        audioHelper.unregisterAudioCallback(audioDeviceCallback)
        super.onDestroy()
    }
}