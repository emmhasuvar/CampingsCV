package com.example.campingscv


class CampsRepository(
    private val dao: CampsDao
) {

    suspend fun refreshData() {
        try {
            val response = API.retrofitService.allData(
                "2ddaf823-5da4-4459-aa57-5bfe9f9eb474",
                limit = 5000
            )

            val camps = response.result.records

            dao.insertAll(camps.map { it.toEntity() })

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

fun CampingsInternet.toEntity(): Camps {
    return Camps(
        campID = campID,
        signatura = signatura ?: "",
        codEstado = codEstado ?: "",
        estado = estado ?: "",
        codCategoria = codCategoria ?: "",
        categoria = categoria ?: "",
        nombre = nombre ?: "",
        codProvincia = codProvincia,
        provincia = provincia ?: "",
        codMunicipio = codMunicipio,
        municipio = municipio ?: "",
        cp = cp,
        direccion = direccion ?: "",
        codTipoVia = codTipoVia ?: "",
        tipoVia = tipoVia ?: "",
        via = via ?: "",
        numero = numero ?: "",
        email = email ?: "",
        web = web ?: "",
        codModalidad = codModalidad,
        modalidad = modalidad,
        numParcelas = numParcelas,
        plazasParcela = plazasParcela ?: "",
        numBungalows = numBungalows ?: "",
        plazasBungalows = plazasBungalows ?: "",
        supLibreAcampada = supLibreAcampada ?: "",
        plazasLibreAcampada = plazasLibreAcampada ?: "",
        plazas = plazas,
        fechaAlta = fechaAlta,
        fechaBaja = fechaBaja ?: "",
        periodo = periodo ?: "",
        diasPeriodo = diasPeriodo ?: ""
    )
}