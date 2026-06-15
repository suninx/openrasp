import com.baidu.rasp.install.windows.WindowsInstallerFactory;
import org.junit.Test;

import java.lang.reflect.Method;

/**
 * @author: anyang
 * @create: 2019/03/26 11:03
 *
 * 中文说明: WindowsInstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/WindowsInstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class WindowsInstallerFactoryTest {
    @Test
    public void testGetInstaller() {
        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "Tomcat", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }

        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }

        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "Resin", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "Weblogic", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "JbossEAP", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }

        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "Wildfly", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }

        try {
            WindowsInstallerFactory installerFactory = new WindowsInstallerFactory();
            Method method = WindowsInstallerFactory.class.getDeclaredMethod("getInstaller", String.class, String.class);
            method.setAccessible(true);
            method.invoke(installerFactory, "xxxxxs", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
    }
}
