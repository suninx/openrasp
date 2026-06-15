import org.apache.commons.io.IOUtils;
import org.junit.Test;
import org.junit.Ignore;

import java.io.InputStream;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * @author: anyang
 * @create: 2019/03/25 21:21
 *
 * 中文说明: WindowsWeblogicUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/WindowsWeblogicUninstallerTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class WindowsWeblogicUninstallerTest {
    @Ignore
    @Test
    public void testGetInstallPath() {
        try {
            Class clazz = com.baidu.rasp.uninstall.windows.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "c:\\wls12213\\user_projects\\domains\\base_domain");
            String path = Utils.invokeStringMethod(installer, "getInstallPath", new Class[]{String.class},
                    "c:\\wls12213\\user_projects\\domains\\base_domain");
            assertEquals(path, "c:\\wls12213\\user_projects\\domains\\base_domain\\rasp");
        } catch (Exception e) {
            //
        }
    }

    @Test
    @Ignore
    public void testGetScript() {
        try {
            Class clazz = com.baidu.rasp.uninstall.windows.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "c:\\wls12213\\user_projects\\domains\\base_domain");
            String path = Utils.invokeStringMethod(installer, "getScript", new Class[]{String.class},
                    "c:\\wls12213\\user_projects\\domains\\base_domain\\rasp");
            assertEquals(path, "c:\\wls12213\\user_projects\\domains\\base_domain\\rasp\\..\\bin\\startWebLogic.cmd");
        } catch (Exception e) {
            //
        }
    }

    @Test
    @Ignore
    public void testRecoverStartScript() {
        try {
            InputStream is = this.getClass().getResourceAsStream("/startWebLogic.cmd");
            String content = IOUtils.toString(is, "UTF-8");
            Class clazz = com.baidu.rasp.uninstall.windows.WeblogicUninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("Weblogic", "c:\\wls12213\\user_projects\\domains\\base_domain\\rasp");
            Utils.invokeStringMethod(installer, "recoverStartScript", new Class[]{String.class}, content);
        } catch (Exception e) {
            //
        }
    }
}
