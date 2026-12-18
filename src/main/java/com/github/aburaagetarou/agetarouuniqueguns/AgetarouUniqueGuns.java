package com.github.aburaagetarou.agetarouuniqueguns;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.MessageKeys;
import co.aikar.commands.MessageType;
import co.aikar.commands.PaperCommandManager;
import com.github.aburaagetarou.agetarouuniqueguns.listeners.CSListeners;
import com.github.aburaagetarou.agetarouuniqueguns.weapons.*;
import com.github.aburaagetarou.agetarouuniqueguns.weapons.common.ProximityFuze;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * AburaAgeTarou製ユニーク武器プラグイン
 * @author AburaAgeTarou
 */
public final class AgetarouUniqueGuns extends JavaPlugin {

	// プラグインインスタンス
	private static AgetarouUniqueGuns instance;

	// コマンドマネージャ
	private static PaperCommandManager manager;

	// コマンドリスト
	private static final List<BaseCommand> commands = new ArrayList<>();

	private WeaponRecoveryStore weaponRecoveryStore;

	@Override
	public void onEnable() {
		instance = this;
		weaponRecoveryStore = new WeaponRecoveryStore(this);

		// 設定読み込み
		WeaponConfig.clearWeaponConfig();
		loadDefaultWeaponConfig();

		// コマンド登録
		manager = new PaperCommandManager(this);

		// brigadierを有効化しろと言われたので有効化
		manager.enableUnstableAPI("brigadier");

		// helpを有効化
		manager.enableUnstableAPI("help");

		// コマンド登録
		manager.registerCommand(new AUGCommand().setExceptionHandler((command, registeredCommand, sender, args, t) -> {
			sender.sendMessage(MessageType.ERROR, MessageKeys.ERROR_GENERIC_LOGGED);
			return true;
		}), true);

		// リスナー登録
		Bukkit.getPluginManager().registerEvents(new CSListeners(), this);
		Bukkit.getPluginManager().registerEvents(new HurtfulSpine(), this);
		Bukkit.getPluginManager().registerEvents(new HurtlessSpine(), this);
		Bukkit.getPluginManager().registerEvents(new EPT_Jager(), this);
		Bukkit.getPluginManager().registerEvents(new Sorcerers_Rod(), this);
		Grimoire.registerEvents();
		Bukkit.getPluginManager().registerEvents(new TensinoDantouDai(), this);
		Bukkit.getPluginManager().registerEvents(new CarolOfTheOldOnes(), this);
		Bukkit.getPluginManager().registerEvents(new MosinEndofChristmas(), this);
		Bukkit.getPluginManager().registerEvents(new Kar98kWhiteShark(), this);
		Bukkit.getPluginManager().registerEvents(new Mosin_triumphant_song(), this);
		Bukkit.getPluginManager().registerEvents(new AntiOnePunchMan(), this);
		Bukkit.getPluginManager().registerEvents(new Mosin_triumphant_song2(), this);
		Bukkit.getPluginManager().registerEvents(new NC_Kar98kWhiteShark_Akimarugon(), this);
		Bukkit.getPluginManager().registerEvents(new NC_Mosin_EndofChristmas_HurutaniHimawari(), this);
		Bukkit.getPluginManager().registerEvents(new testweapon_damage_to_ammo(), this);
		Bukkit.getPluginManager().registerEvents(new testweapon_instant_reload(), this);
		Bukkit.getPluginManager().registerEvents(new testweapon_block_explode(), this);
		Bukkit.getPluginManager().registerEvents(new TimeCompressor(), this);


		getServer().getPluginManager().registerEvents(new UniversalWeaponSystem(this), this);
		getServer().getPluginManager().registerEvents(new WeaponsSPMode(this), this);
		getServer().getPluginManager().registerEvents(new ProximityFuze(), this);

		// タイマー開始
		EPT_Jager.initTimer();
		AntiOnePunchMan.initTimer();
		Sorcerers_Rod.initManaRefillTask();
		Sorcerers_Rod.initCPSCheckTask();

		getLogger().info("AgetarouUniqueGunsを有効化しました。");
	}

	@Override
	public void onDisable() {

		// タイマー停止
		EPT_Jager.stopTimer();
		AntiOnePunchMan.stopTimer();
		Sorcerers_Rod.stopManaRefillTask();
		Sorcerers_Rod.stopCPSCheckTask();

		// コマンド登録解除
		commands.forEach(manager::unregisterCommand);
		manager.unregisterCommands();

		getLogger().info("AgetarouUniqueGunsを無効化しました。");
	}

	/**
	 * プラグインインスタンスを取得
	 * @return AgetarouUniqueGuns インスタンス
	 */
	public static AgetarouUniqueGuns getInstance() {
		return instance;
	}

	public WeaponRecoveryStore getWeaponRecoveryStore() {
		return weaponRecoveryStore;
	}

	/**
	 * デフォルト武器設定の読み込み
	 */
	public void loadDefaultWeaponConfig() {
		File weaponsDir = new File(getDataFolder(), "weapons");
		if(!weaponsDir.exists()) weaponsDir.mkdirs();
		WeaponConfig.clearWeaponConfig();
		WeaponConfig.loadWeaponConfig(weaponsDir);
	}

	/**
	 * コマンド追加
	 * @param command コマンド
	 */
	public static void addCommand(BaseCommand command) {
		commands.add(command);
	}
}
