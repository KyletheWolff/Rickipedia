package com.wolff.rickipedia.search

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Image
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.paging.PagingData
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wolff.rickipedia.R
import com.wolff.rickipedia.search.mvi.Action
import com.wolff.rickipedia.search.mvi.SearchViewModel
import com.wolff.rickipedia.search.mvi.State
import com.wolff.rickipedia.service.character.api.Character
import com.wolff.rickipedia.service.character.api.LocationEndpoint
import com.wolff.rickipedia.service.character.api.Origin
import com.wolff.rickipedia.ui.theme.RickipediaTheme
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SearchScreen(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCharacterClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val characters = viewModel.characters.collectAsLazyPagingItems()

    SearchContent(
        modifier = modifier,
        state = state,
        characters = characters,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        dispatchAction = { viewModel.dispatchAction(it) },
        onCharacterClick = { character ->
            viewModel.dispatchAction(Action.SelectCharacter(character))
            onCharacterClick()
        }
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun SearchContent(
    modifier: Modifier = Modifier,
    state: State,
    characters: LazyPagingItems<Character>,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    dispatchAction: (Action) -> Unit = {},
    onCharacterClick: (Character) -> Unit = {}
) {
    Scaffold(modifier, contentWindowInsets = WindowInsets.safeDrawing) {
        Column(
            modifier = Modifier
                .padding(it)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SearchField { query ->
                dispatchAction(Action.Search(query))
            }

            if (characters.loadState.refresh is LoadState.Loading || characters.loadState.append is LoadState.Loading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (characters.loadState.refresh is LoadState.Error) {
                // We could have items from previous queries but we would then need to do an
                // offline mode search, for now we will show the error state
                ErrorState()
            } else if (characters.loadState.refresh is LoadState.Loading) {
                LoadingState()
            } else {
                CharacterGrid(
                    characters = characters,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    onCharacterClick = onCharacterClick
                )
            }
        }
    }
}

@Composable
private fun SearchField(onValueChange: (String) -> Unit = {}) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    TextField(
        value = searchQuery,
        onValueChange = {
            searchQuery = it
            onValueChange(it)
        },
        singleLine = true,
        label = { Text("Search characters...") },
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CharacterGrid(
    characters: LazyPagingItems<Character>,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onCharacterClick: (Character) -> Unit
) {
    val gridState = rememberLazyGridState()

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 160.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(
            count = characters.itemCount,
            key = characters.itemKey { it.id }
        ) { index ->
            characters[index]?.let { character ->
                CharacterCard(
                    character = character,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    onClick = { onCharacterClick(character) }
                )
            }
        }

        if (characters.loadState.append is LoadState.Error) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                AppendErrorItem(onRetry = { characters.retry() })
            }
        }
    }
}

@Composable
private fun AppendErrorItem(onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Something went wrong loading more characters.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CharacterCard(
    character: Character,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    onClick: () -> Unit
) {
    with(sharedTransitionScope) {
        Card(modifier = Modifier.clickable { onClick() }) {
            AsyncImage(
                modifier = Modifier
                    .aspectRatio(1f)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key = "image-${character.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                    .clip(RoundedCornerShape(12.dp)),
                placeholder = painterResource(R.drawable.ic_placeholder),
                error = painterResource(R.drawable.ic_placeholder),
                model = ImageRequest.Builder(LocalContext.current)
                    .data(character.image)
                    .memoryCacheKey(character.image)
                    .diskCacheKey(character.image)
                    .crossfade(true)
                    .build(),
                contentScale = ContentScale.Crop,
                contentDescription = "${character.name} image"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = character.name,
                minLines = 2,
                maxLines = 2,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 12.sp,
                    maxFontSize = 20.sp,
                    stepSize = 2.sp
                ),
                modifier = Modifier
                    .padding(start = 8.dp, bottom = 8.dp)
                    .sharedElement(
                        sharedContentState = rememberSharedContentState(key = "name-${character.id}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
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
            text = "Looks like Pickle Rick ran into a pickle. Please try again later.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LoadingState() {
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
            text = "Strap in and get schwifty, we're loading up the characters.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}


private val previewCharacters = listOf(
    Character(
        id = 1,
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        type = "",
        gender = "Male",
        origin = Origin("Earth", ""),
        locationEndpoint = LocationEndpoint("Earth", ""),
        image = "",
        episodes = emptyList(),
        url = "",
        created = "2017-11-04T18:48:46.250Z"
    )
)

// PagingData.empty() starts in NotLoading — avoids the loading→ErrorState branch
@SuppressLint("UnusedContentLambdaTargetStateParameter")
@OptIn(ExperimentalSharedTransitionApi::class)
@PreviewLightDark
@Composable
private fun SearchContentPreview() {
    RickipediaTheme(dynamicColor = true) {
        SharedTransitionLayout {
            AnimatedContent(targetState = true, label = "") {
                SearchContent(
                    state = State(),
                    characters = flowOf(PagingData.empty<Character>()).collectAsLazyPagingItems(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this
                )
            }
        }
    }
}

@SuppressLint("UnusedContentLambdaTargetStateParameter")
@OptIn(ExperimentalSharedTransitionApi::class)
@PreviewLightDark
@Composable
private fun CharacterCardPreview() {
    RickipediaTheme(dynamicColor = true) {
        SharedTransitionLayout {
            AnimatedContent(targetState = true, label = "") {
                CharacterCard(
                    character = previewCharacters.first(),
                    sharedTransitionScope = this@SharedTransitionLayout,
                    animatedVisibilityScope = this,
                    onClick = {}
                )
            }
        }
    }
}
