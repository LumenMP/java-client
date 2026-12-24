package dev.lumenmp.client.server;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

public interface ServerService {

    GameServer heartbeat(final GameServer server, final Set<UUID> players);

    void remove(final String name);

    List<GameServer> findAll();

    Optional<GameServer> findServerByPlayer(final UUID player);

    List<UUID> findPlayers(final String name);

    List<UUID> findPlayersByType(final String... types);

    void onChange(final Runnable listener);

    void onPlayersChange(final Consumer<String> listener);
}
