package com.smartaifloorplanner.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.smartaifloorplanner.app.data.ProjectStore
import com.smartaifloorplanner.app.ui.EditorScreen
import com.smartaifloorplanner.app.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        com.smartaifloorplanner.app.data.CustomLibrary.syncCatalog(applicationContext)
        setContent {
            val context = LocalContext.current
            val store = remember { ProjectStore(context.applicationContext) }
            var projects by remember { mutableStateOf(store.loadAll()) }
            var openId by rememberSaveable { mutableStateOf<String?>(null) }

            val colorScheme = lightColorScheme(
                primary = Color(0xFF3B6BFF),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFDDE6FF),
                onPrimaryContainer = Color(0xFF0F2A66),
                secondary = Color(0xFF5B6B8C),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFE8F1FF),
                onSecondaryContainer = Color(0xFF1B2B4B),
                tertiary = Color(0xFF7B4DFF),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFEDE4FF),
                onTertiaryContainer = Color(0xFF2A1466),
                background = Color(0xFFF6F8FD),
                surface = Color.White,
                surfaceVariant = Color(0xFFEDF1F8),
                onSurfaceVariant = Color(0xFF3E4A5C),
                outline = Color(0xFFB7C3DA)
            )

            MaterialTheme(colorScheme = colorScheme) {
                val openProject = projects.firstOrNull { it.id == openId }
                if (openProject == null) {
                    HomeScreen(
                        projects = projects,
                        onOpen = { openId = it.id },
                        onCreate = { p ->
                            store.upsert(p)
                            projects = store.loadAll()
                            openId = p.id
                        },
                        onDelete = { p ->
                            store.delete(p.id)
                            projects = store.loadAll()
                        }
                    )
                } else {
                    EditorScreen(
                        initialProject = openProject,
                        store = store,
                        onClose = {
                            projects = store.loadAll()
                            openId = null
                        }
                    )
                }
            }
        }
    }
}
