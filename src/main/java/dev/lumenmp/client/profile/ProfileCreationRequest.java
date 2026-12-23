package dev.lumenmp.client.profile;

import java.util.UUID;

record ProfileCreationRequest(UUID uniqueId, String name) {}
