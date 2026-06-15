import org.apache.commons.io.IOUtils;
import org.junit.Test;

import java.io.InputStream;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * @author: anyang
 * @create: 2019/03/25 17:53
 *
 * 中文说明: LinuxWeblogicUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/LinuxWeblogicUninstallerTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class LinuxWeblogicUninstallerTest {
    @Test
    public void testGetInstallPath() {
        try {
            Class clazz = com.baidu.rasp.uninstall.linux.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "/home/weblogic/wls12213/user_projects/domains/base_domain/");
            String path = Utils.invokeStringMethod(installer, "getInstallPath", new Class[]{String.class},
                    "/home/weblogic/wls12213/user_projects/domains/base_domain");
            assertEquals(path, "/home/weblogic/wls12213/user_projects/domains/base_domain/rasp/");
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testGetScript() {
        try {
            Class clazz = com.baidu.rasp.uninstall.linux.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "/home/weblogic/wls12213/user_projects/domains/base_domain/");
            String path = Utils.invokeStringMethod(installer, "getScript", new Class[]{String.class},
                    "/home/weblogic/wls12213/user_projects/domains/base_domain/rasp");
            assertEquals(path, "/home/weblogic/wls12213/user_projects/domains/base_domain/bin/startWebLogic.sh");
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testRecoverStartScript() {
        try {
            InputStream is = this.getClass().getResourceAsStream("/startWebLogic.sh");
            String content = IOUtils.toString(is, "UTF-8");
            Class clazz = com.baidu.rasp.uninstall.linux.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "/home/weblogic/wls12213/user_projects/domains/base_domain/");
            Utils.invokeStringMethod(installer, "recoverStartScript", new Class[]{String.class}, content);
        } catch (Exception e) {
            //
        }
    }
}
