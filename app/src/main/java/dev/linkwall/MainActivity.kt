package dev.linkwall

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import dev.linkwall.ui.LinkWallTheme
import dev.linkwall.ui.MainScreen
import dev.linkwall.ui.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // 화면 회전 등으로 다시 만들어질 때 같은 공유를 두 번 처리하지 않는다.
        if (savedInstanceState == null) handleShare(intent)
        setContent {
            LinkWallTheme { MainScreen(viewModel, onOpenSystemConfirmation = ::openSystemConfirmation) }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    private fun handleShare(intent: Intent) {
        if (intent.action != Intent.ACTION_SEND) return
        viewModel.fetchShared(intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty())
    }

    private fun openSystemConfirmation() {
        viewModel.systemConfirmationOpened()
        try {
            startActivity(viewModel.systemConfirmationIntent())
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "라이브 배경화면 확인 화면이 없음", e)
            viewModel.showMessage(R.string.error_no_live_wallpaper)
        }
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
