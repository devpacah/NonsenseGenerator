package com.NonSenseGenerator.desktop;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.assertj.core.api.Assertions.assertThat;

class DesktopLauncherTest {

    @Test
    void takesAnotherPortWhenThePreferredOneIsBusy() throws IOException {
        int free = DesktopLauncher.freePort(0);
        assertThat(DesktopLauncher.freePort(free)).isEqualTo(free);

        try (ServerSocket busy = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            assertThat(DesktopLauncher.freePort(busy.getLocalPort())).isPositive().isNotEqualTo(busy.getLocalPort());
        }
    }
}
