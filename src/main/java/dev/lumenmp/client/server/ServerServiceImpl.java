package dev.lumenmp.client.server;

import dev.lumenmp.client.call.Calls;
import retrofit2.Retrofit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class ServerServiceImpl implements ServerService {

    private final ServerAPI api;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public ServerServiceImpl(final Retrofit retrofit) {
        this.api = retrofit.create(ServerAPI.class);
    }

    @Override
    public GameServer heartbeat(final GameServer server) {
        return Calls.executeRequired(this.api.heartbeat(
                server.name(), new GameServerHeartbeatRequest(server.type(), server.host(), server.port())));
    }

    @Override
    public void remove(final String name) {
        Calls.execute(this.api.remove(name));
    }

    @Override
    public List<GameServer> findAll() {
        return Calls.executeRequired(this.api.findAll());
    }

    @Override
    public void onChange(final Runnable listener) {
        this.listeners.add(listener);
    }

    public void notifyChange() {
        this.listeners.forEach(Runnable::run);
    }
}
