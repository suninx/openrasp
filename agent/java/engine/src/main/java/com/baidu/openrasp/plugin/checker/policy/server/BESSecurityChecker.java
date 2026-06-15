package com.baidu.openrasp.plugin.checker.policy.server;

import com.baidu.openrasp.plugin.checker.CheckParameter;
import com.baidu.openrasp.plugin.info.EventInfo;

import java.util.List;

/**
 * @description: BES security checker
 * @author: bes
 * @create: 2020/03/20
 *
 * 中文说明: BESSecurityChecker 承接 Hook 事件生成的检查参数, 执行本地或策略类安全检查并产出检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/plugin/checker/policy/server/BESSecurityChecker.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class BESSecurityChecker extends ServerPolicyChecker {

    public BESSecurityChecker() {
        super();
    }

    public BESSecurityChecker(boolean canBlock) {
        super(canBlock);
    }

	@Override
	public void checkServer(CheckParameter checkParameter, List<EventInfo> infos) {
		// TODO Auto-generated method stub

	}

}
