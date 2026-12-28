package org.mcaccess.minecraftaccess.test_utils;

import net.minecraft.client.Minecraft;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

/**
 * Reusable mock Minecraft Client for testing.
 * Based on Mockito, we can make use of Mockito's techniques,
 * but with this additional layer of wrap, we can easily write and reuse our own custom logic.
 */
public class MockMinecraftClientWrapper {
    private final Minecraft mockitoClient;

    public MockMinecraftClientWrapper() {
        mockitoClient = mock(Minecraft.class);

        lenient().doAnswer((i) -> {
            // assign screen param to desired field to simulate real behavior
            mockitoClient.gui.setScreen(i.getArgument(0));
            return null;
        }).when(mockitoClient).gui.setScreen(any());
    }

    public Minecraft mockito() {
        return mockitoClient;
    }
}
