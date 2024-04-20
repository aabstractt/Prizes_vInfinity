package it.bitrule.chorpi.playtime.registry;

import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import lombok.Getter;
import lombok.NonNull;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class ProfileRegistry {

    @Getter private final static @NonNull ProfileRegistry instance = new ProfileRegistry();

    private final @NonNull Map<String, PrizeProfile> profiles = new ConcurrentHashMap<>();
    private final @NonNull Map<String, Instant> timestampsJoined = new ConcurrentHashMap<>();

    /**
     * Clear the cache of all profiles
     */
    public void unloadAll() {
        this.profiles.clear();
        this.timestampsJoined.clear();
    }

    /**
     * Register a new profile
     *
     * @param profile the profile to register
     */
    public void registerNewProfile(@NonNull PrizeProfile profile) {
        this.profiles.put(profile.getIdentifier(), profile);

        this.timestampsJoined.put(profile.getIdentifier(), Instant.now());
    }

    /**
     * Unload the cache of a profile
     *
     * @param identifier the identifier of the profile
     */
    public void unloadProfile(@NonNull String identifier) {
        this.profiles.remove(identifier);
        this.timestampsJoined.remove(identifier);
    }

    /**
     * Get a profile by identifier
     *
     * @param identifier the identifier of the profile
     * @return the profile
     */
    public @NonNull Optional<PrizeProfile> getUnsafeProfile(@NonNull String identifier) {
        return Optional.ofNullable(this.profiles.get(identifier));
    }

    /**
     * Get timestamp joined of a player
     *
     * @param identifier the identifier of the player
     * @return the timestamp joined
     */
    public @NonNull Optional<Instant> getUnsafeTimestampJoined(@NonNull String identifier) {
        return Optional.ofNullable(this.timestampsJoined.get(identifier));
    }
}