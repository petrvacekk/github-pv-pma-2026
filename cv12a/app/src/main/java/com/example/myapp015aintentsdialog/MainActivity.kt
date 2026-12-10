package com.example.myapp015aintentsdialog

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp015aintentsdialog.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnOpenWeb.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.open_browser_title)
                .setMessage(R.string.confirm_leave_app)
                .setPositiveButton(R.string.yes) { _, _ ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"))
                    launchIntent(intent)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        binding.btnDial.setOnClickListener {
            val contacts = resources.getStringArray(R.array.contact_names)
            val numbers = resources.getStringArray(R.array.contact_numbers)

            AlertDialog.Builder(this)
                .setTitle(R.string.choose_contact)
                .setItems(contacts) { _, which ->
                    // ACTION_DIAL otevře číselník s předvyplněným číslem.
                    val phoneUri = Uri.fromParts("tel", numbers[which], null)
                    launchIntent(Intent(Intent.ACTION_DIAL, phoneUri))
                }
                .setNegativeButton(R.string.close, null)
                .show()
        }

        binding.btnShare.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()

            if (message.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.empty_message_title)
                    .setMessage(R.string.empty_message)
                    .setPositiveButton(android.R.string.ok, null)
                    .show()
                return@setOnClickListener
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            val chooser = Intent.createChooser(sendIntent, getString(R.string.share_chooser_title))
            launchIntent(chooser)
        }

        binding.btnOpenMap.setOnClickListener {
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Praha"))
            launchIntent(mapIntent)
        }

        binding.btnEmail.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:nekdo@example.com")
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject))
            }
            launchIntent(emailIntent)
        }
    }

    private fun launchIntent(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            AlertDialog.Builder(this)
                .setMessage(R.string.no_app_available)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }
}
