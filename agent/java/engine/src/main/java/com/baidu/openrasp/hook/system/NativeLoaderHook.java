package com.baidu.openrasp.hook.system;

import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

import java.io.IOException;

/**
 * Created by tyy on 19-7-23.
 *
 * 中文说明: NativeLoaderHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/NativeLoaderHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class NativeLoaderHook extends LoadLibraryHook {

    @Override
    public boolean isClassMatched(String className) {
        return "java/lang/ClassLoader$NativeLibrary".equals(className);
    }

    @Override
    protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {
        String src = getInvokeStaticSrc(LoadLibraryHook.class,
                "checkSystemLoadPath", "$2", String.class);
        insertBefore(ctClass, "<init>", null, src);
    }
}
