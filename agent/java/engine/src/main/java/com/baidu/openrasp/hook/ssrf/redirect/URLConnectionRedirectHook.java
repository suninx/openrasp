package com.baidu.openrasp.hook.ssrf.redirect;

import com.baidu.openrasp.tool.Reflection;
import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

import java.io.IOException;
import java.net.URL;

/**
 * Created by tyy on 19-11-27.
 *
 * 中文说明: URLConnectionRedirectHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/ssrf/redirect/URLConnectionRedirectHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class URLConnectionRedirectHook extends AbstractRedirectHook {

    public static ThreadLocal<URL> urlCache = new ThreadLocal<URL>() {
        @Override
        protected URL initialValue() {
            return null;
        }
    };

    @Override
    public boolean isClassMatched(String className) {
        return "sun/net/www/protocol/http/HttpURLConnection".equals(className) ||
                "weblogic/net/http/HttpURLConnection".equals(className);
    }

    @Override
    protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {
        String src = getInvokeStaticSrc(URLConnectionRedirectHook.class, "cacheHttpRedirect",
                "$0,($w)$_", Object.class, Object.class);
        insertAfter(ctClass, "followRedirect", "()Z", src, false);
    }

    public static void cacheHttpRedirect(Object connection, Object isRedirect) {
        if ((Boolean) isRedirect) {
            try {
                urlCache.set((URL) Reflection.invokeMethod(connection, "getURL", new Class[0]));
            } catch (Throwable t) {
                // ignore
            }
        }
    }
}
