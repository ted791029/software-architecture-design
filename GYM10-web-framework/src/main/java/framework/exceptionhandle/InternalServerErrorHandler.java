package framework.exceptionhandle;

import framework.core.ExceptionResponseHandler;
import framework.core.exception.HandlerExecutionException;
import framework.core.exception.UnsupportedMediaTypeException;
import framework.core.http.HTTPResponse;

/**
 * 只認領框架自身的執行期例外。其餘未被認領的例外，由責任鏈尾端的預設行為回應 500，
 * 於是開發者擴充的 400 / 401 / 403 處理器接在此環之後仍然可達。
 */
public class InternalServerErrorHandler extends ExceptionResponseHandler {
    public InternalServerErrorHandler() {
        this(null);
    }

    public InternalServerErrorHandler(ExceptionResponseHandler next) {
        super("500", next);
        add(HandlerExecutionException.class);
        add(UnsupportedMediaTypeException.class);
    }

    @Override
    protected HTTPResponse handling(Exception e) {
        return buildResponse(e);
    }
}
