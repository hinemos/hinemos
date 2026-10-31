/*
 * Copyright (c) 2026 NTT DATA INTELLILINK Corporation. All rights reserved.
 *
 * Hinemos (http://www.hinemos.info/)
 *
 * See the LICENSE file for licensing information.
 */

package com.clustercontrol.nodemap.util;

import java.util.Locale;
import java.util.regex.Pattern;

public final class MacAddressUtil {

	private static final Pattern PATTERN_COLON = Pattern.compile("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$");
	private static final Pattern PATTERN_HYPHEN = Pattern.compile("^([0-9A-Fa-f]{2}-){5}[0-9A-Fa-f]{2}$");
	private static final Pattern PATTERN_PLAIN = Pattern.compile("^[0-9A-Fa-f]{12}$");
	private static final Pattern PATTERN_CISCO = Pattern.compile("^([0-9A-Fa-f]{4}\\.){2}[0-9A-Fa-f]{4}$");

	private MacAddressUtil() {
	}

	public static String normalizeMacAddress(String macAddress) {
		if (macAddress == null || macAddress.isEmpty()) {
			return null;
		}

		String normalized;

		if (PATTERN_COLON.matcher(macAddress).matches()) {
			normalized = macAddress;
		} else if (PATTERN_HYPHEN.matcher(macAddress).matches()) {
			normalized = macAddress.replace('-', ':');
		} else if (PATTERN_PLAIN.matcher(macAddress).matches()) {
			normalized = toColonSeparated(macAddress);
		} else if (PATTERN_CISCO.matcher(macAddress).matches()) {
			normalized = toColonSeparated(macAddress.replace(".", ""));
		} else {
			return null;
		}
		return normalized.toUpperCase(Locale.ROOT);
	}

	public static String getComparableMacAddress(String macAddress) {
		if (macAddress == null || macAddress.isEmpty()) {
			return null;
		}

		String normalizedMacAddress = normalizeMacAddress(macAddress);
		if (normalizedMacAddress != null) {
			return normalizedMacAddress;
		}

		// 非対応形式は従来どおり大文字小文字を吸収して比較する.
		return macAddress.toUpperCase(Locale.ROOT);
	}

	private static String toColonSeparated(String macAddress) {
		StringBuilder builder = new StringBuilder(17);
		for (int i = 0; i < macAddress.length(); i += 2) {
			if (i > 0) {
				builder.append(':');
			}
			builder.append(macAddress, i, i + 2);
		}
		return builder.toString();
	}
}
