package com.shotcheck.app.domain.model

object Roles {
    const val ADMIN = "ADMIN"
    const val AYUDANTE = "AYUDANTE"
}

object EstadoEvento {
    const val PENDIENTE = "PENDIENTE"
    const val EN_CURSO = "EN_CURSO"
}

data class Sesion(val usuario: String, val correo: String, val rol: String) {
    val puedeEditar: Boolean get() = rol == Roles.ADMIN
}

sealed interface EstadoEquipo {
    data object Listo : EstadoEquipo
    data class Parcial(val listos: Int, val total: Int) : EstadoEquipo
    data object Incompleto : EstadoEquipo
}

data class Evento(
    val id: Long = 0,
    val nombre: String,
    val cliente: String,
    val telefono: String,
    val ubicacion: String,
    val productoId: Long,
    val productoTitulo: String,
    val fechaMillis: Long,
    val horaMinutos: Int,
    val notas: String,
    val estado: String = EstadoEvento.PENDIENTE,
    val equipoTotal: Int = 0,
    val equipoListos: Int = 0
) {
    val estadoEquipo: EstadoEquipo
        get() = when {
            equipoTotal > 0 && equipoListos == equipoTotal -> EstadoEquipo.Listo
            equipoTotal > 0 && equipoListos > 0 -> EstadoEquipo.Parcial(equipoListos, equipoTotal)
            else -> EstadoEquipo.Incompleto
        }
}

data class Toma(
    val id: Long,
    val eventoId: Long,
    val texto: String,
    val hecha: Boolean,
)

data class Equipo(
    val id: Long,
    val nombre: String,
    val imageUrl: String? = null,
    val groupName: String? = null,
)

data class EquipoEvento(
    val equipoId: Long,
    val nombre: String,
    val listo: Boolean,
)

data class Producto(
    val id: Long,
    val titulo: String,
    val precio: Int,
    val equipos: List<Equipo> = emptyList(),
    val imageUrl: String? = null,
)
