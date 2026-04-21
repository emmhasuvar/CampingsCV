package com.example.campingscv

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CampingsInternet(

    @Json(name = "_id") val campID: Int,

    @Json(name = "Signatura") val signatura: String = "",
    @Json(name = "Cod.Estado") val codEstado: String = "",
    @Json(name = "Estado") val estado: String = "",

    @Json(name = "Cod. Categoria") val codCategoria: String = "",
    @Json(name = "Categoria") val categoria: String? = "",

    @Json(name = "Nombre") val nombre: String = "",

    @Json(name = "Cod. Provincia") val codProvincia: Int,
    @Json(name = "Provincia") val provincia: String = "",

    @Json(name = "Cod. Municipio") val codMunicipio: Int,
    @Json(name = "Municipio") val municipio: String = "",

    @Json(name = "CP") val cp: Int,

    @Json(name = "Direccion") val direccion: String = "",

    @Json(name = "Cod. Tipo Via") val codTipoVia: String? = "",
    @Json(name = "Tipo via") val tipoVia: String? = "",

    @Json(name = "Via") val via: String = "",
    @Json(name = "Numero") val numero: String? = "",

    @Json(name = "Email") val email: String?,
    @Json(name = "Web") val web: String?,

    @Json(name = "Cod. Modalidad") val codModalidad: String,
    @Json(name = "Modalidad") val modalidad: String,

    @Json(name = "Num. Parcelas") val numParcelas: Int,

    @Json(name = "Plazas Parcela") val plazasParcela: String?,
    @Json(name = "Num. Bungalows") val numBungalows: String?,
    @Json(name = "Plaza Bungalows") val plazasBungalows: String?,

    @Json(name = "Sup. Libre Acampada") val supLibreAcampada: String?,
    @Json(name = "Plazas Libre Acampada") val plazasLibreAcampada: String?,

    @Json(name = "Plazas") val plazas: Int,

    @Json(name = "Fecha Alta") val fechaAlta: String,
    @Json(name = "Fecha Baja") val fechaBaja: String?,

    @Json(name = "Periodo") val periodo: String?,
    @Json(name = "Dias Periodo") val diasPeriodo: String?
)