package com.example.campingscv

import android.content.res.Resources
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val context = LocalContext.current
            val campings = remember { getData(context.resources) }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                items(campings) { camping ->

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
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
}

data class Camping(
    val nombre: String,
    val municipio: String,
    val provincia: String,
    val direccion: String
)

fun readJsonFromRaw(resources: Resources, rawResourceId: Int): String {
    val inputStream: InputStream = resources.openRawResource(rawResourceId)
    val bytes = inputStream.readBytes()
    inputStream.close()
    return String(bytes, Charsets.UTF_8)
}

fun getData(resources: Resources): ArrayList<Camping> {

    val listaCampings = ArrayList<Camping>()
    val rawResourceId = R.raw.data
    val jsonFileContent = readJsonFromRaw(resources, rawResourceId)

    val jsonObject = JSONObject(jsonFileContent)

    // "records" is a JSONArray (NOT JSONObject)
    val jsonArray: JSONArray = jsonObject.getJSONArray("records")

    for (i in 0 until jsonArray.length()) {

        val record = jsonArray.getJSONArray(i)

        val nombre = record.optString(6)
        val provincia = record.optString(8)
        val municipio = record.optString(10)
        val direccion = record.optString(12)

        val camping = Camping(
            nombre = nombre,
            municipio = municipio,
            provincia = provincia,
            direccion = direccion
        )

        listaCampings.add(camping)
    }

    return listaCampings
}