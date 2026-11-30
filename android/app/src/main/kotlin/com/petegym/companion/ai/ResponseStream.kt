package com.petegym.companion.ai

import java.io.BufferedReader

/** Some plan responses omit Content-Type. Sniff only that case; completion rules stay identical. */
internal fun readResponseStream(reader: BufferedReader, contentType: String?, check: () -> Unit): String {
    val mime = contentType?.substringBefore(';')?.trim().orEmpty()
    if (!mime.equals("text/event-stream", true)) {
        reader.mark(4096)
        val prefix = StringBuilder()
        while (prefix.length < 1024) {
            check()
            val next = reader.read()
            if (next < 0) break
            prefix.append(next.toChar())
            val start = prefix.toString().trimStart('\uFEFF', ' ', '\r', '\n', '\t')
            if (start.startsWith("event:") || start.startsWith("data:")) break
            if (start.length >= 6) break
        }
        reader.reset()
        val start = prefix.toString().trimStart('\uFEFF', ' ', '\r', '\n', '\t')
        if (mime.isNotEmpty() || !(start.startsWith("event:") || start.startsWith("data:"))) {
            val diagnostic = StringBuilder()
            while (diagnostic.length < 65536) {
                check()
                val next = reader.read()
                if (next < 0) break
                diagnostic.append(next.toChar())
            }
            throw unexpectedResponseStream(contentType, diagnostic.toString())
        }
    }
    check()
    // A UTF-8 BOM is valid at the start of an event stream, including a single terminal event.
    reader.mark(1)
    if (reader.read() != '\uFEFF'.code) reader.reset()
    return readCompletedResponse(reader, check)
}
