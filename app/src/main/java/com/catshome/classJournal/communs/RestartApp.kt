package com.catshome.classJournal.communs

import android.content.Context
import android.content.Intent
import android.util.Log

import kotlin.system.exitProcess

fun restartApp(context: Context) {
    val packageManager = context.packageManager
    val intent = packageManager.getLaunchIntentForPackage(context.packageName)
    val mainIntent = Intent.makeRestartActivityTask(intent?.component)
    context.startActivity(mainIntent)
    Log.e("CLJR", "ClassJournal restart")
    Runtime.getRuntime().exit(0)
}