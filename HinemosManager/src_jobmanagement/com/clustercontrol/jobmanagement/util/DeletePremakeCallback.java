/*
 * Copyright (c) 2026 NTT DATA INTELLILINK Corporation.
 *
 * Hinemos (http://www.hinemos.info/)
 *
 * See the LICENSE file for licensing information.
 */

package com.clustercontrol.jobmanagement.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.clustercontrol.commons.util.ILockManager;
import com.clustercontrol.commons.util.InternalIdCommon;
import com.clustercontrol.commons.util.JpaTransactionCallback;
import com.clustercontrol.commons.util.JpaTransactionManager;
import com.clustercontrol.commons.util.LockManagerFactory;
import com.clustercontrol.jobmanagement.factory.JobSessionImpl;
import com.clustercontrol.util.MessageConstant;
import com.clustercontrol.util.apllog.AplLogger;

import jakarta.persistence.Cache;

public class DeletePremakeCallback implements JpaTransactionCallback {

	String jobkickId;
	int count;
	List<String> sessionIdList;
	public DeletePremakeCallback(String jobkickId, int count, List<String> sessionIdList) {
		this.jobkickId = jobkickId;
		this.count = count;
		if (sessionIdList != null) {
			this.sessionIdList = new ArrayList<>(sessionIdList);
		} else {
			this.sessionIdList = Collections.emptyList();
		}
	}

	@Override
	public void preFlush() {}

	@Override
	public void postFlush() {}

	@Override
	public void preCommit() {}

	@Override
	public void postCommit() {
		//削除された件数が0件以上の場合、キャッシュの削除や通知を行う
		if (count > 0) {
			// ジョブセッション作成時に生成されたロックの削除
			ILockManager lm = LockManagerFactory.instance().create();
			for (String sessionId : sessionIdList) {
				lm.delete(JobSessionImpl.class.getName() + "-" + sessionId);
			}

			// NativeQueryを使用してジョブセッションを削除すると、EclipseLinkの2次キャッシュが残存するため、キャッシュを明示的に削除する。
			// 詳しくはcom.clustercontrol.maintenance.util.QueryUtil.deleteJobSessionByCompletedSessions() 参照
			try (JpaTransactionManager jtm = new JpaTransactionManager()) {
				Cache cache = jtm.getEntityManager().getEntityManagerFactory().getCache();
				for (Class<?> clazz : com.clustercontrol.maintenance.util.QueryUtil.getJobSessionEvictSet()) {
					cache.evict(clazz);
				}
			}

			//事前生成ジョブセッション削除を正常終了した旨のINTERNALイベントを通知する
			String[] args = {jobkickId, Integer.toString(count)};
			String orgMessage = MessageConstant.MESSAGE_JOBKICK_ORGMSG_DELETE_PREMAKE.getMessage(args);
			AplLogger.put(InternalIdCommon.JOB_SYS_022, new String[]{jobkickId}, orgMessage);
		}
	}

	@Override
	public void preRollback() {}

	@Override
	public void postRollback() {
		//ロールバック後、ジョブセッション削除失敗の旨のINTERNAL通知を行う
		String[] args = { jobkickId, Integer.toString(count) };
		String orgMessage = MessageConstant.MESSAGE_JOBKICK_ORGMSG_DELETE_PREMAKE.getMessage(args);
		AplLogger.put(InternalIdCommon.JOB_SYS_023, new String[] { jobkickId }, orgMessage);
	}

	@Override
	public void preClose() {}

	@Override
	public void postClose() {}

}