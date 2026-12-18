
package com.datashare.backend.config.logging;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

class RequestLoggingFilterConfigTest {

    private RequestLoggingFilterConfig config;

    @BeforeEach
    void setUp() {
        config = new RequestLoggingFilterConfig();
    }

    @Test
    void shouldCreateCommonsRequestLoggingFilter() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertNotNull(filter);
    }

    @Test
    void shouldIncludeQueryString() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertEquals(
                true,
                ReflectionTestUtils.getField(filter, "includeQueryString")
        );
    }

    @Test
    void shouldIncludePayload() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertEquals(
                true,
                ReflectionTestUtils.getField(filter, "includePayload")
        );
    }

    @Test
    void shouldSetMaxPayloadLength() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertEquals(
                10000,
                ReflectionTestUtils.getField(filter, "maxPayloadLength")
        );
    }

    @Test
    void shouldNotIncludeHeaders() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertEquals(
                false,
                ReflectionTestUtils.getField(filter, "includeHeaders")
        );
    }

    @Test
    void shouldSetAfterMessagePrefix() {
        CommonsRequestLoggingFilter filter =
                config.commonsRequestLoggingFilter();

        assertEquals(
                "REQUEST DATA: ",
                ReflectionTestUtils.getField(filter, "afterMessagePrefix")
        );
    }
}
