package com.memoneet.qbank.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections

/**
 * High-speed in-memory LRU cache for bundled NTA PNG icons, textures, question JPGs,
 * and optional remote MemoNeet HTTPS diagram URLs.
 * Local assets always load 100% offline; remote URLs gracefully fall back when offline.
 */
object CbtAssetCache {
    private val cache = object : LruCache<String, ImageBitmap>(40 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return (value.width * value.height * 4).coerceAtLeast(1)
        }
    }

    private val failedRemoteUrls: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    fun isRemoteUrl(path: String): Boolean {
        val trimmed = path.trim()
        return trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
    }

    private fun normalizeKey(assetPath: String): String {
        val trimmed = assetPath.trim()
        return if (isRemoteUrl(trimmed)) trimmed else trimmed.removePrefix("/")
    }

    fun getCached(assetPath: String): ImageBitmap? {
        return cache.get(normalizeKey(assetPath))
    }

    fun getSync(context: Context, assetPath: String): ImageBitmap? {
        val clean = normalizeKey(assetPath)
        cache.get(clean)?.let { return it }
        // Never perform network I/O synchronously on the caller thread
        if (isRemoteUrl(clean)) return null
        return try {
            context.assets.open(clean).use { input ->
                BitmapFactory.decodeStream(input)?.asImageBitmap()?.also { bmp ->
                    cache.put(clean, bmp)
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun getAsync(
        context: Context,
        assetPath: String,
        forceRetry: Boolean = false
    ): ImageBitmap? {
        val clean = normalizeKey(assetPath)
        cache.get(clean)?.let { return it }
        if (!isRemoteUrl(clean)) {
            return withContext(Dispatchers.IO) {
                getSync(context, clean)
            }
        }
        if (forceRetry) {
            failedRemoteUrls.remove(clean)
        } else if (failedRemoteUrls.contains(clean)) {
            return null
        }
        return withContext(Dispatchers.IO) {
            fetchRemoteBitmap(clean)?.also { bmp ->
                cache.put(clean, bmp)
                failedRemoteUrls.remove(clean)
            } ?: run {
                failedRemoteUrls.add(clean)
                null
            }
        }
    }

    private fun fetchRemoteBitmap(urlString: String): ImageBitmap? {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            if (url.protocol != "https" && url.protocol != "http") return null
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 7000
                readTimeout = 10000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("Accept", "image/*")
            }
            if (conn.responseCode !in 200..299) return null
            val bytes = conn.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buf = ByteArray(8 * 1024)
                var total = 0
                val maxBytes = 8 * 1024 * 1024
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    total += read
                    if (total > maxBytes) return null
                    out.write(buf, 0, read)
                }
                out.toByteArray()
            }
            if (bytes.isEmpty()) return null
            decodeSampledBitmap(bytes, maxDimension = 1600)?.asImageBitmap()
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxDimension: Int): android.graphics.Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sample = 1
        while (maxSide / sample > maxDimension) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
    }
}

private sealed interface AssetLoadState {
    data object Loading : AssetLoadState
    data class Loaded(val bitmap: ImageBitmap) : AssetLoadState
    data object Unavailable : AssetLoadState
}

@Composable
fun rememberAssetBitmap(assetPath: String?): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(assetPath) {
        mutableStateOf(assetPath?.let { CbtAssetCache.getSync(context, it) })
    }
    LaunchedEffect(assetPath) {
        if (assetPath.isNullOrBlank()) {
            bitmap = null
        } else if (bitmap == null) {
            bitmap = CbtAssetCache.getAsync(context, assetPath)
        }
    }
    return bitmap
}

@Composable
fun rememberAssetBitmapSync(assetPath: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) { CbtAssetCache.getSync(context, assetPath) }
}

@Composable
fun ZoomableAssetImage(
    assetPath: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    showZoomHint: Boolean = true
) {
    val context = LocalContext.current
    var retryTick by remember(assetPath) { mutableIntStateOf(0) }
    var loadState by remember(assetPath) {
        val cached = CbtAssetCache.getSync(context, assetPath)
        mutableStateOf<AssetLoadState>(
            if (cached != null) AssetLoadState.Loaded(cached) else AssetLoadState.Loading
        )
    }
    var showLightbox by remember { mutableStateOf(false) }

    LaunchedEffect(assetPath, retryTick) {
        if (loadState is AssetLoadState.Loaded && retryTick == 0) return@LaunchedEffect
        loadState = AssetLoadState.Loading
        val bmp = CbtAssetCache.getAsync(
            context = context,
            assetPath = assetPath,
            forceRetry = retryTick > 0
        )
        loadState = if (bmp != null) AssetLoadState.Loaded(bmp) else AssetLoadState.Unavailable
    }

    val loadedBitmap = (loadState as? AssetLoadState.Loaded)?.bitmap
    val isRemote = remember(assetPath) { CbtAssetCache.isRemoteUrl(assetPath) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = loadedBitmap != null || loadState is AssetLoadState.Unavailable) {
                when (loadState) {
                    is AssetLoadState.Loaded -> showLightbox = true
                    is AssetLoadState.Unavailable -> retryTick++
                    AssetLoadState.Loading -> Unit
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (val state = loadState) {
            is AssetLoadState.Loaded -> {
                Image(
                    bitmap = state.bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showZoomHint) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "Zoom image",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
            AssetLoadState.Loading -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF2563EB)
                        )
                        Text(
                            text = "Loading diagram...",
                            color = Color(0xFF64748B),
                            fontSize = 12.sp
                        )
                    }
                }
            }
            AssetLoadState.Unavailable -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isRemote) Icons.Default.Refresh else Icons.Default.BrokenImage,
                            contentDescription = if (isRemote) "Retry loading diagram" else "Diagram unavailable",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isRemote) "Diagram unavailable offline • tap to retry" else "Diagram not found",
                            color = Color(0xFF475569),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    if (showLightbox && loadedBitmap != null) {
        ImageLightboxDialog(
            bitmap = loadedBitmap,
            contentDescription = contentDescription,
            onDismiss = { showLightbox = false }
        )
    }
}

@Composable
fun ImageLightboxDialog(
    bitmap: ImageBitmap,
    contentDescription: String,
    onDismiss: () -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                Offset(offset.x + pan.x, offset.y + pan.y)
                            } else {
                                Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = bitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.White.copy(alpha = 0.18f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close zoom viewer",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = "Pinch or double-tap to zoom  •  ${"%.1f".format(scale)}x",
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
