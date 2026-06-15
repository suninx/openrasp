package com.baidu.openrasp.hook.system;

import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

import java.io.File;
import java.io.IOException;

/**
 * Created by tyy on 19-7-23.
 *
 * 中文说明: ClassLoaderHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/system/ClassLoaderHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class ClassLoaderHook extends LoadLibraryHook {

    @Override
    public boolean isClassMatched(String className) {
        return "java/lang/ClassLoader".equals(className);
    }

    @Override
    protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {
        String beforeSrc = getInvokeStaticSrc(LoadLibraryHook.class,
                "checkSystemLoadFile", "$2", File.class);
        String afterSrc = getInvokeStaticSrc(LoadLibraryHook.class,
                "closeCheckSystemLoad", "");
        insertBefore(ctClass, "loadLibrary0", "(Ljava/lang/Class;Ljava/io/File;)Z", beforeSrc);
        insertAfter(ctClass, "loadLibrary0", "(Ljava/lang/Class;Ljava/io/File;)Z", afterSrc, true);
    }

}
