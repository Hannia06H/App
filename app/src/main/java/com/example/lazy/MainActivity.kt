package com.example.lazy

import com.example.lazy.viewmodel.ArticleViewModel
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.lazy.data.TokenManager
import com.example.lazy.data.model.Article
import com.example.lazy.ui.navigation.AppNavigation
import com.example.lazy.viewmodel.AuthViewModel
import com.example.lazy.viewmodel.AuthViewModelFactory
import kotlin.math.max

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()
            val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(TokenManager.getInstance(this)))
            val articleViewModel: ArticleViewModel = viewModel()

            AppNavigation(
                navController = navController,
                authViewModel = authViewModel,
                articleViewModel = articleViewModel
            )
        }
    }
}


@Composable
fun ArticleListScreen(viewModel: ArticleViewModel, navController: NavController) {
    val articles by viewModel.articles.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            if (articles.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay artículos disponibles")
                }
            } else {
                ScrollAnimatedCards(
                    articles = articles,
                    navController = navController,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun ScrollAnimatedCards(
    articles: List<Article>,
    navController: NavController,
    viewModel: ArticleViewModel // ← Nuevo parámetro
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(articles) { index, article ->
            AnimatedArticleCard(
                article = article,
                index = index,
                listState = listState,
                navController = navController,
                viewModel = viewModel // ← Se pasa al Composable
            )
        }
    }
}





@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun AnimatedArticleCard(
    article: Article,
    index: Int,
    listState: LazyListState,
    navController: NavController,
    viewModel: ArticleViewModel
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { article.images.size })
    val cardHeightPx = with(LocalDensity.current) { 280.dp.roundToPx() }
    val offset = remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }
    val firstIndex = remember { derivedStateOf { listState.firstVisibleItemIndex } }

    val scale = if (index == firstIndex.value) {
        max(0.9f, 1f - (offset.value / (cardHeightPx.toFloat() * 2)))
    } else 1f

    val alpha = if (index == firstIndex.value) {
        max(0.8f, 1f - (offset.value / (cardHeightPx.toFloat() * 3)))
    } else 1f

    var showDeleteDialog by remember { mutableStateOf(false) }

    val dismissState = rememberDismissState { dismissValue ->
        when (dismissValue) {
            DismissValue.DismissedToEnd -> {
                navController.navigate("edit_route/${article.id}")
                false
            }
            DismissValue.DismissedToStart -> {
                showDeleteDialog = true
                false
            }
            else -> false
        }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        SwipeToDismiss(
            state = dismissState,
            background = {
                // Fondo simple con color y texto
                val direction = dismissState.dismissDirection ?: return@SwipeToDismiss
                val color = when (direction) {
                    DismissDirection.StartToEnd -> Color(0xFF4CAF50) // Verde para editar
                    DismissDirection.EndToStart -> Color(0xFFF44336) // Rojo para eliminar
                }

                val text = when (direction) {
                    DismissDirection.StartToEnd -> "EDITAR"
                    DismissDirection.EndToStart -> "ELIMINAR"
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color),
                    contentAlignment = when (direction) {
                        DismissDirection.StartToEnd -> Alignment.CenterStart
                        DismissDirection.EndToStart -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                ) {
                    Text(
                        text = text,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            },
            dismissContent = {
                // El resto de tu código de la tarjeta permanece igual
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE1BEE7)
                    ),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            ) { page ->
                                AsyncImage(
                                    model = article.images[page].url,
                                    contentDescription = "Imagen ${page + 1} de ${article.name}",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }

                            if (article.images.size > 1) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    repeat(article.images.size) { iteration ->
                                        val color =
                                            if (pagerState.currentPage == iteration) Color.White else Color.White.copy(
                                                alpha = 0.5f
                                            )
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    1.dp,
                                                    Color.Black.copy(alpha = 0.2f),
                                                    CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = article.name,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF4A148C)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = article.description ?: "Sin descripción",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFF4A148C).copy(alpha = 0.8f)
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "$${article.price}",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )
                            )
                        }
                    }
                }
            }
        )

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Estás seguro de que deseas eliminar este artículo?") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        viewModel.deleteArticle(
                            article.id,
                            onSuccess = {
                                Toast.makeText(context, "Artículo eliminado", Toast.LENGTH_SHORT)
                                    .show()
                            },
                            onError = {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        )
                    }) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

