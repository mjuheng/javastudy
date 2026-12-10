import com.huangch.cloud.BootApplication;
import com.huangch.cloud.utils.office.WordUtils;
import com.huangch.cloud.utils.thread.ThreadPoolMonitor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author huangch
 * @date 2023-07-31
 */
@SuppressWarnings("all")
@Slf4j
@SpringBootTest(classes = BootApplication.class)
public class BootTest {

    @Resource
    private ThreadPoolMonitor threadPoolMonitor;
    @Resource
    private WordUtils wordUtils;

    @Test
    public void demo() throws Exception {
        System.out.println("[{\"appoint\":\"1\",\"createTime\":\"2026-06-26 14:26:07.709\",\"endTime\":\"2026-06\",\"id\":\"2070393150201307137\",\"isQuit\":\"离任\",\"post\":\"董事长\",\"rankLevel\":\"厂级\",\"startTime\":\"2026-01\",\"unitCode\":\"11418\",\"unitId\":\"11418\",\"unitName\":\"桓仁金山热电有限公司\",\"updateTime\":\"2026-06-26 14:46:59.222\"}]".length());
    }
}
