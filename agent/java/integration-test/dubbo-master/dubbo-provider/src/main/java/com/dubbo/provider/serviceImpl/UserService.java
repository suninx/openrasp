package com.dubbo.provider.serviceImpl;


import com.dubbo.demo_interface.api.IUserService;
import org.springframework.stereotype.Service;

import java.sql.*;

/**
 * Created by anyang on 2018/6/25.
 *
 * 中文说明: UserService 集成测试样例应用, 用于触发框架入口、请求调用和 Hook 链路验证。
 *
 * 所属位置: agent/java/integration-test/dubbo-master/dubbo-provider/src/main/java/com/dubbo/provider/serviceImpl/UserService.java。
 * 阅读重点: 关注公开入口、关键字段、调用方约束和失败时的降级行为。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@Service
public class UserService implements IUserService {

    public String select() throws Exception {
        Class.forName("com.mysql.jdbc.Driver");
        Connection conn = DriverManager.getConnection("jdbc:mysql://127.0.0.1/mysql", "root", "");
        Statement stmt = conn.createStatement();
        ResultSet rset = stmt.executeQuery("SELECT * FROM user");
        StringBuilder sb = new StringBuilder();
        if (!rset.next()) {
            sb.append("<P> No matching rows.<P>\n");
        } else {
            do {
                sb.append(rset.getString("user"));
            } while (rset.next());
        }
        return sb.toString();
    }
}
