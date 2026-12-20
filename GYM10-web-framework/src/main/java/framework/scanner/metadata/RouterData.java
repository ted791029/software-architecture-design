package framework.scanner.metadata;

import java.util.ArrayList;
import java.util.List;

public class RouterData {
    private final Class<?> clazz;
    private String classPath = "";
    private String classProduces = "";
    private boolean responseBody = false;
    private final List<RouterMethodData> methodDatas = new ArrayList<>();

    public RouterData(Class<?> clazz) {
        this.clazz = clazz;
    }

    public void add(RouterMethodData methodData) {
        methodDatas.add(methodData);
    }

    public Class<?> getClazz() {
        return clazz;
    }

    public String getClassPath() {
        return classPath;
    }

    public void setClassPath(String classPath) {
        this.classPath = classPath == null ? "" : classPath;
    }

    public String getClassProduces() {
        return classProduces;
    }

    public void setClassProduces(String classProduces) {
        this.classProduces = classProduces == null ? "" : classProduces;
    }

    public boolean isResponseBody() {
        return responseBody;
    }

    public void setResponseBody(boolean responseBody) {
        this.responseBody = responseBody;
    }

    public List<RouterMethodData> getMethodDatas() {
        return methodDatas;
    }
}
