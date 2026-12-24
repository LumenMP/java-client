package dev.lumenmp.client.server;

import dev.lumenmp.client.cache.InvalidatingCache;
import dev.lumenmp.client.call.Calls;
import dev.lumenmp.common.identifier.Identifiable;
import retrofit2.Call;
import retrofit2.Retrofit;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class ServerServiceImpl implements ServerService {

    private final ServerAPI api;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private final List<Consumer<String>> playersListeners = new CopyOnWriteArrayList<>();
    private final InvalidatingCache<String, CachedPlayers<String>> players;
    private final InvalidatingCache<Set<String>, CachedPlayers<Set<String>>> playersByType;
    private final InvalidatingCache<UUID, PlayerServer> serversByPlayer;

    public ServerServiceImpl(final Retrofit retrofit, final Duration playersCacheDuration) {
        this.api = retrofit.create(ServerAPI.class);
        this.players = new InvalidatingCache<>(playersCacheDuration);
        this.playersByType = new InvalidatingCache<>(playersCacheDuration);
        this.serversByPlayer = new InvalidatingCache<>(playersCacheDuration);
    }

    @Override
    public GameServer heartbeat(final GameServer server, final Set<UUID> players) {
        try {
            return Calls.executeRequired(this.api.heartbeat(
                    server.name(),
                    new GameServerHeartbeatRequest(server.type(), server.host(), server.port(), players)));
        } finally {
            this.invalidatePlayers(server.name());
        }
    }

    @Override
    public void remove(final String name) {
        try {
            Calls.execute(this.api.remove(name));
        } finally {
            this.invalidatePlayers(name);
        }
    }

    @Override
    public List<GameServer> findAll() {
        return Calls.executeRequired(this.api.findAll());
    }

    @Override
    public Optional<GameServer> findServerByPlayer(final UUID player) {
        final PlayerServer cached = this.serversByPlayer.find(player);
        if (cached != null) {
            return cached.server();
        }

        final long version = this.serversByPlayer.version();
        final Optional<GameServer> found = Optional.ofNullable(Calls.execute(this.api.findServerByPlayer(player)));
        this.serversByPlayer.insert(new PlayerServer(player, found), version);
        return found;
    }

    @Override
    public List<UUID> findPlayers(final String name) {
        return this.findPlayers(this.players, name, () -> this.api.findPlayers(name));
    }

    @Override
    public List<UUID> findPlayersByType(final String... types) {
        final Set<String> key = Set.copyOf(Arrays.asList(types));
        if (key.isEmpty()) {
            return List.of();
        }
        return this.findPlayers(this.playersByType, key, () -> this.api.findPlayersByType(key));
    }

    private <K> List<UUID> findPlayers(
            final InvalidatingCache<K, CachedPlayers<K>> cache, final K key, final Supplier<Call<List<UUID>>> call) {
        final CachedPlayers<K> cached = cache.find(key);
        if (cached != null) {
            return cached.players();
        }

        final long version = cache.version();
        final List<UUID> found = List.copyOf(Calls.executeRequired(call.get()));
        cache.insert(new CachedPlayers<>(key, found), version);
        return found;
    }

    private void invalidatePlayers(final String name) {
        this.players.invalidate(name);
        this.playersByType.clear();
        this.serversByPlayer.clear();
    }

    @Override
    public void onChange(final Runnable listener) {
        this.listeners.add(listener);
    }

    @Override
    public void onPlayersChange(final Consumer<String> listener) {
        this.playersListeners.add(listener);
    }

    public void notifyChange() {
        this.playersByType.clear();
        this.serversByPlayer.clear();
        this.listeners.forEach(Runnable::run);
    }

    public void notifyPlayersChange(final String name) {
        this.invalidatePlayers(name);
        this.playersListeners.forEach(listener -> listener.accept(name));
    }

    public void invalidateAllPlayers() {
        this.players.clear();
        this.playersByType.clear();
        this.serversByPlayer.clear();
    }

    private record CachedPlayers<K>(K id, List<UUID> players) implements Identifiable<K> {}

    private record PlayerServer(UUID id, Optional<GameServer> server) implements Identifiable<UUID> {}
}
