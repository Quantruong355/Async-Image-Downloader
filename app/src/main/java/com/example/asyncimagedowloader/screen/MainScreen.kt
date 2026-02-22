package com.example.asyncimagedowloader.screen

import android.Manifest
import android.graphics.drawable.Icon
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.asyncimagedowloader.R
import com.example.asyncimagedowloader.model.ImageItem

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
) {
    val viewModel: ImageViewModel = hiltViewModel()
    val imageState by viewModel.imageState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                viewModel.downloadAllImages(context)
            } else {

            }
        }
    )

    MainContent(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.white)),
        imageStates = imageState,
       onDownloadClick = {
           id, url ->
           viewModel.downloadSingleImage(id, url)
       },
        onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.downloadAllImages(context)
            }
        }
    )
}

@Composable
fun MainContent(
    modifier: Modifier = Modifier,
    imageStates: List<ImageDownloadState>,
    onDownloadClick: (String, String) -> Unit,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
    ) {
        MainHeader(
            onClick = onClick
        )
        MainBody(
            imageStates = imageStates,
            onDownloadClick = onDownloadClick
        )
    }
}

@Composable
fun MainHeader(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
    ) {
    Row() {
        Spacer(modifier = Modifier.weight(1f))


        Button(
            onClick = {
                onClick()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black
            ),
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = "Dowload All",
                color = colorResource(id = R.color.white),
                style = TextStyle(
                    fontSize = 18.sp
                )
            )
        }
    }
}

@Composable
fun MainBody(
    imageStates: List<ImageDownloadState>,
    onDownloadClick: (String, String) -> Unit,
    modifier: Modifier = Modifier) {
    LazyVerticalGrid(
        modifier = modifier.fillMaxSize(),
        columns = GridCells.Adaptive(minSize = 100.dp),
        contentPadding = PaddingValues(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(imageStates, key = { it.imageItem.id }) { state ->
            ImageGridItem(
                state = state,
                onDownloadClick = onDownloadClick
                )
        }
    }
}

@Composable
fun ImageGridItem(
    state: ImageDownloadState,
    onDownloadClick: (String,String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
    ) {

        AsyncImage(
            model = state.imageItem.downloadUrl,
            contentDescription = "Image by ${state.imageItem.author}",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(Color.LightGray),
        )

        if (state.progress == 0 || state.progress == -1) {
            IconButton(
                modifier = Modifier.align(Alignment.BottomEnd),
                onClick = { onDownloadClick(state.imageItem.id, state.imageItem.downloadUrl) }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.download_icon),
                    contentDescription = "Download",
                    tint = Color.White
                )
            }
        }

        if (state.progress in 1..99) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = state.progress / 100f,
                    modifier = Modifier.size(64.dp),
                    color = Color.White,
                    strokeWidth = 4.dp
                )


                Text(
                    text = "${state.progress}%",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
@Preview
@Composable
private fun MainContentPrev() {
    MainScreen()
}