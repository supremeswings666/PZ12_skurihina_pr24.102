
package com.example.pz12_skurihina_pr24102

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Int
)

object ProductRepository {

    val products = listOf(
        Product(1, "Футболка Basic", "Базовая футболка на каждый день", 1990),
        Product(2, "Худи Black", "Черное худи свободного кроя", 3990),
        Product(3, "Джинсы Baggy", "Широкие джинсы свободного кроя", 5490),
        Product(4, "Куртка Oversize", "Объемная повседневная куртка", 8990),
        Product(5, "Кроссовки Street", "Удобная обувь для прогулок", 7990),
        Product(6, "Футболка Acid", "Футболка с эффектом потертости", 2490)
    )

    val favorites = mutableStateListOf<Int>()

    fun getProduct(id: Int): Product? {
        return products.find { it.id == id }
    }

    fun toggleFavorite(id: Int) {
        if (favorites.contains(id)) {
            favorites.remove(id)
        } else {
            favorites.add(id)
        }
    }
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ProductApp()
            }
        }
    }
}

@Composable
fun ProductApp() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "catalog"
    ) {

        composable("catalog") {
            CatalogScreen(
                onProductClick = { id ->
                    navController.navigate("details/$id")
                },
                onFavoritesClick = {
                    navController.navigate("favorites")
                }
            )
        }

        composable(
            route = "details/{productId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val productId = entry.arguments?.getInt("productId") ?: -1

            DetailScreen(
                productId = productId,
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        composable("favorites") {
            FavoritesScreen(
                onBack = {
                    navController.popBackStack()
                },
                onProductClick = { id ->
                    navController.navigate("details/$id")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    onProductClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit
) {

    var searchText by rememberSaveable { mutableStateOf("") }
    var sortAscending by rememberSaveable { mutableStateOf(true) }

    val listState = rememberLazyListState()

    val filteredProducts = ProductRepository.products
        .filter {
            it.name.contains(searchText, ignoreCase = true)
        }
        .let {
            if (sortAscending) {
                it.sortedBy { product -> product.price }
            } else {
                it.sortedByDescending { product -> product.price }
            }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Каталог одежды")
                },
                actions = {
                    TextButton(
                        onClick = onFavoritesClick
                    ) {
                        Text("♥ Избранное")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                },
                label = {
                    Text("Поиск товара")
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    sortAscending = !sortAscending
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (sortAscending) {
                        "Сначала дешевле"
                    } else {
                        "Сначала дороже"
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(
                    items = filteredProducts,
                    key = { it.id }
                ) { product ->

                    ProductCard(
                        product = product,
                        onClick = {
                            onProductClick(product.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onClick()
                    }
            ) {

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(product.description)

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${product.price} ₽",
                    fontWeight = FontWeight.Bold
                )
            }

            if (actionText != null && onAction != null) {

                TextButton(
                    onClick = onAction
                ) {
                    Text(actionText)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    productId: Int,
    onBack: () -> Unit
) {

    val product = ProductRepository.getProduct(productId)
    val isFavorite = ProductRepository.favorites.contains(productId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Информация о товаре")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            if (product != null) {

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(product.description)

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Цена: ${product.price} ₽",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        ProductRepository.toggleFavorite(productId)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isFavorite) {
                            "Убрать из избранного"
                        } else {
                            "Добавить в избранное"
                        }
                    )
                }

            } else {
                Text("Товар не найден")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onProductClick: (Int) -> Unit
) {

    val favoriteProducts = ProductRepository.products.filter {
        ProductRepository.favorites.contains(it.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Избранное")
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            if (favoriteProducts.isEmpty()) {

                Text("В избранном пока нет товаров")

            } else {

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(
                        items = favoriteProducts,
                        key = { it.id }
                    ) { product ->

                        ProductCard(
                            product = product,
                            onClick = {
                                onProductClick(product.id)
                            },
                            actionText = "Убрать из избранного",
                            onAction = {
                                ProductRepository.toggleFavorite(product.id)
                            }
                        )
                    }
                }
            }
        }
    }
}
