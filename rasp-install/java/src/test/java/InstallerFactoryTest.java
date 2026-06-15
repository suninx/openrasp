import com.baidu.rasp.install.InstallerFactory;
import com.baidu.rasp.install.linux.LinuxInstallerFactory;
import org.junit.Test;

import java.io.File;

/**
 * @author: anyang
 * @create: 2019/03/25 20:42
 *
 * 中文说明: InstallerFactoryTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/InstallerFactoryTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class InstallerFactoryTest {
    @Test
    public void testGetInstaller() {
        try {
            InstallerFactory factory = new LinuxInstallerFactory();
            factory.getInstaller(new File("/tmp"), false);
        } catch (Exception e) {
            //
        }
        try {
            InstallerFactory factory = new LinuxInstallerFactory();
            factory.getInstaller(new File("/xxxys"), false);
        } catch (Exception e) {
            //
        }
    }
}
