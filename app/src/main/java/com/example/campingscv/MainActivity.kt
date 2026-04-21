package com.example.campingscv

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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlin.collections.emptyList
import kotlin.collections.find


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Load JSON and insert into database
        val db = CampsDatabase.getInstance(this)
        val dao = db.campDao()
        val repository = CampsRepository(dao)

        lifecycleScope.launch {
            if (dao.getCount() == 0) {
                repository.refreshData()
            }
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
                CampDetailScreen(
                    camp = it,
                    dao = dao,
                    navController = navController,
                    onNavigateToFavorites = { navController.navigate("favorites")}
                )
            }
        }
        composable("favorites") {

            FavoritesScreen(
                dao = dao,
                navController = navController,
                onNavigateToDetail = { campId ->
                    navController.navigate("detail/$campId")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    dao: CampsDao,
    onNavigateToDetail: (Int) -> Unit,
    navController: androidx.navigation.NavController
) {

    val favorites by dao.getFavorites().collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorites") },

                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("←")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
    dao: CampsDao,
    navController: androidx.navigation.NavController,
    onNavigateToFavorites: () -> Unit
) {
    val scope = rememberCoroutineScope()

    // Collect the camp from the DB as state

    if (camp == null) {
        Text("Camp not found")
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(camp.nombre) },

                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("←")
                    }
                }
            )
        },
        floatingActionButton = {

            FloatingActionButton(
                onClick = { onNavigateToFavorites() }
            ) {
                Text("★")
            }

        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            val campState by dao.getCampById(camp.campID).collectAsState(initial = camp)
            val isFavorite = campState.favorite == 1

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

