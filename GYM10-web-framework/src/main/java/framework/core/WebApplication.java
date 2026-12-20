package framework.core;

import framework.core.router.Router;
import framework.core.serialization.SerializationManager;
import framework.core.server.HTTPServerEngine;

public class WebApplication {
    private final HTTPServerEngine httpServerEngine;
    private final Router router;
    private final ExceptionResponseHandler exceptionResponseHandler;
    private final RequestContext requestContext;
    private final SerializationManager serializationManager;
    private final ApplicationScanner applicationScanner;

    public WebApplication(HTTPServerEngine httpServerEngine, Router router,
                          ExceptionResponseHandler exceptionResponseHandler, RequestContext requestContext,
                          SerializationManager serializationManager, ApplicationScanner applicationScanner) {
        this.httpServerEngine = httpServerEngine;
        this.router = router;
        this.exceptionResponseHandler = exceptionResponseHandler;
        this.requestContext = requestContext;
        this.serializationManager = serializationManager;
        this.applicationScanner = applicationScanner;
    }

    public void scan() {
        applicationScanner.scan();
    }

    public void start() {
        httpServerEngine.start(router, exceptionResponseHandler, requestContext, serializationManager);
    }

    public void stop() {
        httpServerEngine.stop();
    }
}
