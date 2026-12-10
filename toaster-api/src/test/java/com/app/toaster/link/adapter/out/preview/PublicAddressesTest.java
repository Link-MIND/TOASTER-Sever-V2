package com.app.toaster.link.adapter.out.preview;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetAddress;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PublicAddressesTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "8.8.8.8", "1.1.1.1", "13.125.98.75", "100.63.255.255", "100.128.0.0", "172.15.255.255", "172.32.0.0",
            "169.253.0.1", "192.0.1.1", "192.169.0.1", "198.17.255.255", "198.20.0.0", "223.255.255.255",
            "2606:4700:4700::1111", "2404:6800:4004:80f::200e", "64:ff9b::808:808", "2002:808:808::1", "::ffff:8.8.8.8"
    })
    void allowsPublicUnicast(String ip) throws UnknownHostException {
        assertThat(PublicAddresses.isPublic(InetAddress.getByName(ip))).as(ip).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // IPv4
            "0.0.0.0", "0.1.2.3", "10.0.0.1", "100.64.0.1", "100.127.255.255", "127.0.0.1", "127.255.255.254",
            "169.254.169.254", "172.16.0.1", "172.17.0.1", "172.31.37.123", "192.0.0.1", "192.0.2.1", "192.168.0.1",
            "198.18.0.1", "198.19.255.255", "198.51.100.1", "203.0.113.1", "224.0.0.1", "239.255.255.250",
            "240.0.0.1", "255.255.255.255",
            // IPv6
            "::", "::1", "fd00:ec2::254", "fc00::1", "fe80::1", "fec0::1", "ff02::1", "2001:db8::1", "2001::1",
            "::ffff:127.0.0.1", "::ffff:169.254.169.254", "::127.0.0.1", "::10.0.0.1",
            "64:ff9b::7f00:1", "64:ff9b::a9fe:a9fe", "64:ff9b:1::808:808", "2002:7f00:1::1", "2002:a9fe:a9fe::1"
    })
    void blocksEverythingElse(String ip) throws UnknownHostException {
        assertThat(PublicAddresses.isPublic(InetAddress.getByName(ip))).as(ip).isFalse();
    }
}
