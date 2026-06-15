package com.baidu.openrasp.hook.server.bes;

import com.baidu.openrasp.hook.server.ServerRequestHook;
import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

import java.io.IOException;

/**
 * @description: BES ApplicationFilterChain hook
 * @author: bes
 * @create: 2020/03/20
 *
 * 中文说明: BESwebFilterHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESwebFilterHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class BESwebFilterHook extends ServerRequestHook {

    /**
     * (none-javadoc)
     *
     * @see com.baidu.openrasp.hook.AbstractClassHook#isClassMatched(String)
     */
    @Override
    public boolean isClassMatched(String className) {
        return className.endsWith("com/bes/enterprise/webtier/core/ApplicationFilterChain");
    }

    /**
     * (none-javadoc)
     *
     * @see com.baidu.openrasp.hook.AbstractClassHook#hookMethod(CtClass)
     */
    @Override
    protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {
        String src = getInvokeStaticSrc(ServerRequestHook.class, "checkRequest", "$0,$1,$2", Object.class, Object.class,
                Object.class);
        insertBefore(ctClass, "doFilter", null, src);
    }

}
