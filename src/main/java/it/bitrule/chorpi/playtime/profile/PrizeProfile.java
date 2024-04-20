package it.bitrule.chorpi.playtime.profile;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

@RequiredArgsConstructor @Data
public final class PrizeProfile implements IModel {

    /**
     * The identifier of the profile
     */
    private final @NonNull String identifier;
    /**
     * The prizes claimed
     */
    @SerializedName("rewards-claimed")
    private final @NonNull Map<UUID, String> rewardsClaimed = new HashMap<>();

    /**
     * The seconds played
     */
    private long secondsPlayed = 0L;

    public long getSecondsPlayed(@NonNull Instant timestampJoined) {
        return this.secondsPlayed + Duration.between(timestampJoined, Instant.now()).getSeconds();
    }

    /**
     * Update the seconds played of the profile
     *
     * @param timestampJoined the timestamp joined
     */
    public void updateSecondsPlayed(@NonNull Instant timestampJoined) {
        this.secondsPlayed += Duration.between(timestampJoined, Instant.now()).getSeconds();

        System.out.println("Seconds played: " + this.secondsPlayed);
    }
}