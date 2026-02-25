package com.example.artgallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.artgallery.ui.theme.ArtGalleryTheme
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArtGalleryTheme {
                ArtGalleryScreen()
            }
        }
    }
}

@Composable
fun ArtGalleryScreen() {
    val artImages = listOf(
        R.drawable.obra1,
        R.drawable.obra2,
        R.drawable.obra3
    )

    val pagerState = rememberPagerState(pageCount = { artImages.size })
    val scope = rememberCoroutineScope()
    var fullScreenImage by remember { mutableStateOf<Int?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 80.dp),
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val imageRes = artImages[page]

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                        val scale = lerp(
                            start = 0.8f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        )
                        scaleX = scale
                        scaleY = scale
                        alpha = lerp(
                            start = 0.5f,
                            stop = 1f,
                            fraction = 1f - pageOffset.coerceIn(0f, 1f)
                        )
                    }
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        if (pagerState.currentPage == page) {
                            fullScreenImage = imageRes
                        } else {
                            scope.launch { pagerState.animateScrollToPage(page) }
                        }
                    }
            ) {
                // 2. USAMOS IMAGE en lugar de Background
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "Obra de arte",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop // Esto hace que la foto llene el cuadro
                )
            }
        }

        AnimatedVisibility(
            visible = fullScreenImage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            fullScreenImage?.let { imageRes ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable { fullScreenImage = null },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = "Obra completa",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}