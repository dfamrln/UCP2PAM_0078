package com.example.ternakku.navigation

/** Nama rute untuk Navigation Compose. */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"

    const val ARG_HEWAN_ID = "hewanId"
    const val HEWAN_DETAIL = "hewan_detail/{$ARG_HEWAN_ID}"

    fun hewanDetail(id: Int) = "hewan_detail/$id"
}
