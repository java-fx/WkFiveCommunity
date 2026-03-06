import com.hubu.WebAppApplication;
import com.hubu.service.IdGenService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author : fengx
 * @since : 2019/2/26 08:39
 *
 * @version 1.0
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppApplication.class)
public class IdGenTest {

    @Autowired
    IdGenService idGenService;

    // 测试1：生成普通数字ID（USER_ID，不复位）
    @Test
    public void testGenerateNumericId() throws Exception {
        // 1. 首次调用（预期：100 + 1 = 101）
        Long firstId = idGenService.generateNumericId("USER_ID");
        Assert.assertEquals(101L, firstId.longValue());

        // 2. 第二次调用（预期：101 + 1 = 102）
        Long secondId = idGenService.generateNumericId("USER_ID");
        Assert.assertEquals(102L, secondId.longValue());

        System.out.println("测试1通过：USER_ID生成结果=" + firstId + "、" + secondId);
    }

    // 测试2：生成带日期格式的ID（ORDER_ID，按日复位）
    @Test
    public void testGenerateDateId() throws Exception {
        // 1. 获取当前日期（格式：yyyyMMdd）
        String today = new SimpleDateFormat("yyyyMMdd").format(new Date());

        // 2. 生成ID（预期：today-1，因last_update是昨天，触发复位）
        String orderId = idGenService.generateDateId("ORDER_ID");

        System.out.println(orderId);
        String expectedPrefix = today + "-1"; // 复位后从startValue=1开始

        // 3. 断言格式和值正确
        Assert.assertTrue("订单ID格式错误，应为" + expectedPrefix, orderId.startsWith(expectedPrefix));

        System.out.println("测试2通过：ORDER_ID生成结果=" + orderId);
    }

    // 测试3：生成自定义格式的ID（GOODS_ID，按月复位）
    @Test
    public void testGenerateStringId() throws Exception {
        // 1. 生成商品ID（预期：GOODS-1000，因last_update是上月，触发复位）
        String firstGoodsId = idGenService.generateStringId("GOODS_ID");
        Assert.assertEquals("GOODS-1000", firstGoodsId);

        // 2. 第二次生成（步长2，预期：GOODS-1002）
        String secondGoodsId = idGenService.generateStringId("GOODS_ID");
        Assert.assertEquals("GOODS-1002", secondGoodsId);

        System.out.println("测试3通过：GOODS_ID生成结果=" + firstGoodsId + "、" + secondGoodsId);
    }

    // 测试4：带自定义参数的ID生成
    @Test
    public void testGenerateIdWithArgs() throws Exception {
        // 1. 修改GOODS_ID的格式为"GOODS-{0}-{1}"（{1}为自定义参数）
        // （实际场景中可通过DAO修改，此处简化为直接调用带参数的方法）
        String goodsId = idGenService.generateId("GOODS_ID", "ELECTRONIC"); // {1}="ELECTRONIC"

        // 2. 断言格式正确（预期：GOODS-1004-ELECTRONIC，因前两次生成到1002，步长2）
        Assert.assertTrue("带参数的商品ID格式错误", goodsId.startsWith("GOODS-") && goodsId.endsWith("-ELECTRONIC"));

        System.out.println("测试4通过：带参数的GOODS_ID=" + goodsId);
    }


    @Test
    public void t1(){
        String seqId = "report";
        idGenService.lock(seqId);
      try{
        //  IdGen idGen = idGenService.generateId(seqId);
          // System.out.println(idGen);
          // 201902260001
          System.out.println(idGenService.generateNumericId(seqId));
      }catch (Exception e){

      }finally {
          idGenService.unlock(seqId);
      }
    }

    @Test
    public void t2(){
        String seqId = "report";
        idGenService.lock(seqId);
        try{
             System.out.println(idGenService.generateStringId(seqId));

        }catch (Exception e){

        }finally {
            idGenService.unlock(seqId);
        }
    }

    // 测试1：生成普通数字ID（USER_ID，不复位）
    @Test
    public void testUserId() throws Exception {
        System.err.println( idGenService.generateDateId("student_seq"));

    }

    public static void main(String[] args) throws Exception {
        System.out.println(new Date());
    }

}
