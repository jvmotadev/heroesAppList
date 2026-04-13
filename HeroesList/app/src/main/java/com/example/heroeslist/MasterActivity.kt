package com.example.heroeslist

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MasterActivity : AppCompatActivity() {

    private lateinit var recyclerViewHeroes: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_master)

        recyclerViewHeroes = findViewById(R.id.heroesRV)
        recyclerViewHeroes.adapter = HeroesAdapter(heroes = this.createHeroes(), context = this, click = {
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("hero", it)
            startActivity(intent)
        })
        recyclerViewHeroes.layoutManager = LinearLayoutManager(this)
        recyclerViewHeroes.setHasFixedSize(true)
        recyclerViewHeroes.addItemDecoration(
            DividerItemDecoration(
                this,
                LinearLayoutManager.VERTICAL
            )
        )
    }

    private fun createHeroes(): List<Hero> {
        return listOf(
            Hero(heroImage = R.drawable.batman, heroName = "Batman", heroCompany = "DC Comics",
                heroPowers = listOf("Inteligencia", "Artes Marciais", "Tecnologia", "Furtividade")),
            Hero(heroImage = R.drawable.hulk, heroName = "Hulk", heroCompany = "Marvel Entertainment",
                heroPowers = listOf("Super Forca", "Resistencia", "Regeneracao", "Salto Poderoso")),
            Hero(heroImage = R.drawable.flash, heroName = "Flash", heroCompany = "DC Comics",
                heroPowers = listOf("Super Velocidade", "Viagem no Tempo", "Reflexos Sobre-humanos")),
            Hero(heroImage = R.drawable.drstrange, heroName = "Dr. Strange", heroCompany = "Marvel Entertainment",
                heroPowers = listOf("Magia", "Teletransporte", "Manipulacao do Tempo", "Projecao Astral")),
            Hero(heroImage = R.drawable.superman, heroName = "Superman", heroCompany = "DC Comics",
                heroPowers = listOf("Super Forca", "Voo", "Visao de Calor", "Super Velocidade", "Invulnerabilidade")),
            Hero(heroImage = R.drawable.ironman, heroName = "Iron Man", heroCompany = "Marvel Entertainment",
                heroPowers = listOf("Armadura Tecnologica", "Voo", "Repulsores", "Inteligencia Genial"))
        )
    }
}
