package com.github.farzan6118.common.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Optional;

@Getter
@AllArgsConstructor
public enum EntityStatus {
    UNINITIALIZED(0, "entity.status.uninitialized"),
    ACTIVE(1, "entity.status.active"),
    INACTIVE(2, "entity.status.inactive"),
    DELETED(3, "entity.status.deleted");

    private final int id;
    private final String messageKey;

    public static Optional<EntityStatus> findById(int id) {
        for (EntityStatus status : values()) {
            if (status.id == id) {
                return Optional.of(status);
            }
        }
        return Optional.empty();
    }
}
