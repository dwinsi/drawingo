package com.example.drawingo.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.drawingo.R
import com.example.drawingo.data.DrawingProject
import com.example.drawingo.designsystem.components.glossy.GlossyDialog
import com.example.drawingo.designsystem.components.glossy.GlossyIconButton
import com.example.drawingo.designsystem.components.glossy.GlossyPillButton
import com.example.drawingo.designsystem.components.glossy.GlossyStyle
import com.example.drawingo.designsystem.components.glossy.porcelainGloss
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GalleryScreen(
    viewModel: DrawingViewModel,
    onNavigateToCanvas: () -> Unit,
    onNavigateToCutoutStudio: () -> Unit = {},
    onNavigateToPassportScreen: () -> Unit = {}
) {
    val projects by viewModel.allProjects.collectAsState()
    val context = LocalContext.current
    var photoMenuExpanded by remember { mutableStateOf(false) }
    var projectToRename by remember { mutableStateOf<DrawingProject?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var projectToDelete by remember { mutableStateOf<DrawingProject?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.createNewProject()
            viewModel.setBackgroundImage(context, it)
            onNavigateToCanvas()
        }
    }

    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let {
                viewModel.createNewProject()
                viewModel.setBackgroundImage(context, it)
                onNavigateToCanvas()
            }
        }
    }

    val launchReferenceCamera = {
        val cameraDirectory = File(context.cacheDir, "camera_images").apply { mkdirs() }
        val imageFile = File.createTempFile("drawing-reference-", ".jpg", cameraDirectory)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            imageFile
        )
        cameraImageUri = uri
        cameraLauncher.launch(uri)
    }

    Scaffold(
        containerColor = StudioSurface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface)
                .padding(paddingValues)
                .statusBarsPadding()
        ) {
            // Top Header with Back-to-Canvas glossy pill & visible count badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlossyIconButton(
                        contentDescription = stringResource(R.string.cd_navigate_back),
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        visualSize = 42.dp,
                        onClick = onNavigateToCanvas
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.gallery_eyebrow),
                            color = StudioAccentUi,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = stringResource(R.string.gallery_title),
                            color = StudioText,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
                if (projects.isNotEmpty()) {
                    Text(
                        text = pluralStringResource(R.plurals.gallery_drawing_count, projects.size, projects.size),
                        color = StudioMutedText,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(StudioControl)
                            .border(1.dp, StudioOutline, CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Atelier Studio Launcher: Zero-clipping 2-row ceramic entry cards (no duplicate FAB)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlossyPillButton(
                        text = stringResource(R.string.gallery_action_new_canvas),
                        leadingIcon = Icons.Rounded.Brush,
                        style = GlossyStyle.PrimaryJewel,
                        modifier = Modifier.weight(1.15f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        onClick = {
                            viewModel.createNewProject()
                            onNavigateToCanvas()
                        }
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        GlossyPillButton(
                            text = stringResource(R.string.gallery_action_from_photo),
                            leadingIcon = Icons.Rounded.PhotoLibrary,
                            style = GlossyStyle.Porcelain,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onClick = { photoMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = photoMenuExpanded,
                            onDismissRequest = { photoMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.gallery_action_take_photo)) },
                                leadingIcon = { Icon(Icons.Rounded.CameraAlt, contentDescription = null) },
                                onClick = {
                                    photoMenuExpanded = false
                                    launchReferenceCamera()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.gallery_action_choose_photo)) },
                                leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null) },
                                onClick = {
                                    photoMenuExpanded = false
                                    galleryLauncher.launch("image/*")
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GalleryStudioTile(
                        title = "Cutout Stickers",
                        subtitle = "Isolate & place",
                        icon = Icons.Rounded.AutoFixHigh,
                        onClick = onNavigateToCutoutStudio,
                        modifier = Modifier.weight(1f)
                    )
                    GalleryStudioTile(
                        title = "Passport Photo",
                        subtitle = "3 official sizes",
                        icon = Icons.Rounded.Badge,
                        onClick = onNavigateToPassportScreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (projects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = Color(0xFF1E2942).copy(alpha = 0.12f),
                                spotColor = Color(0xFF1E2942).copy(alpha = 0.18f)
                            ),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = StudioSurface),
                        border = BorderStroke(1.dp, StudioOutline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 28.dp, vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .porcelainGloss(
                                        style = GlossyStyle.TonalAccent,
                                        shape = CircleShape,
                                        restingElevation = 6.dp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Brush,
                                    contentDescription = null,
                                    tint = StudioAccentUi,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            Text(
                                text = stringResource(R.string.gallery_empty_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = StudioText
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.gallery_empty_body),
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudioMutedText
                            )
                            Spacer(Modifier.height(24.dp))
                            GlossyPillButton(
                                text = stringResource(R.string.gallery_empty_cta),
                                leadingIcon = Icons.Rounded.Brush,
                                style = GlossyStyle.PrimaryJewel,
                                onClick = {
                                    viewModel.createNewProject()
                                    onNavigateToCanvas()
                                }
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(projects, key = { it.id }) { project ->
                        ProjectGalleryCard(
                            project = project,
                            onOpen = {
                                viewModel.loadProject(project.id)
                                onNavigateToCanvas()
                            },
                            onRenameRequest = {
                                projectToRename = project
                                renameInput = project.name
                            },
                            onDeleteRequest = {
                                projectToDelete = project
                            }
                        )
                    }
                }
            }
        }
    }

    projectToRename?.let { target ->
        GlossyDialog(
            title = stringResource(R.string.gallery_rename_title),
            onDismissRequest = { projectToRename = null },
            dismissLabel = stringResource(R.string.common_cancel),
            confirmLabel = stringResource(R.string.common_save),
            confirmEnabled = renameInput.trim().isNotEmpty(),
            onConfirm = {
                viewModel.renameProject(target.id, renameInput)
                projectToRename = null
            },
            content = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { if (it.length <= 60) renameInput = it },
                    label = { Text(stringResource(R.string.gallery_rename_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }

    projectToDelete?.let { target ->
        GlossyDialog(
            title = stringResource(R.string.gallery_delete_title),
            body = stringResource(R.string.gallery_delete_body, target.name),
            onDismissRequest = { projectToDelete = null },
            dismissLabel = stringResource(R.string.common_cancel),
            confirmLabel = stringResource(R.string.common_delete),
            confirmStyle = GlossyStyle.DestructiveJewel,
            onConfirm = {
                viewModel.deleteProject(target.id)
                projectToDelete = null
            }
        )
    }
}

@Composable
private fun ProjectGalleryCard(
    project: DrawingProject,
    onOpen: () -> Unit,
    onRenameRequest: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color(0xFF1E2942).copy(alpha = 0.10f),
                spotColor = Color(0xFF1E2942).copy(alpha = 0.14f)
            )
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        border = BorderStroke(1.dp, StudioOutline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(modifier = Modifier.fillMaxWidth()) {
                ProjectThumbnail(path = project.thumbnailPath)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    GlossyIconButton(
                        contentDescription = "Options for ${project.name}",
                        icon = Icons.Rounded.MoreHoriz,
                        visualSize = 34.dp,
                        iconSize = 18.dp,
                        restingElevation = 4.dp,
                        onClick = { menuExpanded = true }
                    )
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.common_rename)) },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onRenameRequest()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.common_delete)) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteRequest()
                            }
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, top = 10.dp, end = 6.dp, bottom = 4.dp)
                    .semantics(mergeDescendants = true) {},
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = project.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = StudioText,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = stringResource(R.string.gallery_card_edited, dateFormat.format(Date(project.updatedAt))),
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioMutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProjectThumbnail(path: String?) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = path) {
        value = if (path.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            decodeSampledBitmapFromFile(path, 512, 512)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.84f)
            .clip(RoundedCornerShape(16.dp))
            .background(StudioControl)
            .border(1.dp, StudioOutline, RoundedCornerShape(16.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Icon(
                Icons.Rounded.Brush,
                contentDescription = null,
                tint = StudioMutedText,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
internal fun GalleryStudioTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .porcelainGloss(
                style = GlossyStyle.Porcelain,
                shape = RoundedCornerShape(20.dp),
                restingElevation = 5.dp
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(StudioAccentSoft)
                .border(1.dp, StudioOutline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StudioText,
                modifier = Modifier.size(17.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = StudioText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = StudioMutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun decodeSampledBitmapFromFile(path: String, reqWidth: Int, reqHeight: Int): Bitmap? {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, options)
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false
        BitmapFactory.decodeFile(path, options)
    } catch (_: Exception) {
        null
    }
}

private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
    val (height: Int, width: Int) = options.outHeight to options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
        val halfHeight = height / 2
        val halfWidth = width / 2
        while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
            inSampleSize *= 2
        }
    }
    return inSampleSize
}
