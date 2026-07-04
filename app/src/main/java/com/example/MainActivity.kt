package com.example

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.BoutiqueDatabase
import com.example.data.BoutiqueRepository
import com.example.data.CartItemEntity
import com.example.data.Product
import com.example.data.ProductCatalog
import com.example.ui.BoutiqueViewModel
import com.example.ui.BoutiqueViewModelFactory
import com.example.ui.HeritageDivider
import com.example.ui.ProductArtPlaceholder
import com.example.ui.ShreeCollectionLogo
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BorderLight
import com.example.ui.theme.CreamBg
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PrimaryForest
import com.example.ui.theme.SoftGoldBg
import com.example.ui.theme.TextCharcoal
import com.example.ui.theme.TextMuted
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var database: BoutiqueDatabase
    private lateinit var repository: BoutiqueRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room database
        database = Room.databaseBuilder(
            applicationContext,
            BoutiqueDatabase::class.java,
            "shree_collection_db"
        ).fallbackToDestructiveMigration().build()

        repository = BoutiqueRepository(database.boutiqueDao())

        setContent {
            MyApplicationTheme {
                val viewModel: BoutiqueViewModel = viewModel(
                    factory = BoutiqueViewModelFactory(repository)
                )

                BoutiqueApp(viewModel = viewModel)
            }
        }
    }
}

/**
 * Main Boutique Application Layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoutiqueApp(viewModel: BoutiqueViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // State collections
    val selectedTab by viewModel.selectedTab.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val products by viewModel.filteredProducts.collectAsState()
    val cartItems by viewModel.cartItems.collectAsState()
    val favoriteItems by viewModel.favoriteItems.collectAsState()
    val selectedProductId by viewModel.selectedProductId.collectAsState()

    var showCartSheet by remember { mutableStateOf(false) }
    val cartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentProduct = selectedProductId?.let { id -> ProductCatalog.getProductById(id) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CreamBg,
        topBar = {
            BoutiqueTopBar(
                cartCount = cartItems.sumOf { it.quantity },
                onCartClick = { showCartSheet = true },
                onLogoClick = { viewModel.selectTab("ALL") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Main Navigation Header (Logo and Tabs)
            BrandHeader(
                selectedTab = selectedTab,
                onTabSelected = { tab -> viewModel.selectTab(tab) }
            )

            // Search Bar (Minimalist inline look)
            BoutiqueSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) }
            )

            // Heritage divider line
            HeritageDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))

            // Body content based on tab
            when (selectedTab) {
                "STORY" -> {
                    EditorialStoryPage()
                }
                "FAVORITES" -> {
                    val favProducts = ProductCatalog.items.filter { p ->
                        favoriteItems.any { it.productId == p.id }
                    }
                    if (favProducts.isEmpty()) {
                        EmptyStateView(
                            title = "Serene Favorites",
                            subtitle = "Items you mark as favorite will appear in this boutique corner."
                        )
                    } else {
                        ProductGridView(
                            products = favProducts,
                            favoriteItems = favoriteItems,
                            onProductClick = { viewModel.selectProduct(it.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(it.id) },
                            onWhatsAppBuyClick = { product ->
                                val message = "Hello Shree Collection! I am interested in buying the beautiful ${product.name} (${product.category}) priced at ${product.displayPrice}. Please let me know the availability."
                                triggerWhatsApp(context, "9755993267", message)
                            }
                        )
                    }
                }
                else -> {
                    // ALL, KURTIS, or SAREES
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        // Include a gorgeous Hero section if no active search is running
                        if (searchQuery.isBlank()) {
                            item {
                                HeroSection(onExploreClick = { viewModel.selectTab("SAREES") })
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = when (selectedTab) {
                                    "SAREES" -> "THE SACRED DRAPES"
                                    "KURTIS" -> "THE LUXE LINENS"
                                    else -> "THE FULL COLLECTION"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = PrimaryForest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        item {
                            // Direct product grid embedded in LazyColumn via a container
                            // Designed responsive with container sizing
                            ProductEmbeddedGrid(
                                products = products,
                                favoriteItems = favoriteItems,
                                onProductClick = { viewModel.selectProduct(it.id) },
                                onFavoriteClick = { viewModel.toggleFavorite(it.id) },
                                onWhatsAppBuyClick = { product ->
                                    val message = "Hello Shree Collection! I am interested in buying the beautiful ${product.name} (${product.category}) priced at ${product.displayPrice}. Please let me know the availability."
                                    triggerWhatsApp(context, "9755993267", message)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal Bottom Sheet for Product Detail View
    if (currentProduct != null) {
        ProductDetailDialog(
            product = currentProduct,
            isFavorite = favoriteItems.any { it.productId == currentProduct.id },
            onDismiss = { viewModel.selectProduct(null) },
            onToggleFavorite = { viewModel.toggleFavorite(currentProduct.id) },
            onAddToCart = { size ->
                viewModel.addToCart(currentProduct.id, size)
                Toast.makeText(context, "${currentProduct.name} ($size) added to bag", Toast.LENGTH_SHORT).show()
            },
            onWhatsAppDirectBuy = { size ->
                val sizeStr = if (size == "Free Size") "" else " (Size: $size)"
                val message = "Hello Shree Collection! I would love to purchase the beautiful ${currentProduct.name}$sizeStr. \nPrice: ${currentProduct.displayPrice}\nFabric: ${currentProduct.fabric}\nCraftsmanship: ${currentProduct.craftsmanship}\nPlease guide me with the payment options."
                triggerWhatsApp(context, "9755993267", message)
            }
        )
    }

    // Modal Bottom Sheet for Shopping Bag (Cart)
    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = cartSheetState,
            containerColor = CreamBg,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            ShoppingBagSheetContent(
                cartItems = cartItems,
                onDismiss = { scope.launch { cartSheetState.hide() }.invokeOnCompletion { showCartSheet = false } },
                onQuantityChange = { id, delta -> viewModel.updateCartQuantity(id, delta) },
                onRemoveItem = { id -> viewModel.removeFromCart(id) },
                onWhatsAppOrder = { itemsList, totalPrice ->
                    var msg = "Hello Shree Collection! I would like to place an order for the following boutique clothes:\n\n"
                    itemsList.forEachIndexed { index, pair ->
                        val product = pair.first
                        val entity = pair.second
                        val sizeStr = if (entity.size == "Free Size") "" else " [Size: ${entity.size}]"
                        msg += "${index + 1}. ${product.name}$sizeStr x ${entity.quantity} - ${product.displayPrice}\n"
                    }
                    msg += "\n--------------------------------------\n"
                    msg += "Total Amount: ₹%,.0f".format(totalPrice)
                    msg += "\n--------------------------------------\n"
                    msg += "Please confirm availability and share details for payment and delivery."
                    
                    triggerWhatsApp(context, "9755993267", msg)
                }
            )
        }
    }
}

/**
 * Top Bar featuring Minimalist Header and Logo Shortcut
 */
@Composable
fun BoutiqueTopBar(
    cartCount: Int,
    onCartClick: () -> Unit,
    onLogoClick: () -> Unit
) {
    Surface(
        color = CreamBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 38.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Elegant brand indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clickable { onLogoClick() }
                    .testTag("home_logo_button")
            ) {
                ShreeCollectionLogo(isCompact = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "SHREE COLLECTION",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "HERITAGE BOUTIQUE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 7.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            // Shopping Cart Icon with minimalist badge
            Box(
                modifier = Modifier
                    .clickable { onCartClick() }
                    .padding(8.dp)
                    .testTag("cart_button"),
                contentAlignment = Alignment.TopEnd
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Shopping Bag",
                    tint = PrimaryForest,
                    modifier = Modifier.size(24.dp)
                )
                if (cartCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color(0xFFFF5722), CircleShape)
                            .align(Alignment.TopEnd),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cartCount.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Brand Navigation & Styling Header
 */
@Composable
fun BrandHeader(
    selectedTab: String,
    onTabSelected: (String) -> Unit
) {
    val tabs = listOf(
        "ALL" to "Explore",
        "SAREES" to "Sarees",
        "KURTIS" to "Kurtis",
        "STORY" to "Heritage",
        "FAVORITES" to "Favorites"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CreamBg),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Tab Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEach { (key, label) ->
                val isActive = selectedTab == key
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(key) }
                        .padding(vertical = 4.dp, horizontal = 6.dp)
                        .testTag("tab_$key")
                ) {
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) PrimaryForest else TextMuted,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 2.sp,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.dp)
                            .background(if (isActive) AccentGold else Color.Transparent)
                    )
                }
            }
        }
    }
}

/**
 * Minimalist Boutique Search Bar
 */
@Composable
fun BoutiqueSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "Search handloom sarees, block prints, raw tussar...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = PrimaryForest
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = TextMuted
                    )
                }
            }
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .testTag("search_input"),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentGold,
            unfocusedBorderColor = BorderLight,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = TextCharcoal,
            unfocusedTextColor = TextCharcoal
        ),
        shape = RoundedCornerShape(4.dp),
        textStyle = MaterialTheme.typography.bodyMedium
    )
}

/**
 * Hero Banner Section
 */
@Composable
fun HeroSection(onExploreClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SoftGoldBg)
            .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
    ) {
        // Aesthetic handloom weave drawing inside hero
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Saree drape decoration lines in forest green/gold
            val path = Path().apply {
                moveTo(w * 0.4f, 0f)
                cubicTo(w * 0.7f, h * 0.3f, w * 0.3f, h * 0.7f, w * 0.8f, h)
                lineTo(w, h)
                lineTo(w, 0f)
                close()
            }
            drawPath(
                path = path,
                color = PrimaryForest.copy(alpha = 0.08f)
            )

            // Small delicate borders
            drawLine(
                color = AccentGold.copy(alpha = 0.5f),
                start = Offset(0f, h - 12f),
                end = Offset(w, h - 12f),
                strokeWidth = 3f
            )
        }

        // Text Content
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.65f)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "HERITAGE OF WEAVES",
                style = MaterialTheme.typography.labelSmall,
                color = AccentGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Timeless Elegance & Organic Drapes",
                style = MaterialTheme.typography.displayMedium,
                color = TextCharcoal,
                fontSize = 18.sp,
                lineHeight = 24.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Hand-embroidered kurtis and curated sarees celebrating India's rich artisanal legacy.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clickable { onExploreClick() }
                        .background(PrimaryForest, RoundedCornerShape(4.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "EXPLORE COLLECTION",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp
                    )
                }
            }
        }

        // Mini stylized illustration preview in Hero
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .size(100.dp, 150.dp)
                .clip(RoundedCornerShape(6.dp))
        ) {
            ProductArtPlaceholder(
                productId = "hero",
                category = "Sarees",
                accentColor = PrimaryForest
            )
        }
    }
}

/**
 * Editorial Story Section - A beautiful description of artisanal heritage
 */
@Composable
fun EditorialStoryPage() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            ShreeCollectionLogo(modifier = Modifier.padding(vertical = 16.dp))
        }

        item {
            Text(
                text = "OUR CRAFTSMANSHIP",
                style = MaterialTheme.typography.labelSmall,
                color = AccentGold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = "Sourced Directly from Master Weavers",
                style = MaterialTheme.typography.displayMedium,
                color = TextCharcoal,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Shree Collection stands as an homage to the timeless traditions of Indian handlooms. Each thread is spun with utmost devotion; each floral print carries the subtle human touch of wooden block printing.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextCharcoal,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            HeritageDivider()
            Spacer(modifier = Modifier.height(24.dp))
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "THE BANARASI WEAVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Woven using pure mulberry silk and genuine gold threads, our Banarasi sarees depict ancient vine patterns inspired by Mughlai art.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ORGANIC COTTON & LINEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Our linen kurtis are hand-crafted to celebrate natural fibers, textured slubs, and soothing earthy dyes such as indigo and terracotta.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = SoftGoldBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BOUTIQUE SHOPPING VIA WHATSAPP",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "We prefer a personal connection with our patrons. You can easily click 'Buy on WhatsApp' on any of our garments to chat with us, check size options, customize sleeves, or request additional photographs. Your bespoke outfit is just a message away.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextCharcoal,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Embedded Grid container that works cleanly inside LazyColumn
 */
@Composable
fun ProductEmbeddedGrid(
    products: List<Product>,
    favoriteItems: List<com.example.data.FavoriteItemEntity>,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (Product) -> Unit,
    onWhatsAppBuyClick: (Product) -> Unit
) {
    // Determine column count based on screen width
    // To ensure fluid and robust response, calculate grids in-line
    val columnCount = 2
    val chunked = products.chunked(columnCount)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        chunked.forEach { rowProducts ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowProducts.forEach { product ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                    ) {
                        ProductCard(
                            product = product,
                            isFav = favoriteItems.any { it.productId == product.id },
                            onProductClick = { onProductClick(product) },
                            onFavoriteClick = { onFavoriteClick(product) },
                            onWhatsAppBuyClick = { onWhatsAppBuyClick(product) }
                        )
                    }
                }
                // Handle empty slot in last row if size is odd
                if (rowProducts.size < columnCount) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Standalone Scrollable Grid View for Favorites or direct tab selections
 */
@Composable
fun ProductGridView(
    products: List<Product>,
    favoriteItems: List<com.example.data.FavoriteItemEntity>,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (Product) -> Unit,
    onWhatsAppBuyClick: (Product) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(products) { product ->
            ProductCard(
                product = product,
                isFav = favoriteItems.any { it.productId == product.id },
                onProductClick = { onProductClick(product) },
                onFavoriteClick = { onFavoriteClick(product) },
                onWhatsAppBuyClick = { onWhatsAppBuyClick(product) }
            )
        }
    }
}

/**
 * Highly crafted Minimalist Product Card with generous whitespace and elegant caption
 */
@Composable
fun ProductCard(
    product: Product,
    isFav: Boolean,
    onProductClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onWhatsAppBuyClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onProductClick() }
            .testTag("product_card_${product.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
    ) {
        Column {
            // Elegant art placeholder replacing physical photos
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                ProductArtPlaceholder(
                    productId = product.id,
                    category = product.category,
                    accentColor = Color(product.accentColor),
                    modifier = Modifier.fillMaxSize()
                )

                // Favorite Heart Toggle (Ensure minimum touch target)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        IconButton(
                            onClick = onFavoriteClick,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.85f), CircleShape)
                                .size(36.dp)
                                .testTag("fav_btn_${product.id}")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Add to favorites",
                                tint = if (isFav) Color.Red else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Saree/Kurti Label
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(PrimaryForest, RoundedCornerShape(2.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = product.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Text Info & Direct Order button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextCharcoal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = product.fabric,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.displayPrice,
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryForest,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )

                    // Compact "Buy on WhatsApp" button inside the grid card
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF25D366)) // WhatsApp iconic color
                            .clickable { onWhatsAppBuyClick() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("buy_whatsapp_card_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Buy",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "ORDER",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Editorial Empty State view
 */
@Composable
fun EmptyStateView(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.FavoriteBorder,
            contentDescription = "Empty",
            tint = AccentGold,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryForest,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Premium Modal dialog showing expanded product information and actions
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailDialog(
    product: Product,
    isFavorite: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToCart: (String) -> Unit,
    onWhatsAppDirectBuy: (String) -> Unit
) {
    var selectedSize by remember { mutableStateOf(product.sizes.first()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(12.dp),
            color = CreamBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                // Header Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = product.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentGold,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("dismiss_detail_dialog")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close details",
                                tint = TextCharcoal
                            )
                        }
                    }
                }

                // High fidelity Artwork inside dialog
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        ProductArtPlaceholder(
                            productId = product.id,
                            category = product.category,
                            accentColor = Color(product.accentColor),
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Name and Price
                item {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = TextCharcoal,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = product.displayPrice,
                        style = MaterialTheme.typography.displayLarge,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Size Selector
                item {
                    Text(
                        text = "SELECT SIZE",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        product.sizes.forEach { size ->
                            val isSelected = selectedSize == size
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSelected) PrimaryForest else Color.White)
                                    .border(
                                        1.dp,
                                        if (isSelected) PrimaryForest else BorderLight,
                                        RoundedCornerShape(4.dp)
                                    )
                                    .clickable { selectedSize = size }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                                    .testTag("size_option_$size"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = size,
                                    color = if (isSelected) Color.White else TextCharcoal,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Heritage Divider
                item {
                    HeritageDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Description
                item {
                    Text(
                        text = "FABRIC & ARTISANAL DETAILS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextCharcoal,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Fabric & Care Attributes
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .border(1.dp, BorderLight, RoundedCornerShape(4.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "FABRIC: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextCharcoal,
                                modifier = Modifier.width(90.dp)
                            )
                            Text(
                                text = product.fabric,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "WEAVE/CRAFT: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextCharcoal,
                                modifier = Modifier.width(90.dp)
                            )
                            Text(
                                text = product.craftsmanship,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "WASH CARE: ",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextCharcoal,
                                modifier = Modifier.width(90.dp)
                            )
                            Text(
                                text = product.care,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Actions
                item {
                    // Action 1: Buy on WhatsApp (Primary action, green and direct)
                    Button(
                        onClick = { onWhatsAppDirectBuy(selectedSize) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("whatsapp_buy_direct"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF25D366),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "WhatsApp Icon",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "BUY DIRECT VIA WHATSAPP",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action 2: Add to Shopping Bag
                    OutlinedButton(
                        onClick = { onAddToCart(selectedSize) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_to_bag_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = PrimaryForest
                        ),
                        shape = RoundedCornerShape(4.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryForest)
                    ) {
                        Text(
                            text = "ADD TO SHOPPING BAG",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryForest,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Action 3: Favorite toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = onToggleFavorite,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = TextCharcoal
                            ),
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color.Red else TextCharcoal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFavorite) "IN FAVORITES" else "ADD TO FAVORITES",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Bottom Sheet content for checkout shopping bag
 */
@Composable
fun ShoppingBagSheetContent(
    cartItems: List<CartItemEntity>,
    onDismiss: () -> Unit,
    onQuantityChange: (Int, Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onWhatsAppOrder: (List<Pair<Product, CartItemEntity>>, Double) -> Unit
) {
    // Look up the actual products for display
    val itemsList = cartItems.mapNotNull { entity ->
        ProductCatalog.getProductById(entity.productId)?.let { product ->
            product to entity
        }
    }

    val totalPrice = itemsList.sumOf { pair ->
        pair.first.price * pair.second.quantity
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YOUR SHOPPING BAG",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryForest,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            IconButton(onClick = onDismiss, modifier = Modifier.testTag("dismiss_cart_btn")) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close cart",
                    tint = TextCharcoal
                )
            }
        }

        HeritageDivider(modifier = Modifier.padding(vertical = 8.dp))

        if (itemsList.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = "Empty Bag",
                    tint = AccentGold,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "YOUR BAG IS EMPTY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextCharcoal,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Fill it with the exquisite threads of heritage weavers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Cart List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(itemsList) { (product, entity) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(6.dp))
                            .border(1.dp, BorderLight, RoundedCornerShape(6.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Compact illustration
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(4.dp))
                        ) {
                            ProductArtPlaceholder(
                                productId = product.id,
                                category = product.category,
                                accentColor = Color(product.accentColor),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextCharcoal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Size: ${entity.size} • ${product.fabric}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹%,.0f".format(product.price),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryForest,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Quantities & Controls
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .border(1.dp, BorderLight, CircleShape)
                                        .clickable { onQuantityChange(entity.id, -1) }
                                        .testTag("qty_minus_${entity.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Decrease",
                                        tint = TextCharcoal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = entity.quantity.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextCharcoal,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .border(1.dp, BorderLight, CircleShape)
                                        .clickable { onQuantityChange(entity.id, 1) }
                                        .testTag("qty_plus_${entity.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowUp,
                                        contentDescription = "Increase",
                                        tint = TextCharcoal,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Remove",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Red,
                                modifier = Modifier
                                    .clickable { onRemoveItem(entity.id) }
                                    .padding(4.dp)
                                    .testTag("remove_item_${entity.id}"),
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }

            // Summary Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftGoldBg, RoundedCornerShape(8.dp))
                    .border(1.dp, BorderLight, RoundedCornerShape(8.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SUBTOTAL AMOUNT:",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "₹%,.0f".format(totalPrice),
                        style = MaterialTheme.typography.displayMedium,
                        color = PrimaryForest,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = "Delivery & custom fittings are complimentary for our patrons.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Checkout via WhatsApp Action
                Button(
                    onClick = { onWhatsAppOrder(itemsList, totalPrice) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("whatsapp_checkout_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = "WhatsApp Order",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ORDER PATRON BAG ON WHATSAPP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

/**
 * Triggers safe native WhatsApp launch using clean URL links
 */
fun triggerWhatsApp(context: Context, phoneNumber: String, message: String) {
    try {
        // Clean phone number from non-digit characters
        val cleanNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        val finalizedNumber = if (cleanNumber.startsWith("91") && cleanNumber.length == 12) {
            cleanNumber
        } else {
            "91$cleanNumber" // Default Indian prefix
        }

        val encodedMsg = Uri.encode(message)
        val url = "https://api.whatsapp.com/send?phone=$finalizedNumber&text=$encodedMsg"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            // Ensure standard external app intent routing
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not open WhatsApp. Please check if installed.", Toast.LENGTH_LONG).show()
    }
}
