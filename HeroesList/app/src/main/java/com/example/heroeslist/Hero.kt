package com.example.heroeslist

import java.io.Serializable

class Hero(
    val heroImage: Int,
    val heroName: String,
    val heroCompany: String,
    val heroPowers: List<String>
) : Serializable
