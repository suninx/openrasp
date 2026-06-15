/*
 * Copyright 2017-2021 Baidu Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.baidu.openrasp.transformer;

import com.baidu.openrasp.ModuleLoader;
import com.baidu.openrasp.config.Config;
import com.baidu.openrasp.dependency.DependencyFinder;
import com.baidu.openrasp.detector.ServerDetectorManager;
import com.baidu.openrasp.hook.AbstractClassHook;
import com.baidu.openrasp.messaging.ErrorType;
import com.baidu.openrasp.messaging.LogTool;
import com.baidu.openrasp.tool.annotation.AnnotationScanner;
import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.ClassClassPath;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.LoaderClassPath;
import org.apache.log4j.Logger;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.IllegalClassFormatException;
import java.lang.instrument.Instrumentation;
import java.lang.ref.SoftReference;
import java.security.ProtectionDomain;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * 自定义类字节码转换器
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>实现 {@link ClassFileTransformer} 接口，拦截类加载过程</li>
 *   <li>通过 Javassist 库修改目标类的字节码，在关键方法中插入 Hook 代码</li>
 *   <li>管理所有 {@link AbstractClassHook} 实例的注册和生命周期</li>
 *   <li>支持对已加载类的重新转换（retransform）</li>
 *   <li>检测服务器类型（Tomcat/JBoss/Jetty 等）</li>
 * </ul>
 *
 * <p>设计模式：观察者模式 + 责任链模式</p>
 * <ul>
 *   <li>观察者模式：作为 ClassFileTransformer 观察类加载事件</li>
 *   <li>责任链模式：多个 Hook 按顺序尝试匹配和转换目标类</li>
 * </ul>
 *
 * <p>Hook 注册流程：</p>
 * <ol>
 *   <li>扫描 com.baidu.openrasp.hook 包下带有 @HookAnnotation 注解的类</li>
 *   <li>实例化并注册到 hooks 集合中</li>
 *   <li>在 transform 方法中遍历 hooks，匹配目标类并执行字节码修改</li>
 * </ol>
 *
 * @see AbstractClassHook
 * @see com.baidu.openrasp.tool.annotation.HookAnnotation
 */
public class CustomClassTransformer implements ClassFileTransformer {
    public static final Logger LOGGER = Logger.getLogger(CustomClassTransformer.class.getName());
    /** Hook 注解扫描的包路径 */
    private static final String SCAN_ANNOTATION_PACKAGE = "com.baidu.openrasp.hook";
    /** 已知的 JSP ClassLoader 类名集合 */
    private static HashSet<String> jspClassLoaderNames = new HashSet<String>();
    /** 必要的 Hook 类型集合（必须全部完成才允许检测） */
    private static ConcurrentSkipListSet<String> necessaryHookType = new ConcurrentSkipListSet<String>();
    /** Dubbo 必要的 Hook 类型集合 */
    private static ConcurrentSkipListSet<String> dubboNecessaryHookType = new ConcurrentSkipListSet<String>();
    /** JSP ClassLoader 缓存（className -> ClassLoader 软引用） */
    public static ConcurrentHashMap<String, SoftReference<ClassLoader>> jspClassLoaderCache = new ConcurrentHashMap<String, SoftReference<ClassLoader>>();

    /** Java Instrumentation 实例 */
    private Instrumentation inst;
    /** 已注册的 Hook 集合 */
    private HashSet<AbstractClassHook> hooks = new HashSet<AbstractClassHook>();
    /** 服务器检测器管理器 */
    private ServerDetectorManager serverDetector = ServerDetectorManager.getInstance();

    /** HTTP 必要 Hook 是否全部完成（volatile 保证可见性） */
    public static volatile boolean isNecessaryHookComplete = false;
    /** Dubbo 必要 Hook 是否全部完成 */
    public static volatile boolean isDubboNecessaryHookComplete = false;

    static {
        jspClassLoaderNames.add("org.apache.jasper.servlet.JasperLoader");
        jspClassLoaderNames.add("com.caucho.loader.DynamicClassLoader");
        jspClassLoaderNames.add("com.ibm.ws.jsp.webcontainerext.JSPExtensionClassLoader");
        jspClassLoaderNames.add("weblogic.servlet.jsp.JspClassLoader");
        jspClassLoaderNames.add("com.tongweb.jasper.servlet.JasperLoader");
        dubboNecessaryHookType.add("dubbo_preRequest");
        dubboNecessaryHookType.add("dubboRequest");
    }

    /**
     * 构造函数
     *
     * <p>初始化流程：</p>
     * <ol>
     *   <li>注册为 ClassFileTransformer（true 表示支持 retransform）</li>
     *   <li>扫描并注册所有带 @HookAnnotation 注解的 Hook 类</li>
     * </ol>
     *
     * @param inst Instrumentation 实例
     */
    public CustomClassTransformer(Instrumentation inst) {
        this.inst = inst;
        inst.addTransformer(this, true);
        addAnnotationHook();
    }

    /**
     * 释放资源
     *
     * <p>移除 ClassFileTransformer 并重新转换已 Hook 的类（恢复原始字节码）</p>
     */
    public void release() {
        inst.removeTransformer(this);
        retransform();
    }

    /**
     * 重新转换已加载的类
     *
     * <p>遍历所有已加载的类，对匹配 Hook 的类执行 retransformClasses，
     * 触发 transform 方法重新处理字节码（用于 Hook 卸载时恢复原始类）。</p>
     */
    public void retransform() {
        LinkedList<Class> retransformClasses = new LinkedList<Class>();
        Class[] loadedClasses = inst.getAllLoadedClasses();
        for (Class clazz : loadedClasses) {
            if (isClassMatched(clazz.getName().replace(".", "/"))) {
                if (inst.isModifiableClass(clazz) && !clazz.getName().startsWith("java.lang.invoke.LambdaForm")) {
                    try {
                        // hook已经加载的类，或者是回滚已经加载的类
                        inst.retransformClasses(clazz);
                    } catch (Throwable t) {
                        LogTool.error(ErrorType.HOOK_ERROR,
                                "failed to retransform class " + clazz.getName() + ": " + t.getMessage(), t);
                    }
                }
            }
        }
    }

    private void addHook(AbstractClassHook hook, String className) {
        if (hook.isNecessary()) {
            necessaryHookType.add(hook.getType());
        }
        String[] ignore = Config.getConfig().getIgnoreHooks();
        for (String s : ignore) {
            if (hook.couldIgnore() && (s.equals("all") || s.equals(hook.getType()))) {
                LOGGER.info("ignore hook type " + hook.getType() + ", class " + className);
                return;
            }
        }
        hooks.add(hook);
    }

    private void addAnnotationHook() {
        Set<Class> classesSet = AnnotationScanner.getClassWithAnnotation(SCAN_ANNOTATION_PACKAGE, HookAnnotation.class);
        for (Class clazz : classesSet) {
            try {
                Object object = clazz.newInstance();
                if (object instanceof AbstractClassHook) {
                    addHook((AbstractClassHook) object, clazz.getName());
                }
            } catch (Exception e) {
                LogTool.error(ErrorType.HOOK_ERROR, "add hook failed: " + e.getMessage(), e);
            }
        }
    }

    /**
     * 类字节码转换核心方法
     *
     * <p>处理流程：</p>
     * <ol>
     *   <li>记录 JAR 依赖路径（用于依赖检查）</li>
     *   <li>缓存 JSP ClassLoader</li>
     *   <li>遍历所有注册的 Hook，匹配目标类名</li>
     *   <li>使用 Javassist 修改匹配类的字节码</li>
     *   <li>更新必要 Hook 完成状态</li>
     *   <li>检测服务器类型</li>
     * </ol>
     *
     * @param loader              类加载器
     * @param className           类名（以 "/" 分隔）
     * @param classBeingRedefined 重新定义的类（retransform 时非 null）
     * @param domain              保护域
     * @param classfileBuffer     原始字节码
     * @return 修改后的字节码，如果无需修改返回 null
     */
    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain domain, byte[] classfileBuffer) throws IllegalClassFormatException {
        if (loader != null) {
            DependencyFinder.addJarPath(domain);
        }
        if (loader != null && jspClassLoaderNames.contains(loader.getClass().getName())) {
            jspClassLoaderCache.put(className.replace("/", "."), new SoftReference<ClassLoader>(loader));
        }
        for (final AbstractClassHook hook : hooks) {
            if (hook.isClassMatched(className)) {
                CtClass ctClass = null;
                try {
                    ClassPool classPool = new ClassPool();
                    addLoader(classPool, loader);
                    ctClass = classPool.makeClass(new ByteArrayInputStream(classfileBuffer));
                    if (loader == null) {
                        hook.setLoadedByBootstrapLoader(true);
                    }
                    classfileBuffer = hook.transformClass(ctClass);
                    if (classfileBuffer != null) {
                        checkNecessaryHookType(hook.getType());
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    if (ctClass != null) {
                        ctClass.detach();
                    }
                }
            }
        }
        serverDetector.detectServer(className, loader, domain);
        return classfileBuffer;
    }

    private void checkNecessaryHookType(String type) {
        if (!isNecessaryHookComplete && necessaryHookType.contains(type)) {
            necessaryHookType.remove(type);
            if (necessaryHookType.isEmpty()) {
                isNecessaryHookComplete = true;
            }
        }

        if (!isDubboNecessaryHookComplete && dubboNecessaryHookType.contains(type)) {
            dubboNecessaryHookType.remove(type);
            if (dubboNecessaryHookType.isEmpty()) {
                isDubboNecessaryHookComplete = true;
            }
        }
    }


    public boolean isClassMatched(String className) {
        for (final AbstractClassHook hook : getHooks()) {
            if (hook.isClassMatched(className)) {
                return true;
            }
        }
        return serverDetector.isClassMatched(className);
    }

    private void addLoader(ClassPool classPool, ClassLoader loader) {
        classPool.appendSystemPath();
        classPool.appendClassPath(new ClassClassPath(ModuleLoader.class));
        if (loader != null) {
            classPool.appendClassPath(new LoaderClassPath(loader));
        }
    }

    public HashSet<AbstractClassHook> getHooks() {
        return hooks;
    }

}
