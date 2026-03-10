package com.example.campingscv

import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.serialization.Serializable
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = CampsDatabase.getInstance(this)
        val dao = db.campDao()

        // Load JSON and insert into database
        lifecycleScope.launch {

            val camps = getData(resources)

            dao.insertAll(camps)
        }

        setContent {
            MaterialTheme {
                MyApp(dao)
            }
        }
    }
}

@Composable
fun MyApp(dao: CampsDao) {

    val navController = rememberNavController()
    val campings by dao.getAllItemsStream().collectAsState(initial = emptyList())

    NavHost(navController, startDestination = "list") {

        composable("list") {
            CampListScreen(
                campings = campings,
                onNavigateToDetail = { campId ->
                    navController.navigate("detail/$campId")
                },
                onNavigateToFavorites = {
                    navController.navigate("favorites")
                }
            )
        }

        composable(
            route = "detail/{campingId}",
            arguments = listOf(navArgument("campingId") { type = NavType.IntType })
        ) { backStackEntry ->

            val campingId = backStackEntry.arguments?.getInt("campingId") ?: 0
            val camp = campings.find { it.campID == campingId }

            camp?.let {
                CampDetailScreen(camp = it, dao = dao)
            }
        }
        composable("favorites") {

            FavoritesScreen(
                dao = dao,
                onNavigateToDetail = { campId ->
                    navController.navigate("detail/$campId")
                }
            )
        }
    }
}

@Composable
fun FavoritesScreen(
    dao: CampsDao,
    onNavigateToDetail: (Int) -> Unit
) {

    val favorites by dao.getFavorites().collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        items(favorites) { camping ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onNavigateToDetail(camping.campID) }
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = camping.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Municipio: ${camping.municipio}")
                    Text("Provincia: ${camping.provincia}")
                }
            }
        }
    }
}

fun readJsonFromRaw(resources: Resources, rawResourceId: Int): String {
    val inputStream: InputStream = resources.openRawResource(rawResourceId)
    val bytes = inputStream.readBytes()
    inputStream.close()
    return String(bytes, Charsets.UTF_8)
}

fun getData(resources: Resources): List<Camps> {

    val listaCampings = mutableListOf<Camps>()
    val rawResourceId = R.raw.data
    val jsonFileContent = readJsonFromRaw(resources, rawResourceId)

    val jsonObject = JSONObject(jsonFileContent)
    val jsonArray: JSONArray = jsonObject.getJSONArray("records")

    for (i in 0 until jsonArray.length()) {

        val record = jsonArray.getJSONArray(i)

        val camp = Camps(
            campID = record.getString(0).toIntOrNull() ?: 0,
            signatura = record.getString(1),
            codEstado = record.getString(2),
            estado = record.getString(3),
            codCategoria = record.getString(4),
            categoria = record.getString(5),
            nombre = record.getString(6),
            codProvincia = record.getString(7).toIntOrNull() ?: 0,
            provincia = record.getString(8),
            codMunicipio = record.getString(9).toIntOrNull() ?: 0,
            municipio = record.getString(10),
            cp = record.getString(11).toIntOrNull() ?: 0,
            direccion = record.getString(12),
            codTipoVia = record.getString(13),
            tipoVia = record.getString(14),
            via = record.getString(15),
            numero = record.getString(16),
            email = record.getString(17),
            web = record.getString(18),
            codModalidad = record.getString(19),
            modalidad = record.getString(20),
            numParcelas = record.getString(21).toIntOrNull() ?: 0,
            plazasParcela = record.getString(22),
            numBungalows = record.getString(23),
            plazasBungalows = record.getString(24),
            supLibreAcampada = record.getString(25),
            plazasLibreAcampada = record.getString(26),
            plazas = record.getString(27).toIntOrNull() ?: 0,
            fechaAlta = record.getString(28),
            fechaBaja = record.getString(29),
            periodo = record.getString(30),
            diasPeriodo = record.getString(31)
        )

        listaCampings.add(camp)
    }

    return listaCampings
}

@Composable
fun CampListScreen(
    campings: List<Camps>,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToFavorites: () -> Unit
) {

    Scaffold(

        floatingActionButton = {

            FloatingActionButton(
                onClick = { onNavigateToFavorites() }
            ) {
                Text("★")
            }

        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            items(campings) { camping ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { onNavigateToDetail(camping.campID) }
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text(
                            text = camping.nombre,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Municipio: ${camping.municipio}")
                        Text("Provincia: ${camping.provincia}")
                        Text("Direccion: ${camping.direccion}")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampDetailScreen(
    camp: Camps,
    dao: CampsDao
) {
    val scope = rememberCoroutineScope()

    // Collect the camp from the DB as state
    val camps by dao.getAllItemsStream().collectAsState(initial = emptyList())
    val camp = camps.find { it.campID == camp.campID }

    if (camp == null) {
        Text("Camp not found")
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(camp.nombre) }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            val isFavorite = camp.favorite == 1

            Button(
                onClick = {
                    scope.launch {
                        dao.updateFavorite(camp.campID, if (isFavorite) 0 else 1)
                    }
                }
            ) {
                Text(if (isFavorite) "Unfavorite" else "Mark as favorite")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Id: ${camp.campID}")
            Text("Signatura: ${camp.signatura}")
            Text("Codigo Estadio: ${camp.codEstado}")
            Text("Categoria: ${camp.categoria}")
            Text("Codiga Provincia: ${camp.codProvincia}")
            Text("Provinicia: ${camp.provincia}")
            Text("Codigo Municipio: ${camp.codMunicipio}")
            Text("Municipio: ${camp.municipio}")
            Text("CP: ${camp.cp}")
            Text("Direccion: ${camp.direccion}")
            Text("Codigo Tipo Via: ${camp.codTipoVia}")
            Text("Tipo Via: ${camp.tipoVia}")
            Text("Via: ${camp.via}")
            Text("Numero: ${camp.numero}")
            Text("Email: ${camp.email}")
            Text("Web: ${camp.web}")
            Text("Codigo Modalidad: ${camp.codModalidad}")
            Text("Modalidad: ${camp.modalidad}")
            Text("Numero Parcelas: ${camp.numParcelas}")
            Text("Plazas Parcela: ${camp.plazasParcela}")
            Text("Numero Bungalows: ${camp.numBungalows}")
            Text("Plazas Bungalows: ${camp.plazasBungalows}")
            Text("Sup Libre Acampada: ${camp.supLibreAcampada}")
            Text("Plazas: ${camp.plazas}")
            Text("Fecha Alta: ${camp.fechaAlta}")
            Text("Fecha Baja: ${camp.fechaBaja}")
            Text("Periodo: ${camp.periodo}")
            Text("Dias Periodo: ${camp.diasPeriodo}")
        }
    }
}

