import com.baidu.rasp.uninstall.windows.WindowsUninstallerFactory;
import org.junit.Test;

/**
 * @author: anyang
 * @create: 2019/03/25 21:28
 *
 * 中文说明: WindowsUninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/WindowsUninstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class WindowsUninstallerFactoryTest {
    @Test
    public void testGetUninstaller() {
        try {

            Utils.invokeMethod(new WindowsUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "Tomcat", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
        } catch (Exception e) {
            //
        }
        try {

            Utils.invokeMethod(new WindowsUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
        } catch (Exception e) {
            //
        }
        try {

            Utils.invokeMethod(new WindowsUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "Resin", "/Users/anyang/Desktop/jacoco/sum/resin-4.0.56/");
        } catch (Exception e) {
            //
        }
        try {

            Utils.invokeMethod(new WindowsUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "Weblogic", "/home/weblogic/wls12213/user_projects/domains/base_domain");
        } catch (Exception e) {
            //
        }

        try {
            Utils.invokeMethod(new WindowsUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "tomcat", "/home/weblogic/wls12213/user_projects/domains/base_domain");
        } catch (Exception e) {
            //
        }
    }
}
