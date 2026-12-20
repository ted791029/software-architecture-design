package framework.core.server;

import framework.core.ExceptionResponseHandler;
import framework.core.RequestContext;
import framework.core.router.Router;
import framework.core.serialization.SerializationManager;

public interface HTTPServerEngine {
    
    void start(Router router, ExceptionResponseHandler exceptionResponseHandler,
               RequestContext requestContext, SerializationManager serializationManager);

    void stop();
}
