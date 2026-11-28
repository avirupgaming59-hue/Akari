package com.akari.reader

import com.akari.reader.data.network.ExtensionValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionValidatorTest {

    @Test
    fun `valid HTTPS declarative manifest passes validation`() {
        val json = """
            {
              "id": "source.community.poetry",
              "name": "Bengali Classic Archive",
              "version": "1.0.0",
              "author": "Community",
              "description": "Public domain Bengali literature",
              "mediaTypes": ["NOVEL"],
              "baseUrl": "https://example.org",
              "searchPath": "/search?q={query}",
              "permissions": ["NETWORK_HTTPS"]
            }
        """.trimIndent()

        val result = ExtensionValidator.validateJson(json)
        assertTrue(result.isValid)
        assertNotNull(result.manifest)
    }

    @Test
    fun `manifest with HTTP URL or DCL script markers is rejected`() {
        val insecureHttp = """
            {
              "id": "source.bad.http",
              "name": "Insecure",
              "version": "1.0.0",
              "description": "Bad HTTP",
              "mediaTypes": ["MANGA"],
              "baseUrl": "http://insecure.example.org"
            }
        """.trimIndent()
        assertFalse(ExtensionValidator.validateJson(insecureHttp).isValid)

        val dclPayload = """
            {
              "id": "source.bad.dcl",
              "name": "Payload",
              "version": "1.0.0",
              "description": "Loads external plugin.dex",
              "mediaTypes": ["MANGA"],
              "baseUrl": "https://example.org"
            }
        """.trimIndent()
        assertFalse(ExtensionValidator.validateJson(dclPayload).isValid)
    }
}
