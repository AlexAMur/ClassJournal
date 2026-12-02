package com.catshome.classJournal.docFiles

import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
//упакаовка директории в архив
fun addFolderToZip(folder: File, parentPath: String, zipOut: ZipOutputStream) {
    val files = folder.listFiles() ?: return

    // Если папка пустая, создаем для нее пустую запись в архиве
    if (files.isEmpty()) {
        zipOut.putNextEntry(ZipEntry("$parentPath/"))
        zipOut.closeEntry()
        return
    }

    for (file in files) {
        val entryPath = "$parentPath/${file.name}"
        if (file.isDirectory) {
            addFolderToZip(file, entryPath, zipOut)
        } else {
            addFileToZip(file, entryPath, zipOut)
        }
    }
}
//копирование одного файла
private fun addFileToZip(file: File, entryName: String, zipOut: ZipOutputStream) {
    BufferedInputStream(FileInputStream(file)).use { input ->
        val entry = ZipEntry(entryName)
        zipOut.putNextEntry(entry)
        input.copyTo(zipOut, bufferSize = 8192)
        zipOut.closeEntry()
    }
}
