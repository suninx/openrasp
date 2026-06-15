package com.dubbo.demo_interface.api;


/**
 * Created by anyang on 2018/6/25.
 *
 * 中文说明: IUserService 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。
 *
 * 所属位置: agent/java/integration-test/dubbo-master/dubbo-interface/src/main/java/com/dubbo/demo_interface/api/IUserService.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public interface IUserService {

    public String select() throws Exception;

}
