
package com.saathi

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Intent
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.Toast

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import java.util.Locale

class EmergencyActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null
    private var voiceReady by mutableStateOf(false)

    private val warning =
        "Warning. This may be a scam. " +
                "Do not transfer money. " +
                "Do not share your OTP or password. " +
                "Disconnect the suspicious call. " +
                "Contact someone you trust. " +
                "Verify the caller independently."

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(
            "saathi_guardian",
            MODE_PRIVATE
        )

        val autoSpeak = intent.getBooleanExtra(
            "listen", false
        )

        // Initialize voice protection
        tts = TextToSpeech(this) { status ->

            Handler(Looper.getMainLooper()).post {

                if (!isDestroyed &&
                    status == TextToSpeech.SUCCESS
                ) {

                    val languageResult =
                        tts?.setLanguage(Locale.ENGLISH)

                    voiceReady =
                        languageResult != null &&
                                languageResult >= 0

                    tts?.setSpeechRate(0.85f)

                    if (autoSpeak && voiceReady) {
                        speakWarning()
                    }
                }
            }
        }

        setContent {

            var phone by remember {
                mutableStateOf(
                    prefs.getString(
                        "family_phone", ""
                    ).orEmpty()
                )
            }

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF101827)
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .verticalScroll(
                                rememberScrollState()
                            )
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            "SAATHI GUARDIAN",
                            color = Color(0xFF34D399),
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(24.dp))

                        Text(
                            "STOP. VERIFY. STAY SAFE.",
                            color = Color(0xFFF87171),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(16.dp))

                        Text(
                            "Do not transfer money or " +
                                    "share your OTP under pressure.",
                            color = Color.White,
                            fontSize = 20.sp
                        )

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = {
                                speakWarning()
                            },
                            enabled = voiceReady,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                        ) {

                            Text(
                                "Listen to Safety Warning",
                                fontSize = 18.sp
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        Text(
                            "Family Guardian",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                            },
                            label = {
                                Text("Trusted phone number")
                            },
                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType =
                                        KeyboardType.Phone
                                ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors =
                                OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = Color.White,
                                    unfocusedLabelColor = Color.LightGray
                                )
                        )

                        Spacer(Modifier.height(12.dp))

                        Button(
                            onClick = {

                                val number =
                                    phone.replace(" ", "")
                                        .replace("-", "")

                                if (
                                    number.matches(
                                        Regex("\\+?[0-9]{7,15}")
                                    )
                                ) {

                                    prefs.edit()
                                        .putString(
                                            "family_phone",
                                            number
                                        )
                                        .apply()

                                    Toast.makeText(
                                        this@EmergencyActivity,
                                        "Trusted contact saved",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } else {

                                    Toast.makeText(
                                        this@EmergencyActivity,
                                        "Enter a valid phone number",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Save Trusted Contact")
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {

                                val savedNumber =
                                    prefs.getString(
                                        "family_phone", ""
                                    ).orEmpty()

                                if (savedNumber.isNotBlank()) {

                                    dialNumber(savedNumber)

                                } else {

                                    Toast.makeText(
                                        this@EmergencyActivity,
                                        "Save a trusted contact first",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF047857)
                            ),

                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                        ) {

                            Text(
                                "Call My Family",
                                fontSize = 20.sp
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        Button(
                            onClick = {
                                dialNumber("1930")
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626)
                            ),

                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 64.dp)
                        ) {

                            Text(
                                "Financial Fraud Helpline - 1930"
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {

                                startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(
                                            "https://cybercrime.gov.in/"
                                        )
                                    )
                                )
                            },

                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Report Cybercrime")
                        }

                        Spacer(Modifier.height(20.dp))

                        Text(
                            "Your safety comes first.",
                            color = Color.LightGray,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }

    private fun speakWarning() {

        if (voiceReady) {

            tts?.speak(
                warning,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "SAATHI_WARNING"
            )
        }
    }

    private fun dialNumber(number: String) {

        try {

            val intent = Intent(
                Intent.ACTION_DIAL,
                Uri.fromParts("tel", number, null)
            )

            startActivity(intent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Phone dialler unavailable",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onStop() {

        tts?.stop()
        super.onStop()
    }

    override fun onDestroy() {

        tts?.stop()
        tts?.shutdown()

        super.onDestroy()
    }
}
