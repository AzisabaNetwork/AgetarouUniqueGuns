package com.github.aburaagetarou.agetarouuniqueguns.weapons.common;

import com.github.aburaagetarou.agetarouuniqueguns.AgetarouUniqueGuns;
import com.github.aburaagetarou.agetarouuniqueguns.utils.CSUtilities;
import com.github.aburaagetarou.agetarouuniqueguns.utils.Utilities;
import com.shampaggon.crackshot.events.WeaponShootEvent;
import me.DeeCaaD.CrackShotPlus.API;
import net.azisaba.lgw.core.LeonGunWar;
import net.azisaba.lgw.core.util.BattleTeam;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.BoundingBox;

/**
 * 近接信管のカスタム仕様
 * @author AburaAgeTarou
 */
public class ProximityFuze implements Listener {
	static final String SPEC_NAME = "Proximity_Fuze";


	static final String SAFETY_TICKS = "Safety_Ticks";
	static final String FUZE_RANGE = "Fuze_Range";

	@EventHandler
	public void onWeaponShoot(WeaponShootEvent event) {
		ConfigurationSection spec = CustomSpecManager.getCustomSpec(SPEC_NAME, CSUtilities.getOriginalWeaponName(event.getWeaponTitle()));
		if (spec == null) return;

		Player player = event.getPlayer();
		Entity proj = event.getProjectile();
		BattleTeam team = LeonGunWar.getPlugin().getManager().getBattleTeam(player);

		int safetyTicks = spec.getInt(SAFETY_TICKS, 0);
		double range = spec.getDouble(FUZE_RANGE, 0.0d) / 2.0d;
		BukkitRunnable runnable = new BukkitRunnable() {
			int tickCount = 0;
			@Override
			public void run() {
				if (!proj.isValid() || proj.isDead()) {
					cancel();
					return;
				}
				tickCount++;
				if (tickCount >= safetyTicks) {
					proj.getLocation().getNearbyLivingEntities(5.0d, 5.0d, 5.0d).stream()
						.filter(entity -> {
							if(entity.equals(player)) {
								return false;
							}
							if(entity instanceof Player) {
								Player victim = (Player) entity;
								return team != null && !team.equals(LeonGunWar.getPlugin().getManager().getBattleTeam(victim));
							}
							return true;
						})
						.forEach(entity -> {
							BoundingBox box = BoundingBox.of(proj.getLocation(), range, range, range);

							if(box.overlaps(entity.getBoundingBox())) {
								API.getCSDirector().projectileExplosion(proj, event.getWeaponTitle(), false, player, false, false, proj.getLocation(), null, false, 0);
								proj.remove();
								cancel();
							}
						});
				}
			}
		};
		runnable.runTaskTimer(AgetarouUniqueGuns.getInstance(), 1L, 1L);
	}
}
