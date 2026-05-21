package com.example.phonenumberhint

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.phonenumberhint.databinding.ActivityMainBinding
import com.google.android.gms.auth.api.identity.GetPhoneNumberHintIntentRequest
import com.google.android.gms.auth.api.identity.Identity

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "PhoneNumberHint"
    }

    private lateinit var binding: ActivityMainBinding

    private val phoneNumberHintIntentResultLauncher =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            try {
                val phoneNumber = Identity.getSignInClient(this)
                    .getPhoneNumberFromIntent(result.data)
                showPhoneNumber(phoneNumber)
            } catch (e: Exception) {
                Log.e(TAG, "Phone Number Hint result failed", e)
                showError("Unable to retrieve the phone number")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRetry.setOnClickListener { requestPhoneNumberHint() }

        requestPhoneNumberHint()
    }

    private fun requestPhoneNumberHint() {
        binding.tvStatus.text = "Requesting phone number..."
        binding.tvStatus.visibility = View.VISIBLE
        binding.tvPhoneNumber.visibility = View.GONE
        binding.btnRetry.visibility = View.GONE

        val request = GetPhoneNumberHintIntentRequest.builder().build()

        Identity.getSignInClient(this)
            .getPhoneNumberHintIntent(request)
            .addOnSuccessListener { pendingIntent ->
                try {
                    phoneNumberHintIntentResultLauncher.launch(
                        IntentSenderRequest.Builder(pendingIntent).build()
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Launching the PendingIntent failed", e)
                    showError("Failed to launch the request")
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Phone Number Hint failed: ${e.javaClass.simpleName} - ${e.message}", e)
                showError("Error: ${e.message}")
            }
    }

    private fun showPhoneNumber(phoneNumber: String) {
        binding.tvStatus.text = "Phone number retrieved:"
        binding.tvPhoneNumber.text = phoneNumber
        binding.tvPhoneNumber.visibility = View.VISIBLE
        binding.btnRetry.visibility = View.VISIBLE
    }

    private fun showError(message: String) {
        binding.tvStatus.text = message
        binding.tvPhoneNumber.visibility = View.GONE
        binding.btnRetry.visibility = View.VISIBLE
    }
}
