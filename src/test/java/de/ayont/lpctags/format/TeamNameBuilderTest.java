package de.ayont.lpctags.format;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class TeamNameBuilderTest {

    private static final UUID UUID_A = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID UUID_B = UUID.fromString("00000000-0000-0000-0000-000000000002");

    @Test
    void higherWeightSortsBeforeLowerWeight() {
        String owner = TeamNameBuilder.build(UUID_A, "Zoe", 1000, true);
        String vip = TeamNameBuilder.build(UUID_B, "Alex", 100, true);
        String player = TeamNameBuilder.build(UUID_B, "Aaron", 0, true);
        String negative = TeamNameBuilder.build(UUID_B, "AAA", -50, true);

        assertTrue(owner.compareTo(vip) < 0, owner + " should sort before " + vip);
        assertTrue(vip.compareTo(player) < 0, vip + " should sort before " + player);
        assertTrue(player.compareTo(negative) < 0, player + " should sort before " + negative);
    }

    @Test
    void equalWeightSortsAlphabeticallyByName() {
        String alice = TeamNameBuilder.build(UUID_B, "Alice", 50, true);
        String bob = TeamNameBuilder.build(UUID_A, "Bob", 50, true);
        assertTrue(alice.compareTo(bob) < 0, alice + " should sort before " + bob);
    }

    @Test
    void disabledWeightSortingFallsBackToAlphabetical() {
        String aliceLow = TeamNameBuilder.build(UUID_A, "Alice", 1, false);
        String zoeHigh = TeamNameBuilder.build(UUID_B, "Zoe", 999, false);
        assertTrue(aliceLow.compareTo(zoeHigh) < 0);
    }

    @Test
    void sanitizesBedrockNamesAndIdentifiesManagedPrefix() {
        String bedrock = TeamNameBuilder.build(UUID_A, ".Bedrock Player!", 10, true);
        assertTrue(TeamNameBuilder.isManagedTeamName(bedrock));
        assertTrue(bedrock.matches("[a-z0-9_]+"), "Unexpected characters in " + bedrock);
        assertFalse(TeamNameBuilder.isManagedTeamName("vanilla_team"));
        assertFalse(TeamNameBuilder.isManagedTeamName(null));
    }
}
