package com.microservices.productos.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

@Configuration
public class WebConfig {

    @Bean
    public FilterRegistrationBean<Utf8FallbackFilter> utf8FallbackFilter() {
        FilterRegistrationBean<Utf8FallbackFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new Utf8FallbackFilter());
        registration.addUrlPatterns("/*");
        registration.setName("utf8FallbackFilter");
        return registration;
    }

    private static class Utf8FallbackFilter implements Filter {

        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            if (request instanceof HttpServletRequest httpRequest) {
                chain.doFilter(new Utf8FixRequestWrapper(httpRequest), response);
            } else {
                chain.doFilter(request, response);
            }
        }
    }

    private static class Utf8FixRequestWrapper extends HttpServletRequestWrapper {
        private byte[] fixedBody;

        public Utf8FixRequestWrapper(HttpServletRequest request) throws IOException {
            super(request);
            byte[] rawBody = request.getInputStream().readAllBytes();
            if (rawBody.length == 0) {
                return;
            }
            if (isValidUtf8(rawBody)) {
                fixedBody = rawBody;
            } else {
                String decoded = new String(rawBody, StandardCharsets.ISO_8859_1);
                fixedBody = decoded.getBytes(StandardCharsets.UTF_8);
            }
        }

        private boolean isValidUtf8(byte[] bytes) {
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT);
            try {
                decoder.decode(ByteBuffer.wrap(bytes));
                return true;
            } catch (CharacterCodingException e) {
                return false;
            }
        }

        @Override
        public ServletInputStream getInputStream() {
            return new ServletInputStream() {
                private final InputStream in = fixedBody != null
                        ? new ByteArrayInputStream(fixedBody)
                        : InputStream.nullInputStream();

                @Override
                public int read() throws IOException {
                    return in.read();
                }

                @Override
                public int read(byte[] b, int off, int len) throws IOException {
                    return in.read(b, off, len);
                }

                @Override
                public boolean isFinished() {
                    try { return in.available() == 0; } catch (IOException e) { return true; }
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener listener) {
                }
            };
        }
    }
}