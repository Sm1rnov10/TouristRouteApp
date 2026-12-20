package com.touristrouteapp.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class XmlStylesheetFilter extends OncePerRequestFilter {

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        return !(path.startsWith("/api/places") ||
                path.startsWith("/api/routes") ||
                path.startsWith("/api/trip") ||
                path.equals("/trip") ||
                path.startsWith("/trip/"));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);

        try {
            filterChain.doFilter(request, wrapper);

            String contentType = wrapper.getContentType();

            boolean isXml = contentType != null &&
                    contentType.toLowerCase(Locale.ROOT)
                            .contains("xml");

            byte[] originalBody = wrapper.getContentAsByteArray();

            if (isXml &&
                    wrapper.getStatus() >= 200 &&
                    wrapper.getStatus() < 300 &&
                    originalBody.length > 0) {

                String path = request.getRequestURI().substring(request.getContextPath().length());

                String stylesheet = getStylesheet(path);

                String xml = new String(
                        originalBody,
                        StandardCharsets.UTF_8
                );

                if (xml.startsWith("\uFEFF")) {
                    xml = xml.substring(1);
                }

                if (xml.startsWith("<?xml")) {
                    int end = xml.indexOf("?>");

                    if (end != -1) {
                        xml = xml.substring(end + 2).trim();
                    }
                }

                String result = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                                + "<?xml-stylesheet type=\"text/xsl\" href=\""
                                + request.getContextPath()
                                + stylesheet
                                + "\"?>\n"
                                + xml;

                byte[] resultBytes = result.getBytes(
                        StandardCharsets.UTF_8
                );

                wrapper.resetBuffer();

                wrapper.setCharacterEncoding("UTF-8");
                wrapper.setContentLength(resultBytes.length);

                wrapper.getOutputStream().write(resultBytes);
            }

        } finally {
            wrapper.copyBodyToResponse();
        }
    }

    private String getStylesheet(String path) {

        if (path.matches(
                "^(/api/routes|/api/trip|/trip)/[0-9]+"
                        + "/places(/xml)?/?$")) {

            return "/xslt/route-places.xsl";
        }

        if (path.startsWith("/api/places")) {
            return "/xslt/places.xsl";
        }

        return "/xslt/routes.xsl";
    }
}