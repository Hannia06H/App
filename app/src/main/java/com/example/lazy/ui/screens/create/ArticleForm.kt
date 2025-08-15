package com.example.lazy.ui.screens.create

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.text.KeyboardOptions
import com.example.lazy.data.model.ArticleImage

@Composable
fun ArticleForm(
    initialName: String,
    initialDescription: String,
    initialPrice: String,
    existingImages: List<ArticleImage>,   // Imágenes del servidor
    initialNewImages: List<Uri>,          // Imágenes locales nuevas
    onSubmit: (String, String, Double, List<Uri>, List<Int>) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }
    var price by remember { mutableStateOf(initialPrice) }

    // Estados separados
    var currentExistingImages by remember { mutableStateOf(existingImages.toMutableList()) }
    var newImages by remember { mutableStateOf(initialNewImages.toMutableList()) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val combined = (newImages + uris).take(4 - currentExistingImages.size)
        newImages = combined.toMutableList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Precio") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        Spacer(Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Imágenes del servidor
            itemsIndexed(currentExistingImages) { index, image ->
                Box(modifier = Modifier.size(80.dp)) {
                    AsyncImage(
                        model = image.url,
                        contentDescription = "Imagen existente",
                        modifier = Modifier.size(80.dp).background(Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            .clickable { currentExistingImages.removeAt(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Eliminar", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Imágenes nuevas
            itemsIndexed(newImages) { index, uri ->
                Box(modifier = Modifier.size(80.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Imagen nueva",
                        modifier = Modifier.size(80.dp).background(Color.LightGray)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            .clickable { newImages.removeAt(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Eliminar", tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }

            if (currentExistingImages.size + newImages.size < 4) {
                item {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(Color(0xFF9C27B0), CircleShape)
                            .clickable { launcher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (name.isNotBlank() && price.isNotBlank()) {
                    // Pasamos IDs de imágenes que mantenemos
                    val keepIds = currentExistingImages.map { it.id }
                    onSubmit(name, description, price.toDoubleOrNull() ?: 0.0, newImages, keepIds)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF9C27B0),
                contentColor = Color.White
            )
        ) {
            Text("Guardar artículo")
        }
    }
}
