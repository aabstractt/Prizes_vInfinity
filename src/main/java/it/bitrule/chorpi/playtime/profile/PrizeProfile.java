package it.bitrule.chorpi.playtime.profile;

import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class PrizeProfile implements IModel {

    private final @NonNull String identifier;

    private long secondsPlayed = 0L;
}