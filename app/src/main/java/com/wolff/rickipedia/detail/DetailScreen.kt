package com.wolff.rickipedia.detail

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wolff.rickipedia.R
import com.wolff.rickipedia.detail.mvi.DetailViewModel
import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.LocationEndpoint
import com.wolff.rickipedia.service.character.api.Origin
import com.wolff.rickipedia.ui.theme.RickipediaTheme
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun DetailScreen(
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DetailContent(
        modifier = modifier,
        character = state.character,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        onNavigateBack = onNavigateBack
    )
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun DetailContent(
    modifier: Modifier = Modifier,
    character: Character?,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val isLandscape =
            LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

        if (character == null) {
            ErrorState()
            return@Scaffold
        }

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                with(sharedTransitionScope) {
                    AsyncImage(
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                            .sharedElement(
                                sharedContentState = rememberSharedContentState(key = "image-${character.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                            .clip(RoundedCornerShape(12.dp)),
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(character.image)
                            .memoryCacheKey(character.image)
                            .diskCacheKey(character.image)
                            .crossfade(true)
                            .build(),
                        contentScale = ContentScale.Crop,
                        contentDescription = "${character.name} image"
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))
                    with(sharedTransitionScope) {
                        Text(
                            text = character.name,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .sharedElement(
                                    sharedContentState = rememberSharedContentState(key = "name-${character.id}"),
                                    animatedVisibilityScope = animatedVisibilityScope
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    InfoRow(label = "Species", value = character.species)
                    StatusRow(status = character.status)
                    InfoRow(label = "Origin", value = character.origin.name)
                    if (character.type.isNotBlank()) {
                        InfoRow(label = "Type", value = character.type)
                    }
                    InfoRow(label = "Created", value = formatDate(character.created))
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                with(sharedTransitionScope) {
                    AsyncImage(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sharedElement(
                                sharedContentState = rememberSharedContentState(key = "image-${character.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                            .clip(RoundedCornerShape(12.dp)),
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(character.image)
                            .memoryCacheKey(character.image)
                            .diskCacheKey(character.image)
                            .crossfade(true)
                            .build(),
                        contentScale = ContentScale.Crop,
                        contentDescription = "${character.name} image"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = character.name,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .sharedElement(
                                sharedContentState = rememberSharedContentState(key = "name-${character.id}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(label = "Species", value = character.species)
                StatusRow(status = character.status)
                InfoRow(label = "Origin", value = character.origin.name)
                if (character.type.isNotBlank()) {
                    InfoRow(label = "Type", value = character.type)
                }
                InfoRow(label = "Created", value = formatDate(character.created))
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
private fun StatusRow(status: String) {
    val dotColor = when (status.lowercase()) {
        "alive" -> Color(0xFF4CAF50)
        "dead" -> androidx.compose.ui.graphics.Color(0xFFF44336)
        else -> androidx.compose.ui.graphics.Color(0xFF9E9E9E)
    }

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            text = "Status",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color = dotColor, shape = CircleShape)
            )
            Text(
                text = status,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ErrorState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.pickle_rick),
            contentDescription = null,
            modifier = Modifier.size(180.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Looks like Pickle Rick ran into a pickle.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@PreviewLightDark
@Composable
private fun DetailScreenPreview() {
    fun mockCharacter() = Character(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        type = "",
        gender = "Male",
        origin = Origin(name = "Earth", url = "earth_url"),
        locationEndpoint = LocationEndpoint(name = "Earth", url = "earth_url"),
        image = "image_url",
        episodes = listOf("ep1"),
        url = "char_url",
        created = "2017-11-04T18:48:46.250Z"
    )

    RickipediaTheme {
        SharedTransitionLayout {
            AnimatedContent(targetState = true, label = "") {
                DetailContent(
                    character = mockCharacter(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    onNavigateBack = { },
                )
            }
        }
    }
}

private val isoInputFormat =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
private val dateOutputFormat = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())

private fun formatDate(isoDate: String): String {
    return try {
        isoInputFormat.parse(isoDate)?.let { dateOutputFormat.format(it) } ?: isoDate
    } catch (e: Exception) {
        isoDate
    }
}
