package com.devid_cda.feedarticlecomposeversion.features.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.devid_cda.feedarticlecomposeversion.R
import com.devid_cda.feedarticlecomposeversion.screens.Screen
import com.devid_cda.feedarticlecomposeversion.utils.CategoriesEnum
import kotlinx.coroutines.launch


@Composable
fun MainScreen(navController: NavController, mainViewModel: MainViewModel) {
    val articlesUiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        launch {

            mainViewModel.goToOtherScreen.collect() { route ->
                navController.navigate(route) {
                }
            }
        }
        launch {
            mainViewModel.goToLogin.collect {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Main.route) {
                        inclusive = true
                    }
                }
            }
        }
    }


    MainContent(
        articlesUiState,
        mainViewModel::eventHandler
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(
    uiState: MainUiState,
    onEvent: (MainUiEvent) -> Unit
) {

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var expandedArticleId: Long? by remember {
        mutableStateOf<Long?>(null)
    }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.selectedCategory, uiState.articles.size) {
        listState.animateScrollToItem(0)
    }


    LaunchedEffect(uiState.errorMessage) {
        val error = uiState.errorMessage
        if (error != null)
            snackbarHostState.showSnackbar(context.getString(error))
        onEvent(MainUiEvent.ClearErrorMessages)
    }



    Scaffold(
//        top bar
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onEvent(MainUiEvent.OnAddClick) }) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(onClick = { onEvent(MainUiEvent.OnLogoutClick) }) {
                    Icon(
                        Icons.Default.PowerSettingsNew,
                        contentDescription = "Logout",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
//        bottom bar
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    0 to stringResource(R.string.filter_all),
                    1 to stringResource(R.string.filter_sport),
                    2 to stringResource(R.string.filter_manga),
                    3 to stringResource(R.string.filter_divers)
                ).forEach { (id, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = uiState.selectedCategory == id,
                            onClick = { onEvent(MainUiEvent.CategorySelected(id)) },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Text(text = label)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) })
    { padding ->


        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { onEvent(MainUiEvent.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {


            LazyColumn(state = listState) {
                items(items = uiState.articles, key = { it.id }) {
                    ArticleContent(
                        it,
                        onEvent,
                        expandedArticleId = expandedArticleId,
                        onExpand = { id ->
                            expandedArticleId = if (expandedArticleId == id) null else id
                        })
                }
            }

        }

    }
}


@Composable
fun ArticleContent(
    articleUi: ArticleUi,
    onEvent: (MainUiEvent) -> Unit,
    expandedArticleId: Long?,
    onExpand: (Long) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            value == SwipeToDismissBoxValue.EndToStart
        }
    )

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onEvent(MainUiEvent.DeleteArticle(articleUi.id))
        }
    }

    val isExpanded = expandedArticleId == articleUi.id

    if (articleUi.isOwned) {
        SwipeToDismissBox(
            state = dismissState,
            enableDismissFromEndToStart = true,
            enableDismissFromStartToEnd = false,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp, 5.dp)
                        .clip(CardDefaults.shape)
                        .background(Color.Red),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.White,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            }
        )
        {
            ArticleCard(articleUi = articleUi, onEvent)
        }
    } else {
        ArticleCard(articleUi = articleUi, onEvent, isExpanded, onExpand)
    }
}

@Composable
fun ArticleCard(
    articleUi: ArticleUi, onEvent: (MainUiEvent) -> Unit, isExpanded: Boolean = false,
    onExpandToggle: (Long) -> Unit = {}
) {
    val category = CategoriesEnum.catId(articleUi.category)
    Card(
        onClick = {
            if (articleUi.isOwned) {
                onEvent(MainUiEvent.ArticleClick(articleUi))
            } else {
                onExpandToggle(articleUi.id)
            }
        },
        colors = CardDefaults.cardColors(
            containerColor = colorResource(id = category.bgColor)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp, 5.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),

        ) {
        Column(modifier = Modifier.padding(8.dp)) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(articleUi.imageUrl)
                        .crossfade(true).size(80, 80).build(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(width = 1.dp, color = Color.Gray, shape = CircleShape),
                    contentScale = ContentScale.Crop,
                    error = painterResource(id = R.drawable.feedarticles_logo),
                    placeholder = painterResource(id = R.drawable.feedarticles_logo),
                )

                Text(
                    text = articleUi.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(6.dp)
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.article_date_prefix) + " ${articleUi.createdAt}",
                        fontSize = 14.sp,
                    )

                    Text(
                        text = stringResource(id = R.string.article_category_prefix) + CategoriesEnum.catId(
                            articleUi.category
                        ).catName
                    )
                }
                Text(
                    text = articleUi.content,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(4.dp)
                )
            }

        }
    }
}


@Preview(showBackground = true, apiLevel = 33)
@Composable
fun MainPreview() {
//    MainContent()
//    ArticleContent()
}