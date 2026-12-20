package framework.scanner.core;

import framework.core.ApplicationScanner;

import java.util.List;
import java.util.Map;


public class DefaultApplicationScanner implements ApplicationScanner {
    private final ClassScanner classScanner;
    private final ParserManager parserManager;
    private final ConfigurerManager configurerManager;

    public DefaultApplicationScanner(ClassScanner classScanner,
                                     ParserManager parserManager,
                                     ConfigurerManager configurerManager) {
        this.classScanner = classScanner;
        this.parserManager = parserManager;
        this.configurerManager = configurerManager;
    }

    @Override
    public void scan() {
        List<Class<?>> clazzs = classScanner.scan();
        Map<Class<?>, List<?>> datas = parserManager.parse(clazzs);
        configurerManager.configure(datas);
    }
}
