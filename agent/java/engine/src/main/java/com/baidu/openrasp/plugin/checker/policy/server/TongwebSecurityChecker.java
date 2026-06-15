package com.baidu.openrasp.plugin.checker.policy.server;

import java.util.List;

import com.baidu.openrasp.plugin.checker.CheckParameter;
import com.baidu.openrasp.plugin.info.EventInfo;

/**
 * 中文说明: TongwebSecurityChecker 承接 Hook 事件生成的检查参数, 执行本地或策略类安全检查并产出检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/TongwebSecurityChecker.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */

public class TongwebSecurityChecker extends ServerPolicyChecker {

    public TongwebSecurityChecker() {
        super();
    }

    public TongwebSecurityChecker(boolean canBlock) {
        super(canBlock);
    }

	@Override
	public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {
		// TODO Auto-generated method stub

	}

}
