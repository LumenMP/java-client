package dev.lumenmp.client.cache;

import dev.lumenmp.common.cache.Cache;
import dev.lumenmp.common.identifier.Identifiable;

import java.time.Duration;

public final class InvalidatingCache<K, V extends Identifiable<K>> {

    private final Duration duration;

    private Cache<K, V> cache;
    private long version;

    public InvalidatingCache(final Duration duration) {
        this.duration = duration;
        this.cache = new Cache<>(duration);
    }

    public synchronized long version() {
        return this.version;
    }

    public synchronized V find(final K key) {
        return this.cache.find(key);
    }

    public synchronized void insert(final V value, final long fetchedVersion) {
        if (this.version != fetchedVersion) {
            return;
        }

        this.cache.purge();
        this.cache.insert(value);
    }

    public synchronized void invalidate(final K key) {
        this.version++;
        if (key != null) {
            this.cache.remove(key);
        }
    }

    public synchronized void clear() {
        this.version++;
        this.cache = new Cache<>(this.duration);
    }
}
