
import com.hubu.WebAppApplication;
import com.hubu.service.IdGenService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * IdGen并发安全测试（验证多线程下无重复ID）
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppApplication.class)
public class IdGenConcurrentTest {

    @Autowired
    private IdGenService idGenService;

    // 并发线程数（模拟10个并发请求）
    private static final int THREAD_NUM = 10;
    // 每个线程生成ID次数（每个线程生成5个）
    private static final int ID_NUM_PER_THREAD = 5;
    // 存储所有生成的ID（用于判断是否重复）
    private final Set<Long> idSet = new HashSet<>();
    // 线程同步器（确保所有线程执行完再校验）
    private CountDownLatch countDownLatch;

    // 测试：多线程生成USER_ID，验证无重复
    @Test
    public void testConcurrentGenerateId() throws Exception {
        // 1. 初始化同步器（THREAD_NUM个线程，全部执行完后唤醒主线程）
        countDownLatch = new CountDownLatch(THREAD_NUM);

        // 2. 创建线程池（固定线程数）
        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_NUM);

        // 3. 提交线程任务
        for (int i = 0; i < THREAD_NUM; i++) {
            executorService.submit(new IdGenerateTask());
        }

        // 4. 等待所有线程执行完
        countDownLatch.await();
        // 关闭线程池
        executorService.shutdown();

        // 5. 校验结果：总生成数=THREAD_NUM*ID_NUM_PER_THREAD，且无重复
        int expectedTotal = THREAD_NUM * ID_NUM_PER_THREAD;
        Assert.assertEquals("并发生成ID总数错误", expectedTotal, idSet.size());
        System.out.println("测试通过：并发生成" + expectedTotal + "个ID，无重复，ID集合大小=" + idSet.size());
    }

    // 内部线程任务：生成ID并添加到Set（Set自动去重）
    private class IdGenerateTask implements Runnable {
        @Override
        public void run() {
            try {
                for (int i = 0; i < ID_NUM_PER_THREAD; i++) {
                    // 调用带锁的generateAutoId，确保并发安全
                    Long id = idGenService.generateAutoId("USER_ID");
                    // 加锁操作Set（避免多线程修改Set并发问题）
                    synchronized (idSet) {
                        idSet.add(id);
                    }
                    System.out.println("线程" + Thread.currentThread().getId() + "生成ID：" + id);
                }
            } catch (Exception e) {
                e.printStackTrace();
                Assert.fail("线程执行异常：" + e.getMessage());
            } finally {
                // 线程执行完，同步器计数-1
                countDownLatch.countDown();
            }
        }
    }
}