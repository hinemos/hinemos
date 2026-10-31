/*
 * Copyright (c) 2026 NTT DATA INTELLILINK Corporation. All rights reserved.
 *
 * Hinemos (http://www.hinemos.info/)
 *
 * See the LICENSE file for licensing information.
 */

package com.clustercontrol.selfcheck.util;

import org.apache.commons.logging.Log;

import com.clustercontrol.bean.SnmpProtocolConstant;
import com.clustercontrol.bean.SnmpSecurityLevelConstant;
import com.clustercontrol.bean.SnmpVersionConstant;
import com.clustercontrol.commons.util.HinemosPropertyCommon;

/**
 * selfcheck向けSNMP設定の妥当性検証.
 */
public class SelfCheckSnmpV3ConfigValidator {

	private SelfCheckSnmpV3ConfigValidator() {
	}

	public static String getInvalidPropertyName(Log log, String monitoringName, int snmpVersion, String snmpSecurityLevel,
			String snmpUser, String snmpAuthPassword, String snmpPrivPassword, String snmpAuthProtocol,
			String snmpPrivProtocol) {
		if (snmpVersion != SnmpVersionConstant.TYPE_V3) {
			return null;
		}
		if (isBlank(snmpSecurityLevel)) {
			log.warn("skip selfcheck " + monitoringName
					+ " monitoring because selfcheck SNMPv3 security level is not configured.");
			return HinemosPropertyCommon.selfcheck_snmp_security_level.getKey();
		}
		if (!SnmpSecurityLevelConstant.NOAUTH_NOPRIV.equals(snmpSecurityLevel)
				&& !SnmpSecurityLevelConstant.AUTH_NOPRIV.equals(snmpSecurityLevel)
				&& !SnmpSecurityLevelConstant.AUTH_PRIV.equals(snmpSecurityLevel)) {
			log.warn("skip selfcheck " + monitoringName
					+ " monitoring because selfcheck SNMPv3 security level is invalid. securityLevel="
					+ snmpSecurityLevel);
			return HinemosPropertyCommon.selfcheck_snmp_security_level.getKey();
		}
		if (isBlank(snmpUser)) {
			log.warn("skip selfcheck " + monitoringName
					+ " monitoring because selfcheck SNMPv3 user is not configured.");
			return HinemosPropertyCommon.selfcheck_snmp_user.getKey();
		}
		if (SnmpSecurityLevelConstant.AUTH_NOPRIV.equals(snmpSecurityLevel)
				|| SnmpSecurityLevelConstant.AUTH_PRIV.equals(snmpSecurityLevel)) {
			if (isBlank(snmpAuthPassword) || isBlank(snmpAuthProtocol)) {
				log.warn("skip selfcheck " + monitoringName
						+ " monitoring because selfcheck SNMPv3 auth settings are incomplete.");
				return joinPropertyNames(
						isBlank(snmpAuthPassword) ? HinemosPropertyCommon.selfcheck_snmp_auth_password.getKey() : null,
						isBlank(snmpAuthProtocol) ? HinemosPropertyCommon.selfcheck_snmp_auth_protocol.getKey() : null);
			}
			if (!SnmpProtocolConstant.getAuthProtocol().contains(snmpAuthProtocol)) {
				log.warn("skip selfcheck " + monitoringName
						+ " monitoring because selfcheck SNMPv3 auth protocol is invalid. authProtocol="
						+ snmpAuthProtocol);
				return HinemosPropertyCommon.selfcheck_snmp_auth_protocol.getKey();
			}
		}
		if (SnmpSecurityLevelConstant.AUTH_PRIV.equals(snmpSecurityLevel)) {
			if (isBlank(snmpPrivPassword) || isBlank(snmpPrivProtocol)) {
				log.warn("skip selfcheck " + monitoringName
						+ " monitoring because selfcheck SNMPv3 priv settings are incomplete.");
				return joinPropertyNames(
						isBlank(snmpPrivPassword) ? HinemosPropertyCommon.selfcheck_snmp_priv_password.getKey() : null,
						isBlank(snmpPrivProtocol) ? HinemosPropertyCommon.selfcheck_snmp_priv_protocol.getKey() : null);
			}
			if (!SnmpProtocolConstant.getPrivProtocol().contains(snmpPrivProtocol)) {
				log.warn("skip selfcheck " + monitoringName
						+ " monitoring because selfcheck SNMPv3 priv protocol is invalid. privProtocol="
						+ snmpPrivProtocol);
				return HinemosPropertyCommon.selfcheck_snmp_priv_protocol.getKey();
			}
		}
		return null;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private static String joinPropertyNames(String... propertyNames) {
		StringBuilder builder = new StringBuilder();
		for (String propertyName : propertyNames) {
			if (propertyName == null) {
				continue;
			}
			if (builder.length() > 0) {
				builder.append(",");
			}
			builder.append(propertyName);
		}
		return builder.toString();
	}
}
