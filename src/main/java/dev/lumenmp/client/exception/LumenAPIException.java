package dev.lumenmp.client.exception;

import java.util.Optional;

public final class LumenAPIException extends LumenException {

    private final int status;
    private final String code;

    public LumenAPIException(final String message, final int status, final String code) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int status() {
        return this.status;
    }

    public Optional<String> code() {
        return Optional.ofNullable(this.code);
    }
}
