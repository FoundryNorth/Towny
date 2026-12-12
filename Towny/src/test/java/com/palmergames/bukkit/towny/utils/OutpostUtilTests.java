package com.palmergames.bukkit.towny.utils;

import com.palmergames.bukkit.towny.TownySettings;
import com.palmergames.bukkit.towny.exceptions.TownyException;
import com.palmergames.bukkit.towny.object.Coord;
import com.palmergames.bukkit.towny.object.Resident;
import com.palmergames.bukkit.towny.object.Town;
import com.palmergames.bukkit.towny.object.TownyWorld;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class OutpostUtilTests {
    @Test
    void allowsAnOutpostNearItsOwnTownHomeblock() throws TownyException {
        Town town = mock(Town.class);
        Resident resident = mock(Resident.class);
        TownyWorld world = mock(TownyWorld.class);
        Coord claim = new Coord(-980, -978);
        when(world.getMinDistanceFromOtherTownsHomeBlocks(claim)).thenReturn(13);
        when(world.getMinDistanceFromOtherTownsHomeBlocks(claim, town)).thenReturn(137);
        when(world.getMinDistanceFromOtherTownsPlots(claim, town)).thenReturn(137);

        try (var settings = mockStatic(TownySettings.class)) {
            settings.when(TownySettings::getMinDistanceFromTownHomeblocks).thenReturn(16);
            settings.when(() -> TownySettings.getMaxResidentOutposts(resident)).thenReturn(-1);

            assertTrue(OutpostUtil.OutpostTests(town, resident, world, claim, false));
        }
    }
}
