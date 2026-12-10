package com.app.toaster.link.adapter.out.preview;

import java.net.InetAddress;

/**
 * 미리보기 수집이 접속해도 되는 주소인가: 인터넷의 공인 유니캐스트 주소만 허용한다.
 *
 * <p>막을 것을 나열하지 않고 허용할 것만 통과시킨다. {@code InetAddress.isSiteLocalAddress()} 등은
 * IPv6 사설망(fc00::/7 — AWS IMDS 의 fd00:ec2::254 포함)이나 100.64/10 같은 범위를 모른다.
 * IPv4 를 품은 IPv6(::ffff:a.b.c.d, ::a.b.c.d, 64:ff9b::/96, 2002::/16)는 안의 IPv4 로 다시 판단한다.
 */
final class PublicAddresses {

    private PublicAddresses() {
    }

    static boolean isPublic(InetAddress address) {
        byte[] b = address.getAddress();
        return b.length == 4 ? isPublicV4(b, 0) : isPublicV6(b);
    }

    private static boolean isPublicV4(byte[] bytes, int offset) {
        int a = bytes[offset] & 0xFF;
        int b = bytes[offset + 1] & 0xFF;
        int c = bytes[offset + 2] & 0xFF;
        if (a == 0 || a == 10 || a == 127 || a >= 224) {             // this network, 사설, loopback, multicast·예약
            return false;
        }
        if (a == 100 && (b & 0xC0) == 64) {                           // 100.64/10 CGNAT
            return false;
        }
        if (a == 169 && b == 254) {                                   // link-local (EC2 IMDS 169.254.169.254)
            return false;
        }
        if (a == 172 && (b & 0xF0) == 16) {                           // 172.16/12 (docker 네트워크 포함)
            return false;
        }
        if (a == 192 && (b == 168 || (b == 0 && (c == 0 || c == 2)))) {   // 192.168/16, 192.0.0/24, 192.0.2/24
            return false;
        }
        if (a == 198 && ((b & 0xFE) == 18 || (b == 51 && c == 100))) {     // 198.18/15 벤치마크, 198.51.100/24
            return false;
        }
        return !(a == 203 && b == 0 && c == 113);                     // 203.0.113/24 문서용
    }

    private static boolean isPublicV6(byte[] b) {
        if (zeros(b, 0, 10) && (b[10] & 0xFF) == 0xFF && (b[11] & 0xFF) == 0xFF) {   // ::ffff:a.b.c.d
            return isPublicV4(b, 12);
        }
        if (zeros(b, 0, 12)) {                                        // ::, ::1, ::a.b.c.d (IPv4 호환)
            return isPublicV4(b, 12);                                  // :: 와 ::1 은 0.0.0.x 라 여기서 거절
        }
        if ((b[0] & 0xFF) == 0x00 && (b[1] & 0xFF) == 0x64 && (b[2] & 0xFF) == 0xFF && (b[3] & 0xFF) == 0x9B) {
            return zeros(b, 4, 12) && isPublicV4(b, 12);              // 64:ff9b::/96 NAT64 (64:ff9b:1::/48 은 거절)
        }
        if ((b[0] & 0xE0) != 0x20) {                                  // 2000::/3 global unicast 만 (fc00::/7, fe80::/10, ff00::/8 등 거절)
            return false;
        }
        if ((b[0] & 0xFF) == 0x20 && (b[1] & 0xFF) == 0x02) {         // 2002::/16 6to4
            return isPublicV4(b, 2);
        }
        if ((b[0] & 0xFF) == 0x20 && (b[1] & 0xFF) == 0x01) {
            boolean teredo = b[2] == 0 && b[3] == 0;                   // 2001::/32
            boolean documentation = (b[2] & 0xFF) == 0x0D && (b[3] & 0xFF) == 0xB8;   // 2001:db8::/32
            return !teredo && !documentation;
        }
        return true;
    }

    private static boolean zeros(byte[] b, int from, int to) {
        for (int i = from; i < to; i++) {
            if (b[i] != 0) {
                return false;
            }
        }
        return true;
    }
}
