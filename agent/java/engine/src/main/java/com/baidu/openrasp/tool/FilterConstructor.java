package com.baidu.openrasp.tool;

import org.yaml.snakeyaml.constructor.Constructor;

import java.util.HashSet;
import java.util.Set;

/**
 * 安全的 YAML 构造器
 *
 * <p>职责说明：</p>
 * <ul>
 *   <li>继承 SnakeYAML 的 Constructor 类</li>
 *   <li>限制 YAML 反序列化时可实例化的类（白名单机制）</li>
 *   <li>防止 YAML 反序列化漏洞攻击</li>
 * </ul>
 *
 * <p>安全考虑：</p>
 * <p>SnakeYAML 默认支持任意类的反序列化，可能导致远程代码执行。
 * 此类通过白名单机制，只允许 java.util.Map 类的反序列化，
 * 阻止恶意 YAML 配置文件的攻击。</p>
 *
 * @see Config#loadConfigFromFile(java.io.File, boolean)
 */
public class FilterConstructor extends Constructor {
    /** 允许反序列化的类白名单 */
    private static final Set<String> whiteClass = new HashSet<String>();
    static {
        whiteClass.add("java.util.Map");
    }

    /**
     * 重写类加载方法，实现白名单过滤
     *
     * @param name 类名
     * @return Class 对象
     * @throws ClassNotFoundException 如果类不在白名单中
     */
    @Override
    protected Class<?> getClassForName(String name) throws ClassNotFoundException {
        if (!whiteClass.contains(name)) {
            throw new ClassNotFoundException(String.format("Construct class '%s' is forbidden.", name));
        }
        return super.getClassForName(name);
    }
}
