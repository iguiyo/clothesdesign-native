package com.clothesdesign.app.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.clothesdesign.app.ui.screen.AboutScreen
import com.clothesdesign.app.ui.screen.AdjustScreen
import com.clothesdesign.app.ui.screen.BackupScreen
import com.clothesdesign.app.ui.screen.GuideScreen
import com.clothesdesign.app.ui.screen.MineScreen
import com.clothesdesign.app.ui.screen.PieceWorkScreen
import com.clothesdesign.app.ui.screen.ProcessEditScreen
import com.clothesdesign.app.ui.screen.ProcessListScreen
import com.clothesdesign.app.ui.screen.RecycleScreen
import com.clothesdesign.app.ui.screen.RecordDetailScreen
import com.clothesdesign.app.ui.screen.RecordListScreen
import com.clothesdesign.app.ui.screen.ScanResultScreen
import com.clothesdesign.app.ui.screen.ScanScreen
import com.clothesdesign.app.ui.screen.SettingsScreen
import com.clothesdesign.app.ui.screen.StatsScreen
import com.clothesdesign.app.ui.screen.StyleDetailScreen
import com.clothesdesign.app.ui.screen.StyleEditScreen
import com.clothesdesign.app.ui.screen.StyleListScreen
import com.clothesdesign.app.ui.screen.TimeWorkScreen
import com.clothesdesign.app.ui.screen.WorkbenchScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.HOME, "工作台", Icons.Outlined.Home),
    Tab(Routes.RECORD, "记录", Icons.Outlined.Assignment),
    Tab(Routes.STATS, "统计", Icons.Outlined.BarChart),
    Tab(Routes.MINE, "我的", Icons.Outlined.Settings)
)
private val tabRoutes = tabs.map { it.route }.toSet()

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 底部 Tab 四个主页
            composable(Routes.HOME) { WorkbenchScreen(navController) }
            composable(Routes.RECORD) { RecordListScreen(navController) }
            composable(Routes.STATS) { StatsScreen(navController) }
            composable(Routes.MINE) { MineScreen(navController) }

            // 款式
            composable(Routes.STYLE_LIST) { StyleListScreen(navController) }
            composable(Routes.STYLE_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: -1L
                StyleEditScreen(navController, id)
            }
            composable(Routes.STYLE_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: -1L
                StyleDetailScreen(navController, id)
            }

            // 工序
            composable(Routes.PROCESS_LIST) { ProcessListScreen(navController) }
            composable(Routes.PROCESS_EDIT, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: -1L
                ProcessEditScreen(navController, id)
            }

            // 报工
            composable(Routes.PIECE_WORK) { PieceWorkScreen(navController) }
            composable(Routes.TIME_WORK) { TimeWorkScreen(navController) }
            composable(Routes.ADJUST) { AdjustScreen(navController) }
            composable(Routes.RECORD_DETAIL, arguments = listOf(navArgument("id") { type = NavType.LongType })) {
                val id = it.arguments?.getLong("id") ?: -1L
                RecordDetailScreen(navController, id)
            }

            // 其它
            composable(Routes.SCAN) { ScanScreen(navController) }
            composable(Routes.SCAN_RESULT) { ScanResultScreen(navController) }
            composable(Routes.RECYCLE) { RecycleScreen(navController) }
            composable(Routes.BACKUP) { BackupScreen(navController) }
            composable(Routes.SETTINGS) { SettingsScreen(navController) }
            composable(Routes.ABOUT) { AboutScreen(navController) }
            composable(Routes.GUIDE) { GuideScreen(navController) }
        }
    }
}
