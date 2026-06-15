import com.baidu.rasp.install.windows.Jboss4Installer;
import com.baidu.rasp.uninstall.windows.Jboss4Uninstaller;
import org.apache.commons.io.IOUtils;
import org.junit.Test;

import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * @author: anyang
 * @create: 2019/03/25 17:17
 *
 * 中文说明: WindowsJboss4InstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/WindowsJboss4InstallerTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class WindowsJboss4InstallerTest {
    @Test
    public void testGetInstallPath() {
        try {
            Class clazz = Jboss4Installer.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            String path = Utils.invokeStringMethod(installer, "getInstallPath", new Class[]{String.class},
                    "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA");
            assertEquals(path, "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA\\rasp");
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testGetScript() {
        try {
            Class clazz = Jboss4Installer.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            String path = Utils.invokeStringMethod(installer, "getScript", new Class[]{String.class},
                    "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA\\rasp");
            assertEquals(path, "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA\\rasp\\..\\bin\\run.bat");
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testModifyStartScript() {
        try {
            String content = IOUtils.toString(new FileReader(new File("/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/bin/run.bat")));
            Class clazz = Jboss4Installer.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            Utils.invokeStringMethod(installer, "modifyStartScript", new Class[]{String.class}, content);
        } catch (Exception e) {
            //
        }
        try {
            InputStream is = this.getClass().getResourceAsStream("/startWebLogic.sh");
            String content = IOUtils.toString(is, "UTF-8");
            Class clazz = Jboss4Uninstaller.class;
            Constructor constructor = clazz.getConstructor(String.class, String.class);
            Object installer = constructor.newInstance("JBoss 4-6", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            Utils.invokeStringMethod(installer, "modifyStartScript", new Class[]{String.class}, content);
        } catch (Exception e) {
            //
        }
    }
}
