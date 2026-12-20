package framework.plugins.server.httpServer;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpsExchange;
import framework.core.ExceptionResponseHandler;
import framework.core.RequestContext;
import framework.core.http.HTTPMethod;
import framework.core.http.HTTPRequest;
import framework.core.http.HTTPResponse;
import framework.core.http.HTTPURL;
import framework.core.http.HTTPVersion;
import framework.core.http.Headers;
import framework.core.http.RequestBody;
import framework.core.http.RequestLine;
import framework.core.http.StatusCode;
import framework.core.router.Router;
import framework.core.serialization.SerializationManager;
import framework.core.server.EngineRequestHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class HttpHandlerAdapter extends EngineRequestHandler<HttpExchange, HttpExchange> implements HttpHandler {
    public HttpHandlerAdapter(Router router, ExceptionResponseHandler exceptionResponseHandler,
                              RequestContext requestContext, SerializationManager serializationManager) {
        super(router, exceptionResponseHandler, requestContext, serializationManager);
    }

    @Override
    public void handle(HttpExchange exchange) {
        handle(exchange, exchange);
    }

    @Override
    protected HTTPRequest createHTTPRequest(HttpExchange serverRequest) {
        try {
            SerializationManager serializationManager = getSerializationManager();

            HTTPMethod method = HTTPMethod.of(serverRequest.getRequestMethod());
            URI requestUri = serverRequest.getRequestURI();
            HTTPURL url = HTTPURL.fromAuthority(resolveScheme(serverRequest), resolveAuthority(serverRequest),
                    requestUri.getPath(), requestUri.getRawQuery());
            RequestLine requestLine = new RequestLine(method, url, HTTPVersion.HTTP_1_1);

            Headers headers = new Headers();
            for (Map.Entry<String, List<String>> entry : serverRequest.getRequestHeaders().entrySet()) {
                if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                    headers.set(entry.getKey(), entry.getValue().get(0));
                }
            }

            String bodyText;
            try (InputStream inputStream = serverRequest.getRequestBody()) {
                bodyText = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
            RequestBody requestBody = new RequestBody(bodyText, headers.getContentType(), serializationManager);
            return new HTTPRequest(requestLine, headers, requestBody);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read HTTP request", e);
        }
    }

    private static String resolveScheme(HttpExchange serverRequest) {
        return serverRequest instanceof HttpsExchange ? "https" : "http";
    }

    private static String resolveAuthority(HttpExchange serverRequest) {
        String authority = serverRequest.getRequestURI().getAuthority();
        if (authority != null && !authority.isBlank()) {
            return authority;
        }
        String hostHeader = serverRequest.getRequestHeaders().getFirst("Host");
        if (hostHeader != null && !hostHeader.isBlank()) {
            return hostHeader.trim();
        }
        InetSocketAddress localAddress = serverRequest.getLocalAddress();
        if (localAddress == null) {
            return "";
        }
        return localAddress.getHostString() + ":" + localAddress.getPort();
    }

    @Override
    protected void writeResponse(HTTPResponse response, HttpExchange serverResponse) {
        try {
            int statusCode = response.getStatusCode();
            byte[] body = response.getBody();

            if (statusCode == StatusCode.NO_CONTENT.getCode()) {
                serverResponse.sendResponseHeaders(statusCode, -1);
                serverResponse.close();
                return;
            }

            for (Map.Entry<String, String> entry : response.getHeaders().asMap().entrySet()) {
                serverResponse.getResponseHeaders().set(entry.getKey(), entry.getValue());
            }

            if (body == null || body.length == 0) {
                serverResponse.sendResponseHeaders(statusCode, -1);
            } else {
                serverResponse.sendResponseHeaders(statusCode, body.length);
                try (OutputStream os = serverResponse.getResponseBody()) {
                    os.write(body);
                }
            }
            serverResponse.close();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write HTTP response", e);
        }
    }
}
