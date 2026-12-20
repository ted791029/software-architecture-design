package framework.plugins.server.httpServer;

import com.sun.net.httpserver.HttpServer;
import framework.core.ExceptionResponseHandler;
import framework.core.RequestContext;
import framework.core.router.Router;
import framework.core.serialization.SerializationManager;
import framework.core.server.HTTPServerEngine;

import java.io.IOException;
import java.net.InetSocketAddress;

public class HttpServerAdapter implements HTTPServerEngine {
    private final int port;
    private HttpServer httpServer;

    public HttpServerAdapter(int port) {
        this.port = port;
    }

    @Override
    public void start(Router router, ExceptionResponseHandler exceptionResponseHandler,
                      RequestContext requestContext, SerializationManager serializationManager) {
        try {
            HttpHandlerAdapter handler = new HttpHandlerAdapter(router, exceptionResponseHandler,
                    requestContext, serializationManager);
            httpServer = HttpServer.create(new InetSocketAddress(port), 0);
            httpServer.createContext("/", handler);
            httpServer.start();
            System.out.println("Web application is listening on http://localhost:" + getPort());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to start HTTP server on port " + port, e);
        }
    }

    @Override
    public void stop() {
        if (httpServer != null) {
            httpServer.stop(0);
        }
    }

    /**
     * 實際被綁定的通訊埠。傳入 0 時由作業系統挑一個空閒埠，啟動後才知道是哪一個，
     * 測試因此得以避開「埠已被占用」與多測試互相干擾的問題。
     */
    public int getPort() {
        if (httpServer == null) {
            throw new IllegalStateException("HTTP server has not been started yet");
        }
        return httpServer.getAddress().getPort();
    }
}
