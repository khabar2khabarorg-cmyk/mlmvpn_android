package hev.htproxy

/**
 * JNI contract provided by the upstream hev-socks5-tunnel Android build.
 * The native library runs the TUN-to-SOCKS5 bridge on its own worker thread.
 */
class TProxyService {
    external fun TProxyStartService(configPath: String, tunFd: Int): Boolean
    external fun TProxyStopService(): Boolean
    external fun TProxyIsRunning(): Boolean
    external fun TProxyGetStats(): LongArray
}
