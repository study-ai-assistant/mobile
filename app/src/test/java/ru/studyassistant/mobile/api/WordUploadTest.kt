package ru.studyassistant.mobile.api
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import org.junit.Assert.*
import org.junit.Test

class WordUploadTest {
    @Test fun sendsBinaryWordWithCorrectMimeAndMode() {
        for ((extension, mime) in listOf("doc" to "application/msword", "docx" to "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
            val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
            var request = byteArrayOf()
            server.createContext("/api/v1/materials/process") { exchange ->
                request = exchange.requestBody.readBytes()
                val body = """{"mode":"SHORT_SUMMARY","result":"Готово"}""".toByteArray()
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.start()
            try {
                val binary = byteArrayOf(0, 1, -1, 80, 75)
                assertEquals("Готово", StudyApi("http://127.0.0.1:${server.address.port}").uploadTxt("lecture.$extension", binary))
                val text = request.toString(Charsets.ISO_8859_1)
                assertTrue(text.contains("Content-Type: $mime"))
                assertTrue(text.contains("SHORT_SUMMARY"))
                assertTrue(text.contains(binary.toString(Charsets.ISO_8859_1)))
            } finally { server.stop(0) }
        }
    }
}
