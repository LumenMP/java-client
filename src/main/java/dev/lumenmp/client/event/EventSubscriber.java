package dev.lumenmp.client.event;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.net.URI;
import java.time.Duration;

public final class EventSubscriber implements AutoCloseable {

    private static final System.Logger LOGGER = System.getLogger(EventSubscriber.class.getName());

    private static final String CHANNEL_PREFIX = "events:";
    private static final Duration RETRY_DELAY = Duration.ofSeconds(2);

    private final URI uri;
    private final EventHandler handler;
    private final Thread thread;

    private volatile boolean closed;
    private volatile Jedis connection;

    private boolean failing;

    public EventSubscriber(final URI uri, final EventHandler handler) {
        this.uri = uri;
        this.handler = handler;
        this.thread = Thread.ofPlatform().name("lumen-events").daemon().unstarted(this::run);
    }

    public void start() {
        this.thread.start();
    }

    @Override
    public void close() {
        this.closed = true;
        this.thread.interrupt();
        final Jedis current = this.connection;
        if (current != null) {
            current.disconnect();
        }
    }

    private void run() {
        while (!this.closed) {
            try (final Jedis jedis = new Jedis(this.uri)) {
                this.connection = jedis;
                if (!this.closed) {
                    jedis.psubscribe(new Listener(), CHANNEL_PREFIX + "*");
                }
            } catch (final RuntimeException e) {
                this.logFailure(e);
            } finally {
                this.connection = null;
                this.handler.onDisconnected();
            }

            try {
                Thread.sleep(RETRY_DELAY);
            } catch (final InterruptedException _) {
                return;
            }
        }
    }

    private void logFailure(final RuntimeException exception) {
        if (this.closed || this.failing) {
            return;
        }

        this.failing = true;
        LOGGER.log(System.Logger.Level.WARNING, "Redis events unavailable, retrying: {0}", exception.getMessage());
    }

    private void onSubscribed() {
        if (this.failing) {
            this.failing = false;
            LOGGER.log(System.Logger.Level.INFO, "Redis events available again");
        }
        this.handler.onConnected();
    }

    private final class Listener extends JedisPubSub {

        @Override
        public void onPSubscribe(final String pattern, final int subscribedChannels) {
            EventSubscriber.this.onSubscribed();
        }

        @Override
        public void onPMessage(final String pattern, final String channel, final String message) {
            EventSubscriber.this.handler.onEvent(channel.substring(CHANNEL_PREFIX.length()), message);
        }
    }
}
