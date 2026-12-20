package framework.scanner.core;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class ClassScanner {

    public static final String DEFAULT_PACKAGE = "app";

    private static final String CLASS_SUFFIX = ".class";

    private String packageName = DEFAULT_PACKAGE;

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        if (packageName == null || packageName.isBlank()) {
            throw new IllegalArgumentException("Scan package name must not be blank");
        }
        this.packageName = packageName.trim();
    }

    public List<Class<?>> scan() {
        List<Class<?>> clazzs = new ArrayList<>();
        try {
            Enumeration<URL> resources = getResources();
            while (resources.hasMoreElements()) {
                loop(clazzs, packageName, getFiles(resources.nextElement()));
            }
        } catch (IOException | URISyntaxException | ClassNotFoundException e) {
            throw new IllegalStateException("Cannot scan package \"" + packageName + "\"", e);
        }
        return clazzs;
    }

    private Enumeration<URL> getResources() throws IOException {
        String path = packageName.replace('.', '/');
        return classLoader().getResources(path);
    }

    private File[] getFiles(URL resource) throws URISyntaxException {
        if (!"file".equals(resource.getProtocol())) {
            return new File[0];
        }
        File[] files = new File(resource.toURI()).listFiles();
        return files == null ? new File[0] : files;
    }

    private void loop(List<Class<?>> clazzs, String currentPackage, File[] files) throws ClassNotFoundException {
        for (File file : files) {
            if (file.isDirectory()) {
                File[] childFiles = file.listFiles();
                if (childFiles != null) {
                    loop(clazzs, currentPackage + "." + file.getName(), childFiles);
                }
            } else if (file.getName().endsWith(CLASS_SUFFIX)) {
                clazzs.add(getClass(currentPackage, file));
            }
        }
    }

    private Class<?> getClass(String currentPackage, File file) throws ClassNotFoundException {
        String fileName = file.getName();
        String className = currentPackage + "."
                + fileName.substring(0, fileName.length() - CLASS_SUFFIX.length());
        return Class.forName(className, false, classLoader());
    }

    private static ClassLoader classLoader() {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        return classLoader == null ? ClassScanner.class.getClassLoader() : classLoader;
    }
}
