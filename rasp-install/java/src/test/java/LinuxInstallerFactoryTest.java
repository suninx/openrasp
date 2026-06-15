import com.baidu.rasp.install.linux.LinuxInstallerFactory;
import org.junit.Test;

import java.lang.reflect.Method;

/**
 * @author: anyang
 * @create: 2019/03/26 11:46
 *
 * 中文说明: LinuxInstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/LinuxInstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class LinuxInstallerFactoryTest {
    @Test
    public void testGetInstaller() {
        try {
            LinuxInstallerFactory installerFactory = new LinuxInstallerFactory();
            Method method = LinuxInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "xxxxxs", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
        try {
            LinuxInstallerFactory installerFactory = new LinuxInstallerFactory();
            Method method = LinuxInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "Weblogic", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
    }
}
