package dev.lumenmp.client.event;

public interface EventHandler {

    void onConnected();

    void onDisconnected();

    void onEvent(final String type, final String subject);
}
