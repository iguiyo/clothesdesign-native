package com.clothesdesign.app.util

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** 生成最小可用的 .xlsx 文件，不依赖第三方库 */
object Xlsx {

    /**
     * @param header 表头文字
     * @param rows   数据行；Number 写为数值单元格，其它写为文本
     */
    fun write(file: File, sheetName: String, header: List<String>, rows: List<List<Any?>>) {
        ZipOutputStream(file.outputStream().buffered()).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("[Content_Types].xml", CONTENT_TYPES)
            put("_rels/.rels", ROOT_RELS)
            put("xl/workbook.xml", workbook(sheetName))
            put("xl/_rels/workbook.xml.rels", WORKBOOK_RELS)
            put("xl/worksheets/sheet1.xml", sheet(header, rows))
        }
    }

    private fun workbook(sheetName: String): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="${esc(sheetName)}" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""

    private fun sheet(header: List<String>, rows: List<List<Any?>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""").append('\n')
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""").append('\n')
        sb.append("<cols>")
        header.indices.forEach { i ->
            sb.append("""<col min="${i + 1}" max="${i + 1}" width="15" customWidth="1"/>""")
        }
        sb.append("</cols>\n<sheetData>\n")

        sb.append("<row r=\"1\">")
        header.forEachIndexed { i, h ->
            sb.append("""<c r="${col(i)}1" t="inlineStr"><is><t>${esc(h)}</t></is></c>""")
        }
        sb.append("</row>\n")

        rows.forEachIndexed { ri, row ->
            val r = ri + 2
            sb.append("<row r=\"$r\">")
            row.forEachIndexed { ci, v ->
                val ref = "${col(ci)}$r"
                if (v is Number) {
                    sb.append("""<c r="$ref"><v>${numText(v.toDouble())}</v></c>""")
                } else {
                    val text = v?.toString() ?: ""
                    if (text.isNotEmpty()) {
                        sb.append("""<c r="$ref" t="inlineStr"><is><t xml:space="preserve">${esc(text)}</t></is></c>""")
                    }
                }
            }
            sb.append("</row>\n")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun numText(d: Double): String =
        if (d == d.toLong().toDouble()) d.toLong().toString() else ((d * 100).toLong() / 100.0).toString()

    /** 0 -> A, 25 -> Z, 26 -> AA */
    private fun col(index: Int): String {
        var i = index
        val sb = StringBuilder()
        while (true) {
            sb.insert(0, ('A' + i % 26))
            i = i / 26 - 1
            if (i < 0) break
        }
        return sb.toString()
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private const val CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

    private const val ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

    private const val WORKBOOK_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""
}
