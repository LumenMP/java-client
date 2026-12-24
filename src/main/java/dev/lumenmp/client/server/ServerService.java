package dev.lumenmp.client.server;

import java.util.List;

public interface ServerService {

    GameServer heartbeat(final GameServer server);

    void remove(final String name);

    List<GameServer> findAll();

    void onChange(final Runnable listener);
}
