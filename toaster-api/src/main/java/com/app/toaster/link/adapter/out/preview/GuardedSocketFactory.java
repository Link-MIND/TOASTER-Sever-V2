package com.app.toaster.link.adapter.out.preview;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.function.Predicate;
import javax.net.SocketFactory;

/**
 * 소켓이 실제로 연결되는 순간에 그 IP 를 검사한다 (SSRF 방지).
 *
 * <p>"DNS 조회 → 검사 → 접속" 을 따로 하면 그 사이에 DNS 답이 바뀌는 틈(DNS rebinding)이 생기고,
 * OkHttp 는 IP 를 직접 쓴 URL 에는 {@code Dns} 를 부르지 않는다. 연결 직전의 주소를 보면 둘 다 막힌다.
 * https 도 이 소켓 위에 TLS 를 얹으므로 같이 막힌다.
 */
final class GuardedSocketFactory extends SocketFactory {

    private final Predicate<InetSocketAddress> allowed;

    GuardedSocketFactory(Predicate<InetSocketAddress> allowed) {
        this.allowed = allowed;
    }

    @Override
    public Socket createSocket() {
        return new GuardedSocket(allowed);
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        Socket socket = createSocket();
        socket.connect(new InetSocketAddress(host, port));
        return socket;
    }

    @Override
    public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
        Socket socket = createSocket();
        socket.bind(new InetSocketAddress(localHost, localPort));
        socket.connect(new InetSocketAddress(host, port));
        return socket;
    }

    @Override
    public Socket createSocket(InetAddress host, int port) throws IOException {
        Socket socket = createSocket();
        socket.connect(new InetSocketAddress(host, port));
        return socket;
    }

    @Override
    public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
        Socket socket = createSocket();
        socket.bind(new InetSocketAddress(localAddress, localPort));
        socket.connect(new InetSocketAddress(address, port));
        return socket;
    }

    /** 허용되지 않은 주소로 연결하려 함 */
    static final class BlockedAddressException extends SocketException {

        BlockedAddressException(SocketAddress endpoint) {
            // IP:포트만 (호스트 이름은 사용자가 넣은 URL 의 일부라 남기지 않는다)
            super("blocked non-public address: " + describe(endpoint));
        }

        private static String describe(SocketAddress endpoint) {
            if (endpoint instanceof InetSocketAddress address && !address.isUnresolved()) {
                return address.getAddress().getHostAddress() + ":" + address.getPort();
            }
            return "unresolved";
        }
    }

    private static final class GuardedSocket extends Socket {

        private final Predicate<InetSocketAddress> allowed;

        GuardedSocket(Predicate<InetSocketAddress> allowed) {
            this.allowed = allowed;
        }

        @Override
        public void connect(SocketAddress endpoint, int timeout) throws IOException {
            // Socket.connect(endpoint) 도 여기로 온다
            if (!(endpoint instanceof InetSocketAddress address) || address.isUnresolved() || !allowed.test(address)) {
                close();
                throw new BlockedAddressException(endpoint);
            }
            super.connect(endpoint, timeout);
        }
    }
}
