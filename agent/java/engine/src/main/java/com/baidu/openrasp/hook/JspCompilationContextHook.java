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

package com.baidu.openrasp.hook;

import com.baidu.openrasp.HookHandler;
import com.baidu.openrasp.tool.annotation.HookAnnotation;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;

import java.io.IOException;

/**
 * Created by lxk on 7/8/17.
 * All rights reserved
 *
 * 中文说明: JspCompilationContextHook 定义具体拦截点、匹配目标类方法, 并把运行时参数转换为 OpenRASP 检测事件。
 *
 * 所属位置: agent/java/engine/src/main/java/com/baidu/openrasp/hook/JspCompilationContextHook.java。
 * 阅读重点: 关注目标类名、目标方法签名、参数下标、事件类型和异常兜底策略。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
@HookAnnotation
public class JspCompilationContextHook extends AbstractClassHook {
    /**
     * (none-javadoc)
     *
     * @see AbstractClassHook#getType()
     */
    @Override
    public String getType() {
        return "writeFile";
    }

    /**
     * (none-javadoc)
     *
     * @see AbstractClassHook#isClassMatched(String)
     */
    @Override
    public boolean isClassMatched(String className) {
        return "org/apache/jasper/JspCompilationContext".equals(className);
    }

    /**
     * (none-javadoc)
     *
     * @see com.baidu.openrasp.hook.AbstractClassHook#hookMethod(CtClass)
     */
    @Override
    protected void hookMethod(CtClass ctClass) throws IOException, CannotCompileException, NotFoundException {
        String srcBefore = getInvokeStaticSrc(HookHandler.class, "preShieldHook", "");
        insertBefore(ctClass, "compile", "()V", srcBefore);
        String srcAfter = getInvokeStaticSrc(HookHandler.class, "postShieldHook", "");
        insertAfter(ctClass, "compile", "()V", srcAfter, true);
    }

}
