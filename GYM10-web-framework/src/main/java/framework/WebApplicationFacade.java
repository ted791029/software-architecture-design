package framework;

import framework.converter.BooleanConverter;
import framework.converter.IntegerConverter;
import framework.converter.LongConverter;
import framework.converter.StringConverter;
import framework.core.ExceptionResponseHandler;
import framework.core.RequestContext;
import framework.core.WebApplication;
import framework.core.ioc.IOCContainer;
import framework.core.router.ArgumentResolver;
import framework.core.router.Router;
import framework.core.router.TypeConverter;
import framework.core.serialization.DeserializerRegistry;
import framework.core.serialization.SerializationManager;
import framework.core.serialization.SerializerRegistry;
import framework.core.server.HTTPServerEngine;
import framework.exceptionhandle.InternalServerErrorHandler;
import framework.exceptionhandle.MethodNotAllowedHandler;
import framework.exceptionhandle.NotFoundHandler;
import framework.plugins.db.JdbcTemplate;
import framework.plugins.proxy.JDKDynamicProxyAnnotationAdapter;
import framework.plugins.proxy.JDKDynamicProxyComponentAdapter;
import framework.plugins.serialization.ObjectMapperAdapter;
import framework.plugins.serialization.TextPlainAdapter;
import framework.plugins.serialization.XmlMapperAdapter;
import framework.resolver.HTTPRequestResolver;
import framework.resolver.PathVariableResolver;
import framework.resolver.RequestBodyResolver;
import framework.resolver.RequestHeaderResolver;
import framework.resolver.RequestParamResolver;
import framework.scanner.configurers.ArgumentResolverConfigurer;
import framework.scanner.configurers.ComponentConfigurer;
import framework.scanner.configurers.ExceptionHandlerConfigurer;
import framework.scanner.configurers.RouterConfigurer;
import framework.scanner.configurers.SerializationConfigurer;
import framework.scanner.configurers.TypeConverterConfigurer;
import framework.scanner.core.ClassScanner;
import framework.scanner.core.ConfigurerManager;
import framework.scanner.core.DefaultApplicationScanner;
import framework.scanner.core.ParserManager;
import framework.scanner.parsers.ArgumentResolverParser;
import framework.scanner.parsers.ComponentParser;
import framework.scanner.parsers.ExceptionHandlerParser;
import framework.scanner.parsers.RouterParser;
import framework.scanner.parsers.SerializationParser;
import framework.scanner.parsers.TypeConverterParser;
import framework.scanner.util.AnnotationProxy;
import framework.scanner.util.AnnotationTypeMappingsCache;
import framework.scanner.util.AnnotationUtils;

import javax.sql.DataSource;

/**
 * 框架門面：把 IoC 容器、路由、序列化、異常處理、掃描器的組裝細節收在一處，
 * 開發者只需面對 register / add / scan / start 幾項操作。
 */
public class WebApplicationFacade {
    private final IOCContainer iocContainer = new IOCContainer();
    private WebApplication webApplication;
    private Router router;
    private ExceptionResponseHandler exceptionResponseHandler;
    private ClassScanner classScanner;

    public WebApplicationFacade(HTTPServerEngine httpServerEngine) {
        init(httpServerEngine);
    }

    public void start() {
        webApplication.start();
    }

    public void stop() {
        webApplication.stop();
    }

  
    public void scan(String packageName) {
        classScanner.setPackageName(packageName);
        webApplication.scan();
    }
    
    public void registerInstance(Class<?> clazz, Object instance) {
        iocContainer.registerInstance(clazz, instance);
    }

    public JdbcTemplate registerDataSource(DataSource dataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        iocContainer.registerInstance(JdbcTemplate.class, jdbcTemplate);
        return jdbcTemplate;
    }

    private void init(HTTPServerEngine httpServerEngine) {
        iocContainerInit();
        webApplicationInit(httpServerEngine);
    }

    private void iocContainerInit() {
        
        iocContainer.register(RequestContext.class);
        iocContainer.register(SerializerRegistry.class);
        iocContainer.register(DeserializerRegistry.class);
        iocContainer.register(SerializationManager.class);
        iocContainer.register(Router.class);
        iocContainer.register(ClassScanner.class);
        iocContainer.register(DefaultApplicationScanner.class);
        iocContainer.setComponentProxy(new JDKDynamicProxyComponentAdapter());

        annotationUtilsInit();
        parserManagerInit();
        exceptionResponseHandlerInit();
        serializersInit();
        deserializersInit();
        typeConvertersInit();
        argumentResolversInit();
        configurerManagerInit();

        this.router = iocContainer.getComponent(Router.class);
        this.classScanner = iocContainer.getComponent(ClassScanner.class);
    }

    private void parserManagerInit() {
        iocContainer.register(ComponentParser.class);
        iocContainer.register(SerializationParser.class);
        iocContainer.register(ExceptionHandlerParser.class);
        iocContainer.register(TypeConverterParser.class);
        iocContainer.register(ArgumentResolverParser.class);
        iocContainer.register(RouterParser.class);

        iocContainer.registerInstance(ParserManager.class, new ParserManager(
                iocContainer.getComponent(ComponentParser.class),
                iocContainer.getComponent(SerializationParser.class),
                iocContainer.getComponent(ExceptionHandlerParser.class),
                iocContainer.getComponent(TypeConverterParser.class),
                iocContainer.getComponent(ArgumentResolverParser.class),
                iocContainer.getComponent(RouterParser.class)));
    }

    
    private void configurerManagerInit() {
        iocContainer.register(ComponentConfigurer.class);
        iocContainer.register(SerializationConfigurer.class);
        iocContainer.register(ExceptionHandlerConfigurer.class);
        iocContainer.register(TypeConverterConfigurer.class);
        iocContainer.register(ArgumentResolverConfigurer.class);
        iocContainer.register(RouterConfigurer.class);

        iocContainer.registerInstance(ConfigurerManager.class, new ConfigurerManager(
                iocContainer.getComponent(ComponentConfigurer.class),
                iocContainer.getComponent(SerializationConfigurer.class),
                iocContainer.getComponent(ExceptionHandlerConfigurer.class),
                iocContainer.getComponent(TypeConverterConfigurer.class),
                iocContainer.getComponent(ArgumentResolverConfigurer.class),
                iocContainer.getComponent(RouterConfigurer.class)));
    }

    /**
     * 內建三環只認領框架自身的例外，開發者擴充的處理器一律接在其後。
     */
    private void exceptionResponseHandlerInit() {
        iocContainer.register(NotFoundHandler.class);
        iocContainer.register(MethodNotAllowedHandler.class);
        iocContainer.register(InternalServerErrorHandler.class);

        NotFoundHandler notFoundHandler = iocContainer.getComponent(NotFoundHandler.class);
        MethodNotAllowedHandler methodNotAllowedHandler = iocContainer.getComponent(MethodNotAllowedHandler.class);
        InternalServerErrorHandler internalServerErrorHandler = iocContainer.getComponent(InternalServerErrorHandler.class);
        notFoundHandler.add(methodNotAllowedHandler);
        methodNotAllowedHandler.add(internalServerErrorHandler);

        exceptionResponseHandler = notFoundHandler;
        iocContainer.registerInstance(ExceptionResponseHandler.class, exceptionResponseHandler);
    }

    private void serializersInit() {
        iocContainer.register(ObjectMapperAdapter.class);
        iocContainer.register(TextPlainAdapter.class);
        iocContainer.register(XmlMapperAdapter.class);

        SerializerRegistry serializerRegistry = iocContainer.getComponent(SerializerRegistry.class);
        serializerRegistry.register("application/json", iocContainer.getComponent(ObjectMapperAdapter.class));
        serializerRegistry.register("text/plain", iocContainer.getComponent(TextPlainAdapter.class));
        serializerRegistry.register("application/xml", iocContainer.getComponent(XmlMapperAdapter.class));
        serializerRegistry.register("text/xml", iocContainer.getComponent(XmlMapperAdapter.class));
    }

    private void deserializersInit() {
        iocContainer.register(ObjectMapperAdapter.class);
        iocContainer.register(TextPlainAdapter.class);
        iocContainer.register(XmlMapperAdapter.class);

        DeserializerRegistry deserializerRegistry = iocContainer.getComponent(DeserializerRegistry.class);
        deserializerRegistry.register("application/json", iocContainer.getComponent(ObjectMapperAdapter.class));
        deserializerRegistry.register("text/plain", iocContainer.getComponent(TextPlainAdapter.class));
        deserializerRegistry.register("application/xml", iocContainer.getComponent(XmlMapperAdapter.class));
        deserializerRegistry.register("text/xml", iocContainer.getComponent(XmlMapperAdapter.class));
    }

   
    private void typeConvertersInit() {
        iocContainer.register(StringConverter.class);
        iocContainer.register(IntegerConverter.class);
        iocContainer.register(LongConverter.class);
        iocContainer.register(BooleanConverter.class);

        StringConverter stringConverter = iocContainer.getComponent(StringConverter.class);
        IntegerConverter integerConverter = iocContainer.getComponent(IntegerConverter.class);
        LongConverter longConverter = iocContainer.getComponent(LongConverter.class);
        BooleanConverter booleanConverter = iocContainer.getComponent(BooleanConverter.class);

        stringConverter.add(integerConverter);
        integerConverter.add(longConverter);
        longConverter.add(booleanConverter);


        TypeConverter typeConverter = stringConverter;
        iocContainer.registerInstance(TypeConverter.class, typeConverter);
    }

    
    private void argumentResolversInit() {
        iocContainer.register(HTTPRequestResolver.class);
        iocContainer.register(RequestBodyResolver.class);
        iocContainer.register(PathVariableResolver.class);
        iocContainer.register(RequestHeaderResolver.class);
        iocContainer.register(RequestParamResolver.class);

        TypeConverter typeConverter = iocContainer.getComponent(TypeConverter.class);
        HTTPRequestResolver httpRequestResolver = iocContainer.getComponent(HTTPRequestResolver.class);
        RequestBodyResolver requestBodyResolver = iocContainer.getComponent(RequestBodyResolver.class);
        PathVariableResolver pathVariableResolver = iocContainer.getComponent(PathVariableResolver.class);
        RequestHeaderResolver requestHeaderResolver = iocContainer.getComponent(RequestHeaderResolver.class);
        RequestParamResolver requestParamResolver = iocContainer.getComponent(RequestParamResolver.class);

        httpRequestResolver.setTypeConverter(typeConverter);
        requestBodyResolver.setTypeConverter(typeConverter);
        pathVariableResolver.setTypeConverter(typeConverter);
        requestHeaderResolver.setTypeConverter(typeConverter);
        requestParamResolver.setTypeConverter(typeConverter);

        httpRequestResolver.add(requestBodyResolver);
        requestBodyResolver.add(pathVariableResolver);
        pathVariableResolver.add(requestHeaderResolver);
        requestHeaderResolver.add(requestParamResolver);

        ArgumentResolver argumentResolver = httpRequestResolver;
        iocContainer.registerInstance(ArgumentResolver.class, argumentResolver);
    }

    private void annotationUtilsInit() {
        iocContainer.register(AnnotationUtils.class);
        iocContainer.register(AnnotationTypeMappingsCache.class);
        iocContainer.registerInstance(AnnotationProxy.class, new JDKDynamicProxyAnnotationAdapter());
    }

 
    private void webApplicationInit(HTTPServerEngine httpServerEngine) {
        iocContainer.registerInstance(HTTPServerEngine.class, httpServerEngine);
        iocContainer.register(WebApplication.class);
        webApplication = iocContainer.getComponent(WebApplication.class);
    }
}
