package com.xiaoya.alisttv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.xiaoya.alisttv.ui.navigation.AListNavGraph
import com.xiaoya.alisttv.ui.navigation.AListRoute
import com.xiaoya.alisttv.ui.session.SessionViewModel
import com.xiaoya.alisttv.ui.theme.AListTVTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AListTVTheme {
                val sessionViewModel: SessionViewModel = hiltViewModel()
                val isLoggedInState by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

                when (isLoggedInState) {
                    true -> AListNavGraph(startDestination = AListRoute.Home.route)
                    false -> AListNavGraph(startDestination = AListRoute.Login.route)
                    null -> Unit // 检测中，留空
                }
            }
        }
    }
}
