package framework.core.http;

public class HTTPVersion {
   
    public static final HTTPVersion HTTP_1_1 = new HTTPVersion(1, 1);

    private final int majorVersion;
    private final int minorVersion;

    public HTTPVersion(int majorVersion, int minorVersion) {
        this.majorVersion = majorVersion;
        this.minorVersion = minorVersion;
    }

    public int getMajorVersion() {
        return majorVersion;
    }

    public int getMinorVersion() {
        return minorVersion;
    }

    @Override
    public String toString() {
        return "HTTP/" + majorVersion + "." + minorVersion;
    }
}
