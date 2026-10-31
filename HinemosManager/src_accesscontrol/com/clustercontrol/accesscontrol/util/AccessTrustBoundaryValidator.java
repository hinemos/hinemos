/*
 * Copyright (c) 2026 NTT DATA INTELLILINK Corporation. All rights reserved.
 *
 * Hinemos (http://www.hinemos.info/)
 *
 * See the LICENSE file for licensing information.
 */

package com.clustercontrol.accesscontrol.util;

import java.util.Objects;

import com.clustercontrol.accesscontrol.bean.RoleIdConstant;
import com.clustercontrol.accesscontrol.model.RoleInfo;
import com.clustercontrol.accesscontrol.model.UserInfo;
import com.clustercontrol.fault.InvalidRole;
import com.clustercontrol.util.MessageConstant;

/**
 * ADMINISTRATORSロールを境界とするアクセス制御の入力チェッククラス。
 */
public class AccessTrustBoundaryValidator {

	private AccessTrustBoundaryValidator() {
	}

	/**
	 * 一般コンテキストからADMINISTRATORS所属ユーザを変更できないことを確認する。
	 */
	public static void validateTrustBoundary(UserInfo operator, UserInfo target) throws InvalidRole {
		Objects.requireNonNull(operator, "operator");
		Objects.requireNonNull(target, "target");

		if (!isAdministrator(operator) && isAdministrator(target)) {
			throwNeedAdministratorsRole();
		}
	}

	/**
	 * 一般コンテキストからADMINISTRATORSロールを変更できないことを確認する。
	 */
	public static void validateTrustBoundary(UserInfo operator, RoleInfo targetRole) throws InvalidRole {
		Objects.requireNonNull(operator, "operator");
		Objects.requireNonNull(targetRole, "targetRole");

		if (!isAdministrator(operator)
				&& RoleIdConstant.ADMINISTRATORS.equals(targetRole.getRoleId())) {
			throwNeedAdministratorsRole();
		}
	}

	private static boolean isAdministrator(UserInfo user) {
		if (user != null && user.getRoleList() != null) {
			for (RoleInfo role : user.getRoleList()) {
				if (RoleIdConstant.ADMINISTRATORS.equals(role.getRoleId())) {
					return true;
				}
			}
		}
		return false;
	}

	private static void throwNeedAdministratorsRole() throws InvalidRole {
		throw new InvalidRole(MessageConstant.MESSAGE_USER_AUTH_NEED_ADMINISTRATORS_ROLE.getMessage());
	}
}
