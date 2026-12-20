package framework.core;

import framework.core.http.HTTPResponse;
import framework.core.http.StatusCode;

import java.util.ArrayList;
import java.util.List;

/**
 * 責任鏈：每一環只認得自己負責的例外型別，其餘往下傳。
 * 走完整條鏈仍無人認領時，回到 [D] 章節的預設行為——500 並以例外訊息作為主體。
 */
public abstract class ExceptionResponseHandler {
    private final List<Class<? extends Exception>> targets = new ArrayList<>();
    private final String statusCode;
    private final String contentType = "text/plain";
    private final String contentEncoding = "UTF-8";
    private ExceptionResponseHandler next;

    protected ExceptionResponseHandler(String statusCode) {
        this.statusCode = statusCode;
    }

    protected ExceptionResponseHandler(String statusCode, ExceptionResponseHandler next) {
        this.statusCode = statusCode;
        this.next = next;
    }

    public void add(Class<? extends Exception> exceptionType) {
        targets.add(exceptionType);
    }

    /**
     * 把另一條鏈接到本鏈尾端。鏈頭因此保持不變，容器中的鏈頭實體也就不會失效。
     */
    public void add(ExceptionResponseHandler handler) {
        if (handler == null) {
            return;
        }
        ExceptionResponseHandler tail = last();
        if (tail == handler) {
            return;
        }
        tail.next = handler;
    }

    public ExceptionResponseHandler last() {
        ExceptionResponseHandler current = this;
        while (current.next != null) {
            current = current.next;
        }
        return current;
    }

    public HTTPResponse handle(Exception e) {
        if (match(e)) {
            return handling(e);
        }
        if (next != null) {
            return next.handle(e);
        }
        return HTTPResponse.internalServerError(message(e));
    }

    public boolean match(Exception e) {
        for (Class<? extends Exception> target : targets) {
            if (target.isInstance(e)) {
                return true;
            }
        }
        return false;
    }

    protected HTTPResponse buildResponse(Exception e) {
        StatusCode code = StatusCode.of(statusCode);
        return HTTPResponse.of(code, message(e));
    }

    protected abstract HTTPResponse handling(Exception e);

    private static String message(Exception e) {
        return e.getMessage() == null ? e.getClass().getName() : e.getMessage();
    }

    public String getContentType() {
        return contentType;
    }

    public String getContentEncoding() {
        return contentEncoding;
    }

    public ExceptionResponseHandler getNext() {
        return next;
    }
}
