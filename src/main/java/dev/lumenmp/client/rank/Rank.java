package dev.lumenmp.client.rank;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public record Rank(UUID id, UUID source, UUID owner, String rankType, Duration duration, Instant grantedAt) {}
