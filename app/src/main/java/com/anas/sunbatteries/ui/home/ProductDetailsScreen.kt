package com.anas.sunbatteries.ui.home

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anas.sunbatteries.data.model.Product
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailsScreen(
    product: Product,
    onBackClick: () -> Unit,
    solarGold: Color,
    isAlreadyInCart: Boolean,
    cartQuantity: Int = 0,
    onAddToCartClick: () -> Unit,
    onIncreaseQuantityClick: () -> Unit = {},
    onGoToCartClick: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    
    // Bottom bar brush
    val buttonBrush = Brush.horizontalGradient(
        colors = listOf(solarGold, Color(0xFFFF6D00))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 86.dp) // Leave space for sticky bottom bar
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = solarGold
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = product.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp)
            ) {
                // Vertical Image Slider / Pager
                val displayImages = if (product.images.isNotEmpty()) {
                    product.images
                } else if (product.image.isNotBlank()) {
                    listOf(product.image, product.image, product.image)
                } else {
                    listOf("")
                }
                val pagerCount = displayImages.size
                val pagerState = rememberPagerState(pageCount = { pagerCount })
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                ) {
                    VerticalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        val currentImage = displayImages.getOrNull(page) ?: ""
                        Box(modifier = Modifier.fillMaxSize()) {
                            Base64Image(
                                base64Str = currentImage,
                                contentDescription = "${product.name} Image ${page + 1}",
                                modifier = Modifier.fillMaxSize()
                            )
                            
                            // Floating Page Number Indicator
                            if (pagerCount > 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(16.dp)
                                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${page + 1} / $pagerCount",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Product Name (Bold)
                Text(
                    text = product.name,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Product Price (Bolder and bigger)
                Text(
                    text = "₹${String.format(Locale.getDefault(), "%,.2f", product.price)}",
                    color = solarGold,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Availability badge — shown ONLY when product is out of stock
                if (product.stock <= 0) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFEF4444).copy(0.1f),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = "✗  Currently Unavailable",
                            color = Color(0xFFEF4444),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(20.dp))

                // Product Description Section
                Text(
                    text = "Description",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.description,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Product Features / Specifications Section
                Text(
                    text = "Key Features",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                val features = product.properties.split(",")
                features.forEach { feature ->
                    if (feature.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "•",
                                color = solarGold,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(end = 12.dp)
                            )
                            Text(
                                text = feature.trim(),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Fixed Sticky Bottom Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Add to Cart / Go to Cart & Plus Button (2/3 width)
                Row(
                    modifier = Modifier
                        .weight(2.2f)
                        .height(52.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAlreadyInCart) {
                        // GO TO CART button
                        Button(
                            onClick = onGoToCartClick,
                            modifier = Modifier
                                .weight(1.3f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(buttonBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "GO TO CART",
                                    color = Color(0xFF121212),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Plus button
                        Button(
                            onClick = {
                                if (cartQuantity < product.stock) {
                                    onIncreaseQuantityClick()
                                } else {
                                    Toast.makeText(context, "Cannot add more. Only ${product.stock} units in stock.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(buttonBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = "+",
                                        color = Color(0xFF121212),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "($cartQuantity)",
                                        color = Color(0xFF121212),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // ADD TO CART button
                        Button(
                            onClick = {
                                if (product.stock > 0) {
                                    onAddToCartClick()
                                    Toast.makeText(context, "${product.name} added to cart successfully!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Sorry, this product is out of stock.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            contentPadding = PaddingValues()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(buttonBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "ADD TO CART",
                                    color = Color(0xFF121212),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Price Amount display (1/3 width)
                Column(
                    modifier = Modifier.weight(0.8f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "TOTAL PRICE",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "₹${product.price.toInt()}",
                        color = solarGold,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun ProductDetailsPreview() {
    val sampleProduct = Product(
        id = "p1",
        name = "SunMax 150Ah Tubular Battery",
        description = "Heavy-duty deep cycle tubular battery suitable for frequent power cuts.",
        price = 15499.0,
        properties = "12V output, C10 rating, 60 Months Warranty, Low maintenance required",
        stock = 15,
        category = "Battery",
        image = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAZAAAADIAQMAAAD6t8FFAAAABlBMVEV5ngD///+Q8wXyAAAAAnRSTlMAAQGU/XsAAAAwSURBVDhPY2BgYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGCgAsYgDMKgAggQYGAAADG3AJ35c5J8AAAAAElFTkSuQmCC"
    )
    com.anas.sunbatteries.ui.theme.SunBatteriesTheme {
        ProductDetailsScreen(
            product = sampleProduct,
            onBackClick = {},
            solarGold = Color(0xFFFFB300),
            isAlreadyInCart = false,
            cartQuantity = 0,
            onAddToCartClick = {},
            onIncreaseQuantityClick = {},
            onGoToCartClick = {}
        )
    }
}
