package it.bitrule.chorpi.playtime.profile;

import com.google.gson.annotations.SerializedName;
import it.bitrule.miwiklark.common.repository.model.IModel;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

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
    private final @NonNull List<String> rewardsClaimed = new ArrayList<>();

    /**
     * The seconds played
     */
    private long secondsPlayed = 0L;
}