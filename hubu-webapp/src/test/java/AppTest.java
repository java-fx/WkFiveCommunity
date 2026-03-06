import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.hubu.WebAppApplication;
import com.hubu.entity.Role;
import com.hubu.entity.User;
import com.hubu.service.RoleManage;
import com.hubu.service.RoleService;
import com.hubu.service.UserService;
import com.hubu.util.AppContext;
import com.hubu.util.BCryptPasswordEncoder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = WebAppApplication.class)
public class AppTest {


    @Autowired
    private UserService userService;



    @Test

    public void test() throws Exception {

        User user = new User();
        user.setId(43);
        user.setLoginName("xjPoliceCollege");
        user.setNickName("xjPoliceCollege");
        user.setPassword("xjc2025!");

        // 设置角色ID集合
        user.setRoleIds(Sets.newHashSet(1,2));
        // 设置菜单ID集合
        user.setMenuIds(Sets.newHashSet(1,2));

        user.setPassword(new BCryptPasswordEncoder().encode(user.getPassword()));
        System.err.println("pwd:"+user.getPassword());

       System.out.println("user::::"+user);

        userService.addOrUpdate(user);

       // userManage.addOrUpdate(user);
     //   System.err.println(userService.findAll());

    }

    @Test
    public void test1() throws Exception {
        User user = userService.findByLoginName("test20251222");
        System.err.println(user.getRoleList());
        System.err.println(user.getPermissionsList());

    }






}
