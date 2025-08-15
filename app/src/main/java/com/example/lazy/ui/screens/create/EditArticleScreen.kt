package com.example.lazy.ui.screens.edit

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.lazy.data.model.Image
import com.example.lazy.viewmodel.ArticleViewModel

@Composable
fun EditArticleScreen(
    navController: NavController,
    viewModel: ArticleViewModel,
    articleId: Int
) {
    val context = LocalContext.current
    // Collect articles as state once
    val articles by viewModel.articles.collectAsState()
    val article = articles.find { it.id == articleId }

    if (article != null) {
        var name by remember { mutableStateOf(article.name) }
        var description by remember { mutableStateOf(article.description ?: "") }
        var price by remember { mutableStateOf(article.price.toString()) }

        // Imágenes existentes (las que vienen del servidor)
        var existingImages by remember { mutableStateOf(article.images.toList()) }

        // IDs originales para comparación
        val originalImageIds = remember { article.images.map { it.id }.toSet() }

        // Nuevas imágenes seleccionadas (URIs locales)
        var newUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

        // Imágenes marcadas para eliminar
        var imagesToRemove by remember { mutableStateOf(setOf<Int>()) }

        val launcher = rememberLauncherForActivityResult(
            ActivityResultContracts.GetMultipleContents()
        ) { uris ->
            val availableSlots = 5 - (existingImages.size - imagesToRemove.size + newUris.size)
            if (availableSlots > 0) {
                newUris = (newUris + uris).take(availableSlots)
            } else {
                Toast.makeText(context, "Límite de imágenes alcanzado", Toast.LENGTH_SHORT).show()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = price,
                onValueChange = {
                    if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*\$"))) {
                        price = it
                    }
                },
                label = { Text("Precio") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Imágenes existentes
                items(existingImages) { img ->
                    val isMarkedForRemoval = imagesToRemove.contains(img.id)

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(if (isMarkedForRemoval) Color.Red.copy(alpha = 0.3f) else Color.LightGray)
                    ) {
                        AsyncImage(
                            model = img.url,
                            contentDescription = "Imagen existente",
                            modifier = Modifier.size(80.dp)
                        )

                        IconButton(
                            onClick = {
                                imagesToRemove = if (isMarkedForRemoval) {
                                    imagesToRemove - img.id
                                } else {
                                    imagesToRemove + img.id
                                }
                            },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isMarkedForRemoval) "Restaurar" else "Eliminar",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            )
                        }
                    }
                }

                // Nuevas imágenes seleccionadas
                items(newUris) { uri ->
                    Box(modifier = Modifier.size(80.dp)) {
                        AsyncImage(
                            model = uri,
                            contentDescription = "Nueva imagen",
                            modifier = Modifier.size(80.dp)
                        )

                        IconButton(
                            onClick = { newUris = newUris - uri },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Eliminar",
                                tint = Color.White,
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                            )
                        }
                    }
                }

                // Botón para agregar imágenes
                if (existingImages.size - imagesToRemove.size + newUris.size < 5) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable { launcher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar imagen",
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val priceValue = price.toDoubleOrNull()
                    if (name.isBlank()) {
                        Toast.makeText(context, "El nombre es requerido", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (priceValue == null) {
                        Toast.makeText(context, "Precio inválido", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    viewModel.updateArticle(
                        id = article.id,
                        name = name,
                        description = description,
                        price = priceValue,
                        newImages = newUris,
                        removeImageIds = imagesToRemove.toList(),
                        context = context,
                        onSuccess = {
                            Toast.makeText(context, "Artículo actualizado", Toast.LENGTH_SHORT).show()
                            navController.popBackStack()
                        },
                        onError = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }
        }
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

