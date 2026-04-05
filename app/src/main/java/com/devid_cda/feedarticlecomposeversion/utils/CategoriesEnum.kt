package com.devid_cda.feedarticlecomposeversion.utils

import com.devid_cda.feedarticlecomposeversion.R

enum class CategoriesEnum(val id: Int, val bgColor: Int, val catName: String) {


    SPORT(1, R.color.bg_sport, "Sport"),
    MANGA(2, R.color.bg_manga, "Manga"),
    DIVERS(3, R.color.bg_divers, "Divers");

    companion object {
        fun catId(id: Int): CategoriesEnum {
            return entries.firstOrNull() { it.id == id } ?: DIVERS
        }
    }
}