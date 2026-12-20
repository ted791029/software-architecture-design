package framework.scanner.util;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;

public class AnnotationUtils {
    private final AnnotationTypeMappingsCache cache;
    private AnnotationProxy proxy;
    
    public AnnotationUtils(AnnotationTypeMappingsCache cache, AnnotationProxy proxy) {
        this.proxy = proxy;
        this.cache = cache;
    }

    /**
     * 找出 element 上（含經由組合註解間接標註的）目標註解，並把各層宣告的屬性合併成單一視圖。
     * 好比 {@code @PostMapping(path = "/login")} 上有 {@code @RequestMapping(method = POST)}，
     * 以 RequestMapping 查找會得到 path="/login" 且 method=POST。
     */
    public <A extends Annotation> A findAnnotation(AnnotatedElement element, Class<A> target) {
        MergedAnnotation<A> merged = new MergedAnnotations(element, cache, proxy).get(target);
        return merged == null ? null : merged.synthesize();
    }

    public void setProxy(AnnotationProxy proxy) {
        this.proxy = proxy;
    }
}
