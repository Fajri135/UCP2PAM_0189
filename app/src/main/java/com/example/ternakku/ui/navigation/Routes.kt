package com.example.ternakku.ui.navigation

object Routes {
    const val ARG_ID = "id"

    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"

    fun detail(id: Int) = "detail/$id"

    /** id null = mode tambah, id terisi = mode edit */
    fun form(id: Int? = null) = if (id == null) "form" else "form?id=$id"
}
