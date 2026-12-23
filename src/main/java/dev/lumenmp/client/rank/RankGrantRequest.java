package dev.lumenmp.client.rank;

import java.time.Duration;
import java.util.UUID;

record RankGrantRequest(UUID source, UUID owner, String rankType, Duration duration) {}
