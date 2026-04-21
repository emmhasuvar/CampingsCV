package com.example.campingscv

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "camps")
data class Camps(

    @PrimaryKey val campID: Int,

    val signatura: String,
    val codEstado: String,
    val estado: String,

    val codCategoria: String,
    val categoria: String,

    val nombre: String,

    val codProvincia: Int,
    val provincia: String,

    val codMunicipio: Int,
    val municipio: String,

    val cp: Int,

    val direccion: String,

    val codTipoVia: String,
    val tipoVia: String,

    val via: String,
    val numero: String,

    val email: String,
    val web: String,

    val codModalidad: String,
    val modalidad: String,

    val numParcelas: Int,

    // These are strings in the API → must be strings in Room
    val plazasParcela: String,
    val numBungalows: String,
    val plazasBungalows: String,

    val supLibreAcampada: String,
    val plazasLibreAcampada: String,

    val plazas: Int,

    val fechaAlta: String,
    val fechaBaja: String,

    val periodo: String,
    val diasPeriodo: String,

    // For favorites
    val favorite: Int = 0
)
