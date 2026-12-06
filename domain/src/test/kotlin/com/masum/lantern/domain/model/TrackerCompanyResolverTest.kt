package com.masum.lantern.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackerCompanyResolverTest {

    @Test
    fun `resolves exact tracker domain`() {
        assertEquals("Google Analytics", TrackerCompanyResolver.resolve("app-measurement.com"))
    }

    @Test
    fun `resolves subdomain of known tracker`() {
        assertEquals("Google Ads", TrackerCompanyResolver.resolve("pagead2.googlesyndication.com"))
        assertEquals("Meta / Facebook", TrackerCompanyResolver.resolve("edge-mqtt.facebook.com"))
        assertEquals("AppsFlyer", TrackerCompanyResolver.resolve("launches.appsflyer.com"))
    }

    @Test
    fun `returns null for unknown domain`() {
        assertNull(TrackerCompanyResolver.resolve("example.com"))
    }
}
