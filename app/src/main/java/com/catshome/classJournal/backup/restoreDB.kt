package com.catshome.classJournal.backup

import android.content.Context
import android.util.Log
import androidx.sqlite.db.SimpleSQLiteQuery
import com.catshome.classJournal.AppDataBase
import com.catshome.classJournal.communs.FilterScreen.FilterScreen
import com.catshome.classJournal.docFiles.addFolderToZip
import com.catshome.classJournal.resource.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

// Убедитесь, что имя совпадает с тем, что передается в Room.databaseBuilder()
private const val DB_NAME = "classJournal"

suspend fun restoreDBFromZip(
    dataBase: AppDataBase,
    context: Context,
    zipFile: File
): Boolean = withContext(Dispatchers.IO) {
    val docDir = context.getString(R.string.dir_docs)
    val dirPhoto = context.getString(R.string.dir_photo)
    if (!zipFile.exists()) {
        Log.e("CLJR", "Файл архива не найден")
        return@withContext false
    }

    val dbFile = context.applicationContext.getDatabasePath(DB_NAME)
    val databaseDir = dbFile.parentFile ?: return@withContext false

    // Временная папка в кэше для безопасной распаковки
    val tempExtractDir = File(context.cacheDir, "db_restore_temp").apply {
        if (exists()) deleteRecursively()
        mkdirs()
    }

    val dbFileNames = listOf(DB_NAME, "$DB_NAME-wal", "$DB_NAME-shm")
    val backedUpFiles = mutableListOf<File>()

    try {
        // 1. Распаковываем архив во временную папку
        val canonicalDestDir = tempExtractDir.canonicalFile

        ZipInputStream(FileInputStream(zipFile)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(tempExtractDir, entry.name)

                // Защита от Zip Path Traversal
                if (!outFile.canonicalPath.startsWith(canonicalDestDir.path + File.separator)) {
                    throw SecurityException("Обнаружен выход за пределы целевой папки: ${entry.name}")
                }

                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs() // На случай, если файл идет в архиве раньше записи о его папке
                    FileOutputStream(outFile).use { fos ->
                        zis.copyTo(fos)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }


//         2. Проверяем, есть ли в архиве главный файл базы данных
        val extractedDbFile = File(tempExtractDir, DB_NAME)
        if (!extractedDbFile.exists() || extractedDbFile.length() == 0L) {
            Log.e("CLJR", "В архиве отсутствует основной файл БД ($DB_NAME)")
            return@withContext false
        }
//
//        // 3. Сбрасываем WAL и закрываем текущую БД
        if (dataBase.isOpen) {
            dataBase.query(SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)"))
            dataBase.close()
        }
//
//        // 4. Делаем резервную копию текущей БД и удаляем оригиналы
        for (fileName in dbFileNames) {
            val originalFile = File(databaseDir, fileName)
            if (originalFile.exists()) {
                val backupFile = File(databaseDir, "${fileName}_bak")
                originalFile.copyTo(backupFile, overwrite = true)
                backedUpFiles.add(backupFile)
                originalFile.delete()
            }
        }
//
//        // 5. Переносим распакованные файлы в папку баз данных
        for (fileName in dbFileNames) {
            val extractedFile = File(tempExtractDir, fileName)
            if (extractedFile.exists()) {
                val targetFile = File(databaseDir, fileName)
                extractedFile.copyTo(targetFile, overwrite = true)
            }
        }

//----------------Копируем докумены-------------
        val photoDir= File(tempExtractDir,dirPhoto)
        if (photoDir.exists() && photoDir.isDirectory) {
            val targetPhotoDir= File(context.filesDir,dirPhoto)
            if(!targetPhotoDir.exists())
                if (!targetPhotoDir.mkdirs()){
                    Log.e("CLJR", "Не удалось создать папу $dirPhoto")
                    return@withContext false
                }
                photoDir.listFiles()?.let {

                    it.forEach { file ->
                        val targetFile = File(targetPhotoDir,file.name)
                        file.copyTo(targetFile, overwrite = true)
                    }
                }

        }
//----------------------------------------------------------------------------------
//
//        // 6. Удаляем временные бэкапы после успешного копирования
        backedUpFiles.forEach { it.delete() }
//
        tempExtractDir.list().let { it.forEach {

        } }
        Log.d("CLJR", "База данных успешно восстановлена из архива")
        return@withContext true
//
    } catch (e: Exception) {
        Log.e("CLJR", "Ошибка при восстановлении БД из архива: ${e.message}", e)

//        // Откат изменений в случае сбоя
        dbFileNames.forEach { File(databaseDir, it).delete() }
        for (backupFile in backedUpFiles) {
            val originalName = backupFile.name.removeSuffix("_bak")
            backupFile.copyTo(File(databaseDir, originalName), overwrite = true)
            backupFile.delete()
        }
        return@withContext false

    } finally {
        // Всегда очищаем временную папку в кэше
        zipFile.delete()
       tempExtractDir.deleteRecursively()
    }
}
//
//lifecycleScope.launch {
//    val isSuccess = restoreDB(dataBase, applicationContext, fileList)
//    if (isSuccess) {
//        Log.d("CLJR", "Restarting app...")
//        // Перезапуск приложения, чтобы Room открыл новую БД
//        val intent = packageManager.getLaunchIntentForPackage(packageName)
//        intent?.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
//        startActivity(intent)
//        Runtime.getRuntime().exit(0)
//    } else {
//        // Показать пользователю сообщение об ошибке
//    }
//}



