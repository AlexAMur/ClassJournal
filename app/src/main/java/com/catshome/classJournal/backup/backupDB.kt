package com.catshome.classJournal.backup

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.catshome.classJournal.AppDataBase
import com.catshome.classJournal.docFiles.addFolderToZip
import com.catshome.classJournal.resource.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
//-----------Сохранение базы с доками и фото(на будущее) -------------------------------------------
suspend fun backUpToDownloads(
    dataBase: AppDataBase,
    context: Context
): Boolean = withContext(Dispatchers.IO) {
    try {
        val dbName = "classJournal"
        val docDir = File(context.filesDir,context.getString(R.string.dir_docs))
        val dirPhoto = File(context.filesDir, context.getString(R.string.dir_photo))
        val dbFile = context.applicationContext.getDatabasePath(dbName)
        val databaseDir = dbFile.parentFile ?: return@withContext false

        // 1. Сбрасываем WAL-журнал в основной файл БД и закрываем Cursor
        dataBase.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").close()

        val filesToZip = listOf(
            File(databaseDir, dbName),
            File(databaseDir, "$dbName-wal"),
            File(databaseDir, "$dbName-shm")
        ).filter { it.exists() } // Берем только реально существующие файлы

        if (filesToZip.none { it.name == dbName }) {
            Log.e("CLJR", "Main database file does not exist")
            return@withContext false
        }

        // Формируем уникальное имя архива: backup_2026-11-26_13-49-00.zip
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
        val zipFileName = "classJournal_backup_$timestamp.zip"

        // 2. Получаем OutputStream в папку Загрузки в зависимости от версии Android
        val outputStream: OutputStream? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, zipFileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { resolver.openOutputStream(it) }
        } else {
            @Suppress("DEPRECATION")
            val downloadsDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            FileOutputStream(File(downloadsDir, zipFileName))
        }

        if (outputStream == null) {
            Log.e("CLJR", "Failed to create output stream in Downloads")
            return@withContext false
        }

        // 3. Упаковываем файлы в ZIP
        //3.1 Копируем файлы базы данных
        ZipOutputStream(outputStream.buffered()).use { zipOut ->
            for (file in filesToZip) { //упаковываем файлы базы в архив
                file.inputStream().buffered().use { fileIn ->
                    val entry = ZipEntry(file.name)
                    zipOut.putNextEntry(entry)
                    fileIn.copyTo(zipOut)

                }
            }
            //3.2 Копируем файлы фото
            if (dirPhoto.exists() && dirPhoto.isDirectory) {
                addFolderToZip(dirPhoto, dirPhoto.name, zipOut)
            }
            //3.3 Копируем файлы документов
            if (docDir.exists() && docDir.isDirectory) {
                addFolderToZip(docDir, docDir.name, zipOut)
            }
            zipOut.closeEntry()
        }

        true
    } catch (e: Exception) {
        Log.e("CLJR", "Backup to Downloads failed", e)
        false
    }
}

