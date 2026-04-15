package com.campolead.security;

import java.util.UUID;
import lombok.Value;

@Value
public class AccessContext {
    UUID userId;
    UUID tenantId;
}
