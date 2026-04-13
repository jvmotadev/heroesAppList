package com.example.heroeslist

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val hero = intent.getSerializableExtra("hero") as Hero

        val heroImage = findViewById<ImageView>(R.id.detailHeroImage)
        val heroName = findViewById<TextView>(R.id.detailHeroName)
        val heroCompany = findViewById<TextView>(R.id.detailHeroCompany)
        val heroPowers = findViewById<TextView>(R.id.detailHeroPowers)

        heroImage.setImageResource(hero.heroImage)
        heroName.text = hero.heroName
        heroCompany.text = hero.heroCompany
        heroPowers.text = hero.heroPowers.joinToString("\n") { "- $it" }
    }
}
