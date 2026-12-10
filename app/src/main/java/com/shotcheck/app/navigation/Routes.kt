package com.shotcheck.app.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP = "otp?email={email}"
    const val RECOVER = "recover"
    const val TERMS = "terms"
    const val HOME = "home"
    const val PRODUCTS = "products"
    const val PRODUCT_NEW = "product_new"
    const val PRODUCT_EDIT = "product_edit?productoId={productoId}"
    const val PRODUCT_IMAGE_VIEW = "product_image_view?url={url}&name={name}"
    const val EVENT_FORM = "event_form?eventoId={eventoId}"
    const val TOMAS = "tomas/{eventoId}"
    const val EQUIPO = "equipo/{eventoId}"
    const val LOGISTICA = "logistica/{eventoId}"

    fun otp(email: String) = "otp?email=$email"
    fun eventForm(id: Long? = null) = if (id == null) "event_form" else "event_form?eventoId=$id"
    fun tomas(id: Long) = "tomas/$id"
    fun equipo(id: Long) = "equipo/$id"
    fun logistica(id: Long) = "logistica/$id"
    fun productEdit(id: Long) = "product_edit?productoId=$id"
    fun productImageView(url: String, name: String) =
        "product_image_view?url=${android.net.Uri.encode(url)}&name=${android.net.Uri.encode(name)}"
}
