package com.example.movieappcompose2.data.remote.errors

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.UnknownHostException

class ErrorMapperTest {

    @Test
    fun `maps 404 error correctly`() {
        val json = """{"status_message":"Not found"}"""
        val body = json.toResponseBody("application/json".toMediaType())
        val response = Response.error<String>(404, body)

        val ex = HttpException(response)
        val mapped = ex.toNetError()

        assertTrue(mapped is NetError.Http)
        val http = mapped as NetError.Http
        assertEquals(404, http.code)
        assertEquals("Not found", http.body?.status_message)
    }

    @Test
    fun `maps unknown host to NetworkUnavailable`() {
        val mapped = UnknownHostException().toNetError()
        assertTrue(mapped is NetError.NetworkUnavailable)
    }
}
