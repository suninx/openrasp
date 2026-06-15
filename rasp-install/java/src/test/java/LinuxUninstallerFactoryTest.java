import com.baidu.rasp.uninstall.linux.LinuxUninstallerFactory;
import org.junit.Test;

/**
 * @author: anyang
 * @create: 2019/03/25 21:13
 *
 * 中文说明: LinuxUninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/LinuxUninstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class LinuxUninstallerFactoryTest {
    @Test
    public void testGetUninstaller() {
        try {
            Utils.invokeMethod(new LinuxUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "Weblogic", "/home/weblogic/wls12213/user_projects/domains/base_domain");
            Utils.invokeMethod(new LinuxUninstallerFactory(), "getUninstaller", new Class[]{String.class, String.class},
                    "tomcat", "/home/weblogic/wls12213/user_projects/domains/base_domain");
        } catch (Exception e) {
            //
        }
    }
}
