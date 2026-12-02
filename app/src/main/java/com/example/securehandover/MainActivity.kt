package com.example.securehandover

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import com.example.securehandover.core.navigation.SecureHandoverNavGraph
import com.example.securehandover.core.ui.theme.SecureHandoverTheme
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.handleDeeplinks
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var supabaseClient: SupabaseClient

    @Inject
    lateinit var authLocalDataSource: AuthLocalDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        processIntent(intent)

        setContent {
            SecureHandoverTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    SecureHandoverNavGraph(
                        supabaseClient = supabaseClient,
                        authLocalDataSource = authLocalDataSource
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processIntent(intent)
    }

    private fun processIntent(intent: Intent?) {
        val targetIntent = intent ?: return
        if (targetIntent.data == null) return

        try {
            supabaseClient.handleDeeplinks(
                intent = targetIntent,
                onSessionSuccess = { _ ->
                },
                onError = { error ->
                    error.printStackTrace()
                }
            )
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            targetIntent.data = null
        }
    }
}