package com.palmergames.bukkit.towny.event.executors;

import com.palmergames.bukkit.towny.TownySettings;
import com.palmergames.bukkit.towny.event.actions.TownyExplodingBlocksEvent;
import com.palmergames.bukkit.util.BukkitTools;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ContainerExplosionTests {
	@Test
	void protectsContainersEvenAfterAnExplosionListOverride() {
		checkExplosion(mock(EntityExplodeEvent.class), true, true);
		checkExplosion(mock(BlockExplodeEvent.class), true, true);
	}

	@Test
	void preservesExistingBehaviourWhenDisabledOrNotAnExplosion() {
		checkExplosion(mock(EntityExplodeEvent.class), false, false);
		checkExplosion(mock(EntityChangeBlockEvent.class), true, false);
	}

	private void checkExplosion(Event cause, boolean enabled, boolean protectedContainer) {
		Block storage = mock(Block.class);
		Block terrain = mock(Block.class);
		Chest chest = mock(Chest.class);
		when(storage.getState(false)).thenReturn(chest);
		when(terrain.getState(false)).thenReturn(mock(BlockState.class));
		List<Block> override = List.of(storage, terrain);
		try (var settings = mockStatic(TownySettings.class); var events = mockStatic(BukkitTools.class)) {
			settings.when(TownySettings::protectContainersFromExplosions).thenReturn(enabled);
			events.when(() -> BukkitTools.fireEvent(any(TownyExplodingBlocksEvent.class))).thenAnswer(call -> {
				call.<TownyExplodingBlocksEvent>getArgument(0).setBlockList(override);
				return null;
			});
			List<Block> result = TownyActionEventExecutor.filterExplodableBlocks(new ArrayList<>(), null, null, cause);
			assertEquals(protectedContainer ? List.of(terrain) : override, result);
			verifyNoInteractions(chest);
		}
	}
}
