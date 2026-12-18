package com.github.aburaagetarou.agetarouuniqueguns.weapons.common;

import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;

/**
 * 既存武器に適用可能なカスタム仕様の管理クラス
 * @author AburaAgeTarou
 */
public class CustomSpecManager {
	public final static String CUSTOM_SPEC_KEY = "Custom_Spec";

	// カスタム仕様と武器毎の性能の紐づけマップ
	final static Map<String, Map<String, ConfigurationSection>> customSpecs = new HashMap<>();

	public static void loadCustomSpec(ConfigurationSection config, String weaponName){
		for(String key : config.getKeys(false)) {
			if (!customSpecs.containsKey(key)) {
				customSpecs.put(key, new HashMap<>());
			}
			customSpecs.get(key).put(weaponName, config.getConfigurationSection(key));
		}
	}

	public static ConfigurationSection getCustomSpec(String specName, String weaponName) {
		if(customSpecs.containsKey(specName)) {
			return customSpecs.get(specName).get(weaponName);
		}
		return null;
	}
}
