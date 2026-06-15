package com.baidu.openrasp.hook.server.bes;

import com.baidu.openrasp.hook.server.ServerOutputCloseHook;
import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

/**
 * @description: BES output close hook
 * @author: bes
 * @create: 2020/03/20
 *
 * 中文说明: BESHttpResponseHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/server/bes/BESHttpResponseHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class BESHttpResponseHook extends ServerOutputCloseHook {

    public static String clazzName = null;

    @Override
    public boolean isClassMatched(String className) {
        if ("com/bes/enterprise/webtier/connector/Response".equals(className)) {
            clazzName = className;
            return true;
        }
        return false;
    }

    @Override
    protected void hookMethod(CtClass ctClass, String src) throws NotFoundException, CannotCompileException {
        insertBefore(ctClass, "finishResponse", "()V", src);
    }

}
