package net.antiview;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** Version-specific: shows a local message that only you can see. */
final class Chat {
    private Chat() {}

    static void show(LocalPlayer player, Component message) {
        player.displayClientMessage(message, false);
    }
}
