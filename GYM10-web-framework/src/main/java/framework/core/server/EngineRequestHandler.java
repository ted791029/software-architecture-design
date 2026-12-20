package framework.core.server;

import framework.core.ExceptionResponseHandler;
import framework.core.RequestContext;
import framework.core.http.HTTPRequest;
import framework.core.http.HTTPResponse;
import framework.core.router.Router;
import framework.core.serialization.SerializationManager;


public abstract class EngineRequestHandler<T, E> {
    private final Router router;
    private final ExceptionResponseHandler exceptionResponseHandler;
    private final RequestContext requestContext;
    private final SerializationManager serializationManager;

    protected EngineRequestHandler(Router router, ExceptionResponseHandler exceptionResponseHandler,
                                   RequestContext requestContext, SerializationManager serializationManager) {
        this.router = router;
        this.exceptionResponseHandler = exceptionResponseHandler;
        this.requestContext = requestContext;
        this.serializationManager = serializationManager;
    }

    public void handle(T serverRequest, E serverResponse) {
        HTTPResponse response = null;
        try {
            HTTPRequest request = createHTTPRequest(serverRequest);
            response = router.dispatch(request);
        } catch (Exception e) {
            response = exceptionResponseHandler.handle(e);
        } finally {
            if (response != null) {
                writeResponse(response, serverResponse);
            }
            requestContext.clear();
        }
    }

    protected abstract HTTPRequest createHTTPRequest(T serverRequest);

    protected abstract void writeResponse(HTTPResponse response, E serverResponse);

    protected SerializationManager getSerializationManager() {
        return serializationManager;
    }
}
