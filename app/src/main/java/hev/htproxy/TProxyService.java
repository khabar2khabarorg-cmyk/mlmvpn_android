package hev.htproxy;

/**
 * JNI entry points matching the upstream hev-socks5-tunnel Android ABI.
 * The upstream library exports static native methods on this exact class.
 */
public final class TProxyService {
    private TProxyService() {}

    static {
        System.loadLibrary("hev-socks5-tunnel");
    }

    public static native boolean TProxyStartService(String configPath, int tunFd);
    public static native boolean TProxyStopService();
    public static native boolean TProxyIsRunning();
    public static native long[] TProxyGetStats();
}
