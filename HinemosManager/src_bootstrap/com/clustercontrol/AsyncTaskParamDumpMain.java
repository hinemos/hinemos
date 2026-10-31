/*
 * Copyright (c) 2026 NTT DATA INTELLILINK Corporation. All rights reserved.
 *
 * Hinemos (http://www.hinemos.info/)
 *
 * See the LICENSE file for licensing information.
 */

package com.clustercontrol;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.clustercontrol.plugin.impl.AsyncTask;

/**
 * 永続化テーブルに保存されている非同期タスクのパラメータを出力します。
 *
 * <p>本クラスは、メンテナンス用スクリプトから呼び出すための専用ユーティリティです。
 * 通常のアプリケーション処理から呼び出すことは想定していません。
 *
 * <p>処理概要:
 * <ol>
 *   <li>システムプロパティまたは環境変数からDB接続情報を取得します。</li>
 *   <li>setting.cc_log_async_task テーブルから非同期タスク情報を取得します。</li>
 *   <li>保存されているバイナリ形式のパラメータをデシリアライズします。</li>
 *   <li>リフレクションを使用して、パラメータオブジェクトのフィールド値を文字列化します。</li>
 *   <li>worker、taskId、作成日時、パラメータクラス名、フィールド値を標準出力へ出力します。</li>
 * </ol>
 */
public class AsyncTaskParamDumpMain {
	private static final String DEFAULT_DB_LOGIN_TIMEOUT = "30";
	private static final String DEFAULT_DB_SOCKET_TIMEOUT = "3600";
	private static final DateTimeFormatter DATETIME_FORMATTER =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

	public static void main(String[] args) {
		List<AsyncTaskRecord> taskList = loadAsyncTasks();
		for (AsyncTaskRecord task : taskList) {
			printTaskRecord(task);
		}
		System.out.println("number of setting.cc_log_async_task records is " + taskList.size());
	}

	private static List<AsyncTaskRecord> loadAsyncTasks() {
		List<AsyncTaskRecord> taskList = new ArrayList<AsyncTaskRecord>();
		String sql = "SELECT worker, task_id, create_datetime, param "
				+ "FROM setting.cc_log_async_task "
				+ "ORDER BY worker, create_datetime, task_id";

		try {
			Class.forName("org.postgresql.Driver");
			try (Connection connection = DriverManager.getConnection(
					getJdbcUrl(),
					getConfig("hinemos.db.user", "HINEMOS_DB_USER", "hinemos"),
					getConfig("hinemos.db.password", "HINEMOS_DB_PASSWORD", null));
				PreparedStatement statement = connection.prepareStatement(sql);
				ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					taskList.add(new AsyncTaskRecord(
							resultSet.getString("worker"),
							resultSet.getLong("task_id"),
							resultSet.getLong("create_datetime"),
							resultSet.getBytes("param")));
				}
			}
			return taskList;
		} catch (ClassNotFoundException | SQLException e) {
			throw new IllegalStateException("failed to load async tasks", e);
		}
	}

	private static String getJdbcUrl() {
		String explicitUrl = getConfig("hinemos.db.url", "HINEMOS_DB_URL", null);
		if (explicitUrl != null && !explicitUrl.isEmpty()) {
			return explicitUrl;
		}

		String host = getConfig("hinemos.db.host", "HINEMOS_DB_HOST", "localhost");
		String port = getConfig("hinemos.db.port", "HINEMOS_DB_PORT", "24001");
		String dbName = getConfig("hinemos.db.name", "HINEMOS_DB_NAME", "hinemos");
		String loginTimeout = getConfig(
				"hinemos.db.loginTimeout",
				"HINEMOS_DB_LOGIN_TIMEOUT",
				DEFAULT_DB_LOGIN_TIMEOUT);
		String socketTimeout = getConfig(
				"hinemos.db.socketTimeout",
				"HINEMOS_DB_SOCKET_TIMEOUT",
				DEFAULT_DB_SOCKET_TIMEOUT);
		return "jdbc:postgresql://" + host + ":" + port + "/" + dbName
				+ "?loginTimeout=" + loginTimeout
				+ "&socketTimeout=" + socketTimeout
				+ "&tcpKeepAlive=true&ApplicationName=hinemos_async_task_dump";
	}

	private static String getConfig(String propertyKey, String envKey, String defaultValue) {
		String propertyValue = System.getProperty(propertyKey);
		if (propertyValue != null && !propertyValue.isEmpty()) {
			return propertyValue;
		}

		String envValue = System.getenv(envKey);
		if (envValue != null && !envValue.isEmpty()) {
			return envValue;
		}

		return defaultValue;
	}

	private static void printTaskRecord(AsyncTaskRecord task) {
		try {
			Serializable param = AsyncTask.decodeBinary(task.param);
			String className = param == null ? "null" : param.getClass().getName();
			System.out.println(
					"worker=" + task.worker
					+ ", taskId=" + task.taskId
					+ ", createDatetime=" + formatEpochMillis(task.createDatetime)
					+ ", param={" + className
					+ ", fields={" + buildFieldList(param) + "}}");
		} catch (ClassNotFoundException | IOException e) {
			System.out.println(
					"worker=" + task.worker
					+ ", taskId=" + task.taskId
					+ ", createDatetime=" + formatEpochMillis(task.createDatetime)
					+ ", param={<deserialize-error>, fields={<error=" + sanitize(e.toString()) + ">}}");
		}
	}

	private static String buildFieldList(Object instance) {
		return buildFieldList(instance, new IdentityHashMap<Object, Boolean>());
	}

	private static String buildFieldList(Object instance, Map<Object, Boolean> visited) {
		if (instance == null) {
			return "";
		}
		if (visited.containsKey(instance)) {
			return "<circular-reference>";
		}
		visited.put(instance, Boolean.TRUE);

		List<String> fieldValues = new ArrayList<String>();
		for (Field field : getAllFields(instance.getClass())) {
			if (Modifier.isStatic(field.getModifiers())) {
				continue;
			}
			try {
				field.setAccessible(true);
				Object fieldValue = field.get(instance);
				if (fieldValue == null) {
					continue;
				}
				fieldValues.add(field.getName() + "=" + formatValue(fieldValue, visited));
			} catch (IllegalAccessException | IllegalArgumentException | SecurityException e) {
				fieldValues.add(field.getName() + "=<error:" + sanitize(e.toString()) + ">");
			}
		}
		visited.remove(instance);
		return String.join(", ", fieldValues);
	}

	private static List<Field> getAllFields(Class<?> clazz) {
		List<Field> fields = new ArrayList<Field>();
		collectFields(clazz, fields);
		return fields;
	}

	private static void collectFields(Class<?> clazz, List<Field> fields) {
		if (clazz == null || clazz == Object.class) {
			return;
		}
		fields.addAll(Arrays.asList(clazz.getDeclaredFields()));
		collectFields(clazz.getSuperclass(), fields);
	}

	private static String formatValue(Object value, Map<Object, Boolean> visited) {
		if (value == null) {
			return "null";
		}
		Class<?> clazz = value.getClass();
		if (isSimpleValueType(clazz)) {
			return sanitize(String.valueOf(value));
		}
		if (clazz.isArray()) {
			return formatArray(value, visited);
		}
		if (value instanceof Collection<?>) {
			return formatCollection((Collection<?>) value, visited);
		}
		if (value instanceof Map<?, ?>) {
			return formatMap((Map<?, ?>) value, visited);
		}
		return "{" + buildFieldList(value, visited) + "}";
	}

	private static String formatArray(Object array, Map<Object, Boolean> visited) {
		if (array instanceof Object[]) {
			List<String> values = new ArrayList<String>();
			for (Object value : (Object[]) array) {
				values.add(formatValue(value, visited));
			}
			return sanitize(values.toString());
		}

		int length = Array.getLength(array);
		List<String> values = new ArrayList<String>(length);
		for (int i = 0; i < length; i++) {
			values.add(String.valueOf(Array.get(array, i)));
		}
		return sanitize(values.toString());
	}

	private static String formatCollection(Collection<?> values, Map<Object, Boolean> visited) {
		List<String> formattedValues = new ArrayList<String>(values.size());
		for (Object value : values) {
			formattedValues.add(formatValue(value, visited));
		}
		return sanitize(formattedValues.toString());
	}

	private static String formatMap(Map<?, ?> values, Map<Object, Boolean> visited) {
		List<String> formattedEntries = new ArrayList<String>(values.size());
		for (Map.Entry<?, ?> entry : values.entrySet()) {
			formattedEntries.add(
					formatValue(entry.getKey(), visited) + "=" + formatValue(entry.getValue(), visited));
		}
		return sanitize(formattedEntries.toString());
	}

	private static boolean isSimpleValueType(Class<?> clazz) {
		return clazz.isPrimitive()
				|| Number.class.isAssignableFrom(clazz)
				|| CharSequence.class.isAssignableFrom(clazz)
				|| Boolean.class == clazz
				|| Character.class == clazz
				|| Enum.class.isAssignableFrom(clazz)
				|| java.util.Date.class.isAssignableFrom(clazz)
				|| clazz.getPackage() != null && clazz.getPackage().getName().startsWith("java.time");
	}

	private static String formatEpochMillis(long epochMillis) {
		return DATETIME_FORMATTER.format(Instant.ofEpochMilli(epochMillis));
	}

	private static String sanitize(String value) {
		return value.replace("\r", "\\r").replace("\n", "\\n");
	}

	private static final class AsyncTaskRecord {
		private final String worker;
		private final long taskId;
		private final long createDatetime;
		private final byte[] param;

		private AsyncTaskRecord(String worker, long taskId, long createDatetime, byte[] param) {
			this.worker = worker;
			this.taskId = taskId;
			this.createDatetime = createDatetime;
			this.param = param;
		}
	}
}
