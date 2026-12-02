package com.catshome.classJournal.communs.mainMenu


import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.CardColors
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.catshome.classJournal.ClassJournalTheme
import com.catshome.classJournal.communs.DialogScreen
import com.catshome.classJournal.context
import com.catshome.classJournal.resource.R
import com.catshome.classJournal.screens.ItemScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun MainModalNavDrawer(
    padding: PaddingValues,
    navController: NavController,
    backup:  () -> Unit,
    recovery_db:  () -> Unit,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val scope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var showRecoveryDialog by remember { mutableStateOf(false) }



    if (showRecoveryDialog) {
        LaunchedEffect(Unit) {
            CoroutineScope(scope.coroutineContext).launch {
                drawerState.close()
            }
        }
        DialogScreen(
            title = context.getString(R.string.restore_db_titele),
            text = "${context.getString(R.string.restore_db_message)}",
            onConfirm = {
                showRecoveryDialog = false
               recovery_db()
            },
            onDismiss = {
                showRecoveryDialog = false
            },
            confimText = context.getString(R.string.recovery_button),
            dissmissText = context.getString(R.string.bottom_cancel),
        )
        //navController.navigate(ItemScreen.FilePickScreen.name)
    }

    if (showDialog) {
        LaunchedEffect(Unit) {
            CoroutineScope(scope.coroutineContext).launch {
                drawerState.close()
            }
        }

        DialogScreen(
            title = context.getString(R.string.backup_db_title),
            text = "${context.getString(R.string.backup_db_message)}",
            onConfirm = {
                showDialog = false
                backup()
            },
            onDismiss = {
//                CoroutineScope(scope.coroutineContext).launch {
//                    drawerState.close()
//                }

                showDialog = false
            },
            confimText = context.getString(R.string.save_button),
            dissmissText = context.getString(R.string.bottom_cancel),
        )
    }
    ModalNavigationDrawer(
        drawerContent = {
            drawerContent(
                paidding = padding,
                colorsCard = CardColors(
                    containerColor = ClassJournalTheme.colors.primaryBackground,
                    contentColor = ClassJournalTheme.colors.primaryText,
                    disabledContainerColor = ClassJournalTheme.colors.primaryBackground,
                    disabledContentColor = ClassJournalTheme.colors.primaryText
                ),
                onClickSettings = {
                    CoroutineScope(scope.coroutineContext).launch {
                        drawerState.close()
                    }
                    navController.navigate(ItemScreen.SettingScreen.name)
                },
                onClickBackup = {

                    showDialog = true
                },
                onClickRestore = {
                    showRecoveryDialog = true
                }
            )
        },
        modifier = Modifier,
        drawerState = drawerState,
        scrimColor = DrawerDefaults.scrimColor, //ClassJournalTheme.colors.secondaryBackground,
       content = content
    )
}