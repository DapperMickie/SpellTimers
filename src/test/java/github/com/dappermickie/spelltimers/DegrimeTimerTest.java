package github.com.dappermickie.spelltimers;

import net.runelite.api.Client;
import net.runelite.api.MenuEntry;
import net.runelite.api.Skill;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.StatChanged;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DegrimeTimerTest
{
	@Mock
	private Client client;
	@Mock(answer = Answers.CALLS_REAL_METHODS)
	private SpellTimerConfig config;
	@InjectMocks
	private SpellTimerPlugin plugin;

	@Test
	public void degrimeWaitsForMagicXpAfterPreparation()
	{
		SpellTimer timer = castWithDelayedXp("Degrime", 7);
		assertNotNull(timer);
		assertEquals("Degrime", timer.getSpellName());
		assertEquals(3, timer.getTicksRemaining());
		assertEquals("Bank now", plugin.getReadyText(timer));
	}

	@Test
	public void unconfirmedDegrimeExpiresAfterEightTicks()
	{
		assertNull(castWithDelayedXp("Degrime", 8));
	}

	@Test
	public void humidifyStillExpiresAfterFiveTicks()
	{
		assertNull(castWithDelayedXp("Humidify", 5));
	}

	private SpellTimer castWithDelayedXp(String spell, int ticks)
	{
		MenuEntry entry = mock(MenuEntry.class);
		when(entry.getOption()).thenReturn("Cast");
		when(entry.getTarget()).thenReturn("<col=00ff00>" + spell + "</col>");
		plugin.onMenuOptionClicked(new MenuOptionClicked(entry));
		for (int i = 0; i < ticks; i++)
		{
			plugin.onGameTick(new GameTick());
		}

		assertNull(plugin.getActiveTimer());
		plugin.onStatChanged(new StatChanged(Skill.MAGIC, 1_000_000, 73, 73));
		return plugin.getActiveTimer();
	}
}
