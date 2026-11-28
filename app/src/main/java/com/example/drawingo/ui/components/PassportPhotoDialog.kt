package com.example.drawingo.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.drawingo.model.PassportPhotoStandard
import com.example.drawingo.theme.StudioAccentSoft
import com.example.drawingo.theme.StudioAccentUi
import com.example.drawingo.theme.StudioControl
import com.example.drawingo.theme.StudioMutedText
import com.example.drawingo.theme.StudioOutline
import com.example.drawingo.theme.StudioSurface
import com.example.drawingo.theme.StudioText
import com.example.drawingo.util.PassportPhotoProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PassportPhotoDialog(
    onDismissRequest: () -> Unit,
    onOpenInCanvas: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val processor = remember { PassportPhotoProcessor() }

    var selectedStandard by remember { mutableStateOf(PassportPhotoStandard.STANDARD_2X2) }
    var removeBackground by remember { mutableStateOf(true) }
    var enhanceLighting by remember { mutableStateOf(true) }
    var refineHairAndEdges by remember { mutableStateOf(true) }
    var applyProfessionalTouch by remember { mutableStateOf(true) }

    var isProcessing by remember { mutableStateOf(false) }
    var resultBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var resultJpegBytes by remember { mutableStateOf<ByteArray?>(null) }

    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    var lastPhotoUri by remember { mutableStateOf<Uri?>(null) }

    fun processPhotoUri(uri: Uri) {
        lastPhotoUri = uri
        scope.launch {
            isProcessing = true
            resultBitmap = null
            resultJpegBytes = null
            try {
                val inputBitmap = withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openInputStream(uri)
                    BitmapFactory.decodeStream(stream).also { stream?.close() }
                }

                if (inputBitmap != null) {
                    val result = processor.createPassportPhoto(
                        inputBitmap = inputBitmap,
                        standard = selectedStandard,
                        removeBackground = removeBackground,
                        enhanceLighting = enhanceLighting,
                        refineHairAndEdges = refineHairAndEdges,
                        applyProfessionalTouch = applyProfessionalTouch
                    )

                    if (result.isSuccess) {
                        val passportBitmap = result.getOrThrow()
                        val bytes = withContext(Dispatchers.Default) {
                            processor.compressToJpegUnderLimit(passportBitmap)
                        }
                        resultBitmap = passportBitmap
                        resultJpegBytes = bytes
                    } else {
                        Toast.makeText(context, "Failed to process photo.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Could not load selected photo.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isProcessing = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { processPhotoUri(it) }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraImageUri?.let { processPhotoUri(it) }
        }
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(28.dp)),
            color = StudioSurface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(StudioAccentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = StudioAccentUi,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Passport Photo",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = StudioText
                            )
                            Text(
                                text = "Auto background removal • 2 MB max size",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                    }
                    IconButton(onClick = onDismissRequest) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close dialog",
                            tint = StudioMutedText
                        )
                    }
                }

                // Standard Version Selector
                Text(
                    text = "SELECT STANDARD VERSION",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = StudioAccentUi,
                    letterSpacing = 1.2.sp
                )

                PassportPhotoStandard.entries.forEach { std ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedStandard = std
                                lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedStandard == std) StudioAccentSoft else StudioControl
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selectedStandard == std) StudioAccentUi else StudioOutline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedStandard == std),
                                onClick = {
                                    selectedStandard = std
                                    lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = StudioAccentUi)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "${std.title} (${std.dimensionMmLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StudioText
                                )
                                Text(
                                    text = std.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StudioMutedText
                                )
                            }
                        }
                    }
                }

                // Professional Enhancement Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(StudioControl)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "PROFESSIONAL TOUCH & LIGHTING",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = StudioAccentUi,
                        letterSpacing = 1.2.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "White Background Removal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioText
                            )
                            Text(
                                text = "Replaces photo background with solid white",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                        Switch(
                            checked = removeBackground,
                            onCheckedChange = {
                                removeBackground = it
                                lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioAccentUi
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Studio Lighting Balance",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioText
                            )
                            Text(
                                text = "Optimizes portrait exposure & contrast",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                        Switch(
                            checked = enhanceLighting,
                            onCheckedChange = {
                                enhanceLighting = it
                                lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioAccentUi
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Hair & Edge Refinement",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioText
                            )
                            Text(
                                text = "Smooths hair cutouts & removes color bleed",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                        Switch(
                            checked = refineHairAndEdges,
                            onCheckedChange = {
                                refineHairAndEdges = it
                                lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioAccentUi
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Crisp Facial Detail Polish",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioText
                            )
                            Text(
                                text = "Sharpens eyes, hair strands & clothing",
                                style = MaterialTheme.typography.bodySmall,
                                color = StudioMutedText
                            )
                        }
                        Switch(
                            checked = applyProfessionalTouch,
                            onCheckedChange = {
                                applyProfessionalTouch = it
                                lastPhotoUri?.let { uri -> processPhotoUri(uri) }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = StudioAccentUi
                            )
                        )
                    }
                }

                // Action / Source Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            val cameraDir = File(context.cacheDir, "camera_images").apply { mkdirs() }
                            val tempFile = File.createTempFile("passport-src-", ".jpg", cameraDir)
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                tempFile
                            )
                            cameraImageUri = uri
                            cameraLauncher.launch(uri)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioAccentUi,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Take Photo", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, StudioOutline)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = StudioText, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Choose Photo", color = StudioText, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Processing Indicator
                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(color = StudioAccentUi)
                            Text(
                                text = "Creating passport photo & removing background...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudioMutedText
                            )
                        }
                    }
                }

                // Result Preview & Actions
                if (resultBitmap != null && resultJpegBytes != null) {
                    val sizeKb = resultJpegBytes!!.size / 1024
                    val formattedSize = if (sizeKb > 1024) String.format(java.util.Locale.US, "%.2f MB", sizeKb / 1024f) else "$sizeKb KB"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioControl)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(160.dp)
                                .aspectRatio(selectedStandard.aspectRatio)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, StudioOutline, RoundedCornerShape(12.dp))
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = resultBitmap!!.asImageBitmap(),
                                contentDescription = "Passport photo result preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StudioAccentUi, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${selectedStandard.dimensionMmLabel} • $formattedSize (Max 2 MB)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = StudioText
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val uri = processor.savePassportPhotoToGallery(context, resultJpegBytes!!)
                                    if (uri != null) {
                                        Toast.makeText(context, "Saved passport photo to Gallery!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Failed to save image.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StudioAccentUi)
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save to Gallery", fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    onOpenInCanvas(resultBitmap!!)
                                    onDismissRequest()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StudioControl, contentColor = StudioText)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open in Canvas", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
