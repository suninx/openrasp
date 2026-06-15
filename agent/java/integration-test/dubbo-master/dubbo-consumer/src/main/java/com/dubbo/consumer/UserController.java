package com.dubbo.consumer;

import com.dubbo.demo_interface.api.IUserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * Created by anyang on 2018/6/25.
 *
 * 中文说明: UserController 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。
 *
 * 所属位置: agent/java/integration-test/dubbo-master/dubbo-consumer/src/main/java/com/dubbo/consumer/UserController.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@Controller
public class UserController {

    @Resource
    private IUserService userService;

    @RequestMapping("/mysql")
    public String find(HttpServletRequest request) throws Exception {
        String result = userService.select();
        request.setAttribute("result", result);
        return "main";
    }

}
