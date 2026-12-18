package com.example.watertracker

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvProfileInfo = findViewById<TextView>(R.id.tvProfileInfo)
        val btnBackProfile = findViewById<Button>(R.id.btnBackProfile)
        val btnExit = findViewById<Button>(R.id.btnExit)

        val firstName = intent.getStringExtra("firstName") ?: "—"
        val lastName = intent.getStringExtra("lastName") ?: "—"
        val gender = intent.getStringExtra("gender") ?: "—"
        val age = intent.getIntExtra("age", 0)
        val height = intent.getIntExtra("height", 0)
        val weight = intent.getDoubleExtra("weight", 0.0)
        val norm = intent.getIntExtra("norm", 0)
        val current = intent.getIntExtra("current", 0)

        val genderText = if (gender == "male") "Мужской" else "Женский"

        tvProfileInfo.text =
            "Имя: $firstName\n" +
                    "Фамилия: $lastName\n" +
                    "Пол: $genderText\n" +
                    "Возраст: $age лет\n" +
                    "Рост: $height см\n" +
                    "Вес: $weight кг\n" +
                    "Дневная норма воды: $norm мл\n" +
                    "Выпито на данный момент: $current мл"

        // «Назад» — просто закрываем экран профиля и возвращаемся к трекеру
        btnBackProfile.setOnClickListener {
            finish()
        }

        // «Выйти» — сброс на шаг 1 (первый экран)
        btnExit.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            startActivity(intent)
            finish()
        }
    }
}