package ua.edu.mobile.smartlife.data.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import ua.edu.mobile.smartlife.data.local.RecordEntity
import java.io.File

object CsvExporter {
    fun share(context: Context, records: List<RecordEntity>) {
        val header = "ID;Тип;Значення;Нотатка;Дата"
        val rows = records.map { record ->
            listOf(
                record.id.toString(),
                record.type,
                record.title,
                record.description,
                java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(record.date))
            ).joinToString(";") { value -> "\"${value.replace("\"", "\"\"")}\"" }
        }
        val csv = (listOf(header) + rows).joinToString("\n")
        val file = File(context.cacheDir, "smartlife_records.csv")
        file.writeText("\uFEFF$csv", Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Експорт записів Smart Life"))
    }
}
