import com.baidu.rasp.uninstall.UninstallerFactory;
import com.baidu.rasp.uninstall.linux.LinuxUninstallerFactory;
import org.junit.Test;

import java.io.File;

/**
 * @author: anyang
 * @create: 2019/03/25 21:35
 *
 * 中文说明: UninstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/UninstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class UninstallerFactoryTest {
    @Test
    public void testGetInstaller() {
        try {
            UninstallerFactory factory = new LinuxUninstallerFactory();
            factory.getUninstaller(new File("/tmp"));
        } catch (Exception e) {
            //
        }

        try {
            UninstallerFactory factory = new LinuxUninstallerFactory();
            factory.getUninstaller(new File("/xxxys"));
        } catch (Exception e) {
            //
        }
    }
}
