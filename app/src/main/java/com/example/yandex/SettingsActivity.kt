package com.example.yandex

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Кнопка "Назад"
        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }

        // Кнопка "Поделиться приложением"
        findViewById<LinearLayout>(R.id.shareAppButton).setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Попробуйте классное приложение для плейлистов!")
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app)))
        }

        // Кнопка "Написать в поддержку"
        findViewById<LinearLayout>(R.id.writeToSupportButton).setOnClickListener {
            val email = getString(R.string.email_address)
            val subject = getString(R.string.email_subject)
            val body = getString(R.string.email_body)

            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
            }
            startActivity(Intent.createChooser(intent, getString(R.string.write_to_support)))
        }

        // Кнопка "Пользовательское соглашение"
        findViewById<LinearLayout>(R.id.userAgreementButton).setOnClickListener {
            val url = getString(R.string.offer_url)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(Intent.createChooser(intent, getString(R.string.user_agreement)))
        }
    }
}