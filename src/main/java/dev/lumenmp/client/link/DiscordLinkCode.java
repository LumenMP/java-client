package dev.lumenmp.client.link;

import java.time.Instant;

public record DiscordLinkCode(String code, Instant expiresAt) {}
