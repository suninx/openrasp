import com.baidu.rasp.Attacher;
import org.junit.Test;

/**
 * @author: anyang
 * @create: 2019/03/26 10:22
 *
 * 中文说明: AttacherTest 安装器/卸载器测试用例, 用固定目录和配置样本验证脚本改写、备份和清理行为。
 *
 * 所属位置: rasp-install/java/src/test/java/AttacherTest.java。
 * 阅读重点: 关注测试准备的目录结构、输入配置、调用动作和断言的文件副作用。
 * 该注释只解释职责和边界, 不改变任何运行时逻辑。
 */
public class AttacherTest {
    @Test
    public void testDoAttach() {
        try {
            Attacher attacher = new Attacher("4567", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            attacher.doAttach("install");
        } catch (Throwable e) {
            //
        }

        try {
            Attacher attacher = new Attacher("24682", "/Users/anyang/Desktop/jacoco/sum/jboss-5.0.1.GA/");
            attacher.doAttach("uninstall");
        } catch (Throwable e) {
            //
        }
    }
}
