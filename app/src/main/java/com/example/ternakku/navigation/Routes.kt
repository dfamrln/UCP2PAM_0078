package com.example.ternakku.navigation

/** Nama rute untuk Navigation Compose. */
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HEWAN_LIST = "hewan_list"

    const val ARG_HEWAN_ID = "hewanId"
    const val HEWAN_DETAIL = "hewan_detail/{$ARG_HEWAN_ID}"

    fun hewanDetail(id: Int) = "hewan_detail/$id"

    /** Argumen id opsional: tanpa id berarti tambah, dengan id berarti edit. */
    const val HEWAN_FORM = "hewan_form?$ARG_HEWAN_ID={$ARG_HEWAN_ID}"

    fun hewanForm(id: Int? = null) =
        if (id == null) "hewan_form" else "hewan_form?$ARG_HEWAN_ID=$id"
}
