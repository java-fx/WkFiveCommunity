import com.google.common.collect.Lists;

import java.util.List;

public class Test1 {


    public static void main(String[] args) {


        List<String> list = Lists.newArrayList("https://picsum.photos/id/1005/120/120",
                "d://test/usr/xj-data\\class_style\\1\\\\dcb28363-a4dc-4ef5-a767-e792aa1ee5e0.pdf",
                "d://test/usr/xj-data\\class_style\\1\\\\01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf");

        System.err.println(list.contains("d://test/usr/xj-data\\class_style\\1\\\\01e13420-6a0a-45c4-9ee6-64cecbc30b67.pdf"));
    }
}
