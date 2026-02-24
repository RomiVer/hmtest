package com.example.hmtestcode.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.hmtestcode.R
import com.example.hmtestcode.domain.model.ColorSwatch
import com.example.hmtestcode.domain.model.Product
import com.example.hmtestcode.presentation.ProductListEvent
import com.example.hmtestcode.presentation.ProductListUiState
import com.example.hmtestcode.presentation.ProductListViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun ProductListScreen(
    viewModel: ProductListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()

    val showFab by remember {
        derivedStateOf {
            when (val state = uiState) {
                is ProductListUiState.Success -> state.pagination.currentPage > 3
                else -> false
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (showFab) {
                FloatingActionButton(
                    onClick = {
                        scope.launch { gridState.animateScrollToItem(0) }
                    },
                    containerColor = Color.Black,
                    contentColor = Color.White,
                    modifier = run {
                        val scrollToTop = stringResource(R.string.a11y_scroll_to_top)
                        Modifier.semantics { contentDescription = scrollToTop }
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (val state = uiState) {
                is ProductListUiState.Loading -> LoadingContent()
                is ProductListUiState.Empty -> EmptyContent(
                    message = state.message,
                    onEvent = viewModel::onEvent,
                )

                is ProductListUiState.Error -> ErrorContent(
                    message = state.message,
                    onEvent = viewModel::onEvent,
                )

                is ProductListUiState.Success -> ProductGrid(
                    state = state,
                    gridState = gridState,
                    snackbarHostState = snackbarHostState,
                    onEvent = viewModel::onEvent,
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    val loadingProducts = stringResource(R.string.a11y_loading_products)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.semantics {
                contentDescription = loadingProducts
            },
        )
    }
}

@Composable
private fun EmptyContent(message: String, onEvent: (ProductListEvent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onEvent(ProductListEvent.Retry) }) {
            Text(stringResource(R.string.action_try_again))
        }
    }
}

@Composable
private fun ErrorContent(message: String, onEvent: (ProductListEvent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = { onEvent(ProductListEvent.Retry) }) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun ProductGrid(
    state: ProductListUiState.Success,
    gridState: LazyGridState,
    snackbarHostState: SnackbarHostState,
    onEvent: (ProductListEvent) -> Unit,
) {
    val retryLabel = stringResource(R.string.action_retry)
    val productGrid = stringResource(R.string.a11y_product_grid)
    val loadingMoreProducts = stringResource(R.string.a11y_loading_more_products)

    // Trigger next-page load when near bottom
    LaunchedEffect(gridState) {
        snapshotFlow {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = gridState.layoutInfo.totalItemsCount
            lastVisible to totalItems
        }
            .distinctUntilChanged()
            .collect { (lastVisible, totalItems) ->
                if (totalItems > 0 && lastVisible >= totalItems - 4) {
                    onEvent(ProductListEvent.LoadNextPage)
                }
            }
    }

    // Show snackbar for pagination errors with retry action
    LaunchedEffect(state.nextPageError) {
        val error = state.nextPageError ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = error,
            actionLabel = retryLabel,
            duration = SnackbarDuration.Indefinite,
        )
        if (result == SnackbarResult.ActionPerformed) {
            onEvent(ProductListEvent.LoadNextPage)
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalArrangement = Arrangement.spacedBy(48.dp),
        modifier = Modifier.semantics {
            contentDescription = productGrid
        },
    ) {
        itemsIndexed(
            items = state.products,
            key = { index, product -> "${product.id}_$index" },
        ) { _, product ->
            ProductCard(product = product)
        }

        if (state.isLoadingNextPage) {
            item(span = { GridItemSpan(2) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.semantics {
                            contentDescription = loadingMoreProducts
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product) {
    val priceText = product.formattedPrice ?: stringResource(R.string.price_unavailable)
    val productDescription = stringResource(
        R.string.a11y_product_description,
        product.name,
        priceText,
    )

    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = productDescription
        }
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(product.imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .heightIn(min = 80.dp)
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            product.formattedPrice?.let { price ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = price,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (product.colorSwatches.isNotEmpty()) {
                ColorSwatchRow(swatches = product.colorSwatches)
            }
        }
    }
}


private const val MAX_VISIBLE_SWATCHES = 3

@Composable
private fun ColorSwatchRow(swatches: List<ColorSwatch>) {
    val visible = swatches.take(MAX_VISIBLE_SWATCHES)
    val remaining = swatches.size - MAX_VISIBLE_SWATCHES
    val swatchCountDescription = stringResource(
        R.string.a11y_available_colors,
        swatches.size,
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = swatchCountDescription
        },
    ) {
        visible.forEach { swatch ->
            val color = swatch.hex?.toComposeColor() ?: Color.Gray
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        if (remaining > 0) {
            Text(
                text = stringResource(R.string.a11y_more_colors, remaining),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun String.toComposeColor(): Color? = try {
    val hex = if (startsWith("#")) this else "#$this"
    Color(hex.toColorInt())
} catch (_: IllegalArgumentException) {
    null
}

@Preview(showBackground = true)
@Composable
private fun ErrorContentPreview() {
    MaterialTheme {
        ErrorContent(
            message = "No internet connection. Please check your network and try again.",
            onEvent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyContentPreview() {
    MaterialTheme {
        EmptyContent(
            message = "No products found. Try a different search.",
            onEvent = {},
        )
    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ProductGridPreview() {
    val state = ProductListUiState.Success(
        products = sampleProducts,
        pagination = com.example.hmtestcode.domain.model.Pagination(
            currentPage = 1,
            nextPageNum = 2,
            totalPages = 10,
        ),
        currentPage = 1,
    )
    MaterialTheme {
        ProductGrid(
            state = state,
            gridState = rememberLazyGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            onEvent = {},
        )
    }
}

private val sampleProducts = listOf(
    Product(
        id = "1",
        name = "Mom Slim Fit High Waist Ankle Jeans",
        formattedPrice = "299,00 kr.",
        imageUrl = null,
        colorSwatches = listOf(
            ColorSwatch(name = "Denimblå", hex = "3E64A7"),
            ColorSwatch(name = "Mörkgrå", hex = "2E3036"),
            ColorSwatch(name = "Ljusbeige", hex = "EAE3D2"),
            ColorSwatch(name = "Vit", hex = "EFEEEA"),
        ),
    ),
    Product(
        id = "2",
        name = "Slim Jeans",
        formattedPrice = "199,00 kr.",
        imageUrl = null,
        colorSwatches = listOf(
            ColorSwatch(name = "Svart", hex = "000000"),
            ColorSwatch(name = "Blå", hex = "3E64A7"),
        ),
    ),
    Product(
        id = "3",
        name = "Wide High Jeans",
        formattedPrice = "349,00 kr.",
        imageUrl = null,
        colorSwatches = listOf(
            ColorSwatch(name = "Ljus denimblå", hex = "80AAD8"),
        ),
    ),
    Product(
        id = "4",
        name = "Straight Regular Jeans",
        formattedPrice = "249,00 kr.",
        imageUrl = null,
        colorSwatches = listOf(
            ColorSwatch(name = "Denimblå", hex = "3E64A7"),
            ColorSwatch(name = "Grå", hex = "706C6F"),
            ColorSwatch(name = "Vit", hex = "EFEEEA"),
        ),
    ),
)
