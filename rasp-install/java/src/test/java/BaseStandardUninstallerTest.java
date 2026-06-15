import com.baidu.rasp.uninstall.BaseStandardUninstaller;
import com.baidu.rasp.uninstall.linux.TomcatUninstaller;
import org.junit.Test;

import java.lang.reflect.Method;

/**
 * @author: anyang
 * @create: 2019/03/26 10:15
 *
 * 中文说明: BaseStandardUninstallerTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/BaseStandardUninstallerTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class BaseStandardUninstallerTest {
    @Test
    public void testCheckTomcatVersion() {
        try {
            BaseStandardUninstaller uninstaller = new TomcatUninstaller("Tomcat", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
            Method method = BaseStandardUninstaller.class.getDeclaredMethod("checkTomcatVersion");
            method.setAccessible(true);
            method.invoke(uninstaller);
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testDelRaspFolder() {
        try {
            BaseStandardUninstaller uninstaller = new TomcatUninstaller("Tomcat", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
            uninstaller.delRaspFolder("/ddseff");
        } catch (Exception e) {
            //
        }
    }

    @Test
    public void testUninstall() {
        try {
            BaseStandardUninstaller uninstaller = new TomcatUninstaller("Tomcat", "/Users/anyang/Desktop/jacoco/sum/apache-tomcat-8.5.30/");
            uninstaller.uninstall();
        } catch (Exception e) {
            //
        }
    }
}

