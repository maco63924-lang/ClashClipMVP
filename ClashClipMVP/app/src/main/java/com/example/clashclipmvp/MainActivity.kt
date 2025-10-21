package com.example.clashclipmvp

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.ui.PlayerView
import android.view.ViewGroup
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.ReturnCode
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var trimming by remember { mutableStateOf(false) }
    var lastMessage by remember { mutableStateOf<String?>(null) }

    val pickVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                videoUri = uri
            }
        }
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("ClashClipMVP", style = MaterialTheme.typography.h5)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { pickVideo.launch(arrayOf("video/*")) }) {
                Text("Video importieren")
            }
            Button(onClick = {
                if (videoUri == null) {
                    lastMessage = "Bitte zuerst ein Video importieren."
                    return@Button
                }
                trimming = true
                // Perform a demo trim: from 3s length 10s and save to cache
                val inputPath = FileUtil.getPathFromUri(context, videoUri!!)
                if (inputPath == null) {
                    lastMessage = "Konnte Pfad nicht auflösen."
                    trimming = false
                    return@Button
                }
                val out = File(context.cacheDir, "trim_output.mp4").absolutePath
                // ffmpeg command: trim 10 seconds starting at 3s, re-encode to vertical 9:16 by padding (demo)
                val cmd = arrayOf(
                    "-y",
                    "-i", inputPath,
                    "-ss", "3",
                    "-t", "10",
                    "-vf", "scale=720:1280:force_original_aspect_ratio=decrease,pad=720:1280:(ow-iw)/2:(oh-ih)/2",
                    "-c:a", "aac",
                    "-b:a", "128k",
                    out
                )
                Thread {
                    val session = FFmpegKit.execute(cmd.joinToString(" "))
                    val rc = session.returnCode
                    if (ReturnCode.isSuccess(rc)) {
                        lastMessage = "Trim abgeschlossen: ${'$'}out"
                    } else {
                        lastMessage = "FFmpeg Fehler: ${'$'}rc"
                    }
                    trimming = false
                }.start()
            }) {
                Text("Demo Trim & Export")
            }
        }
        Spacer(Modifier.height(16.dp))
        if (videoUri != null) {
            PlayerCard(videoUri!!)
        } else {
            Text("Kein Video ausgewählt", style = MaterialTheme.typography.body1)
        }
        Spacer(Modifier.height(12.dp))
        if (trimming) {
            Text("Trimming läuft...")
        }
        lastMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it)
        }
    }
}

@Composable
fun PlayerCard(uri: Uri) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = false
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }
    LaunchedEffect(uri) {
        exoPlayer.setMediaItem(MediaItem.fromUri(uri))
        exoPlayer.prepare()
    }
    AndroidView(factory = { ctx ->
        PlayerView(ctx).apply {
            player = exoPlayer
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600)
            useController = true
        }
    })
}

// Utility to resolve a file path from a content URI (best-effort for demo)
object FileUtil {
    fun getPathFromUri(context: android.content.Context, uri: Uri): String? {
        // For simplicity in this skeleton: copy content to a temp file and return path
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val outFile = File(context.cacheDir, "imported_input.mp4")
            input.use { inp ->
                outFile.outputStream().use { outp ->
                    inp.copyTo(outp)
                }
            }
            outFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
