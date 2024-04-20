package it.bitrule.chorpi.playtime.profile;

import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor @Data
public final class PrizeProfile implements IModel {

    private final @NonNull String identifier;
    private final @NonNull List<String> prizesClaimed = new ArrayList<>();

    private long secondsPlayed = 0L;

    /**
     * Apply the seconds played to the profile
     *
     * @param timestampJoined the timestamp joined
     */
    public void applySecondsPlayed(@NonNull Instant timestampJoined) {
        this.secondsPlayed += Duration.between(timestampJoined, Instant.now()).getSeconds();
    }
}