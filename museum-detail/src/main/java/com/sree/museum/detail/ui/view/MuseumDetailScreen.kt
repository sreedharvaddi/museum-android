package com.sree.museum.detail.ui.view

import android.util.Log
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.sree.museum.detail.data.MuseumDetail
import kotlin.math.absoluteValue

@Composable
fun MuseumDetailScreen(
    itemId: Int,
    previewImageUrl: String = "",
    previewTitle: String = "",
    previewPeriod: String = "",
    previewLocation: String = "",
    previewDated: String = "",
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onImageClick: (List<String>, Int) -> Unit = { _, _ -> },
    onLinkClick: (String, String) -> Unit = { _, _ -> },
    viewModel: MuseumDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(itemId) {
        viewModel.loadDetail(itemId)
    }

    when (val state = uiState) {
        is MuseumDetailUiState.Loading -> {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                topBar = { DetailTopBar(onBack = onBack) },
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Loading details...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        is MuseumDetailUiState.Error -> {
            Scaffold(
                modifier = modifier.fillMaxSize(),
                topBar = { DetailTopBar(onBack = onBack) },
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Couldn't load details",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { viewModel.retry() }) {
                        Text(text = "Retry")
                    }
                }
            }
        }

        is MuseumDetailUiState.Success -> {
            MuseumDetailWithSheet(
                modifier = modifier,
                detail = state.detail,
                fallbackImageUrl = previewImageUrl,
                fallbackPeriod = previewPeriod,
                fallbackLocation = previewLocation,
                fallbackDated = previewDated,
                onBack = onBack,
                onImageClick = onImageClick,
                onLinkClick = onLinkClick,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MuseumDetailWithSheet(
    detail: MuseumDetail,
    fallbackImageUrl: String,
    fallbackPeriod: String,
    fallbackLocation: String,
    fallbackDated: String,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onImageClick: (List<String>, Int) -> Unit,
    onLinkClick: (String, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    val bottomPadding = when {
        screenHeight < 400.dp -> 64.dp
        screenHeight < 500.dp -> 48.dp
        else -> 36.dp
    }

    val sheetHeight = screenHeight.let { it ->
        when {
            it < 400.dp -> (it * 1.5f).coerceAtLeast(380.dp)
            it < 500.dp -> (it * 1.4f).coerceAtLeast(156.dp)
            else -> (it * 0.8f).coerceAtMost(480.dp)
        }
    }.coerceAtLeast(380.dp)

    val sheetPeekHeight = minOf(156.dp, sheetHeight * 0.72f)
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    LaunchedEffect(Unit) {
        var hasExpanded = false

        snapshotFlow { sheetState.targetValue }
            .collect { target ->
                when {
                    target == SheetValue.Expanded -> hasExpanded = true
                    hasExpanded && target != SheetValue.Expanded -> {
                        sheetState.expand()
                    }
                }
            }
    }

    val images = remember(detail.images, fallbackImageUrl) {
        detail.images.ifEmpty {
            listOf(fallbackImageUrl).filter { it.isNotBlank() }
        }
    }
    val summary = listOf(
        detail.period.ifBlank { fallbackPeriod },
        detail.objectDate.ifBlank { fallbackDated },
        detail.department.ifBlank { fallbackLocation },
    ).filter { it.isNotBlank() }.distinct().joinToString(" · ")

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        topBar = { DetailTopBar(onBack = onBack) },
        containerColor = colors.background,
        sheetShape = sheetShape,
        sheetContainerColor = colors.surfaceVariant,
        sheetContentColor = colors.onSurface,
        sheetTonalElevation = 0.dp,
        sheetShadowElevation = 12.dp,
        sheetDragHandle = null,
        sheetSwipeEnabled = true,
        sheetPeekHeight = sheetPeekHeight,
        sheetContent = {
            DetailSheetContent(
                detail = detail,
                summary = summary,
                sheetHeight = sheetHeight,
                isCollapsed = sheetState.currentValue == SheetValue.PartiallyExpanded,
                bottomPadding = bottomPadding,
                onLinkClick = onLinkClick,
            )
        },
    ) { _ ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background),
        ) {
            // The sheet expands to half of the screen. Keep the image area large
            // initially and shrink it so it ends right above the expanded sheet.
            val expandedImageHeight = (maxHeight - sheetHeight).coerceAtLeast(120.dp)
            val targetHeight = if (sheetState.targetValue == SheetValue.Expanded) {
                expandedImageHeight
            } else {
                maxHeight
            }
            val imageHeight by animateDpAsState(
                targetValue = targetHeight,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "detailImageHeight",
            )

            DetailImagePager(
                images = images,
                title = detail.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight),
                onImageClick = onImageClick,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Text(
                    text = "Object Details",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.background,
                scrolledContainerColor = colors.background,
                titleContentColor = colors.onBackground,
                navigationIconContentColor = colors.onBackground,
            ),
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }
            },
        )
        HorizontalDivider(color = colors.outlineVariant)
    }
}

@Composable
private fun DetailImagePager(
    images: List<String>,
    title: String,
    modifier: Modifier = Modifier,
    onImageClick: (List<String>, Int) -> Unit,
) {
    if (images.isEmpty()) {
        Box(modifier = modifier.background(MaterialTheme.colorScheme.background))
        return
    }

    val pagerState = rememberPagerState(pageCount = { images.size })
    val colors = MaterialTheme.colorScheme

    Box(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
        ) { page ->
            val pageOffset = ((pagerState.currentPage - page) +
                pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - (pageOffset * 0.06f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (pageOffset * 0.35f)
                    }
                    .clip(RoundedCornerShape(0.dp))
                    .background(colors.surfaceVariant)
                    .clickable { onImageClick(images, page) },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = images[page],
                    contentDescription = "$title image ${page + 1}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        if (images.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.surface.copy(alpha = 0.86f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (images.size <= 8) {
                    repeat(images.size) { index ->
                        val selected = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (selected) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) colors.primary else colors.outlineVariant
                                ),
                        )
                    }
                } else {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${images.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSheetContent(
    detail: MuseumDetail,
    summary: String,
    sheetHeight: androidx.compose.ui.unit.Dp,
    isCollapsed: Boolean,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onLinkClick: (String, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()

    LaunchedEffect(isCollapsed) {
        if (isCollapsed) {
            listState.scrollToItem(0)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.onSurfaceVariant.copy(alpha = 0.4f)),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomPadding + 20.dp),
        ) {
            item(key = "header") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (summary.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "metadata") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                ) {
                    val place = listOf(detail.city, detail.region, detail.country)
                        .filter { it.isNotBlank() }
                        .joinToString(", ")
                    val periodText = listOf(detail.period, detail.dynasty)
                        .filter { it.isNotBlank() }
                        .distinct()
                        .joinToString(" · ")
                    val artistText = listOf(
                        detail.artistDisplayName,
                        detail.artistNationality,
                        detail.artistDisplayBio,
                    ).filter { it.isNotBlank() }.joinToString("\n")
                    val accession = listOf(detail.accessionNumber, detail.accessionYear)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")

                    DetailSection("ARTIST", artistText)
                    DetailSection("DATE", detail.objectDate)
                    DetailSection("PERIOD", periodText)
                    DetailSection("CULTURE", detail.culture)
                    DetailSection("MEDIUM", detail.medium)
                    DetailSection("DIMENSIONS", detail.dimensions)
                    DetailSection("LOCATION", detail.department)
                    DetailSection("CLASSIFICATION", detail.classification)
                    DetailSection("PLACE", place)
                    DetailSection("OBJECT TYPE", detail.objectName)
                    DetailSection("CREDIT LINE", detail.creditLine)
                    DetailSection("ACCESSION NUMBER", accession)
                    DetailSection("REPOSITORY", detail.repository)
                    DetailSection(
                        "RIGHTS",
                        if (detail.isPublicDomain) "Public domain" else "See The Met object page for rights",
                    )

                    if (detail.links.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "READ MORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        detail.links.forEach { link ->
                            val url = link.url
                            val title = detail.title
                            Column(
                                horizontalAlignment = Alignment.Start,
                                modifier = Modifier
                                    .clickable { onLinkClick(url, title) }
                                    .padding(vertical = 8.dp),
                            ) {
                                TextButton(
                                    onClick = { onLinkClick(link.url, detail.title) },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                ) {
                                    Text(
                                        text = link.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.primary,
                                    )
                                }
                                Text(
                                    text = link.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(
    label: String,
    value: String,
) {
    if (value.isBlank()) return
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.primary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onBackground,
        )
        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.outlineVariant)
    }
}
