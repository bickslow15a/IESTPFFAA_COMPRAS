package com.example.iestpffaacompras.util

import com.example.iestpffaacompras.data.dao.RegistroConDetalle
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {
    private val fechaFmt = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())

    fun escribirCsvExcelCompatible(
        directorio: File,
        tituloBase: String,
        cabeceraExtra: List<Pair<String, String>>,
        filas: List<RegistroConDetalle>,
    ): File {
        directorio.mkdirs()
        val nombre = "${sanearNombreArchivo(tituloBase)}_${fechaFmt.format(Date())}.csv"
        val archivo = File(directorio, nombre)
        FileOutputStream(archivo).use { out ->
            out.write(0xEF)
            out.write(0xBB)
            out.write(0xBF)
            val sb = StringBuilder()
            cabeceraExtra.forEach { (k, v) ->
                sb.append(escaparCsv(k)).append(';').append(escaparCsv(v)).append('\n')
            }
            sb.append('\n')
            sb.append(
                listOf(
                    "Apellidos y nombres",
                    "Ciclo",
                    "Celular",
                    "Correo",
                    "Asistencia",
                    "Pago componentes",
                ).joinToString(";") { escaparCsv(it) },
            ).append('\n')
            filas.forEach { r ->
                sb.append(
                    listOf(
                        r.nombreCompleto,
                        r.ciclo,
                        r.celular,
                        r.correo,
                        if (r.asistio) "Sí" else "No",
                        if (r.pagoComponentes) "Pagó" else "No pagó",
                    ).joinToString(";") { escaparCsv(it) },
                ).append('\n')
            }
            out.write(sb.toString().toByteArray(Charsets.UTF_8))
        }
        return archivo
    }

    private fun sanearNombreArchivo(s: String): String {
        return s.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().ifBlank { "reporte" }
    }

    private fun escaparCsv(valor: String): String {
        val v = valor.replace("\"", "\"\"")
        return if (v.contains(';') || v.contains('\n') || v.contains('"')) {
            "\"$v\""
        } else {
            v
        }
    }
}
