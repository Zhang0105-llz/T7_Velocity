package templatesTutorial;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;
import org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader;

import java.beans.XMLDecoder;
import java.io.*;
import java.util.List;

public class PrintInvitations {
    public static void main(String[] args) {
        try {
            // 1. 从 XML 文件读取数据
            XMLDecoder decoder = new XMLDecoder(new FileInputStream("friends.xml"));
            List<Person> friends = (List<Person>) decoder.readObject();
            decoder.close();

            System.out.println("数据加载成功，共 " + friends.size() + " 个朋友");

            // 2. 设置 Velocity 引擎
            VelocityEngine velocityEngine = new VelocityEngine();
            velocityEngine.setProperty(RuntimeConstants.RESOURCE_LOADERS, "classpath");
            velocityEngine.setProperty("resource.loader.classpath.class", ClasspathResourceLoader.class.getName());
            velocityEngine.init();

            // 3. 加载模板文件
            Template textTemplate = velocityEngine.getTemplate("templates/invitation_template.vm");
            Template htmlTemplate = velocityEngine.getTemplate("templates/invitation_template.html.vm");
            System.out.println("模板加载成功");

            // 4. 创建输出文件
            FileWriter textWriter = new FileWriter("invitations.txt");
            FileWriter htmlWriter = new FileWriter("invitations.html");

            // 5. 为每个朋友生成邀请函
            for (Person friend : friends) {
                // 调试：打印当前人员信息
                System.out.println("处理: " + friend.getFirstName() + " " + friend.getName() +
                        ", 地址: " + friend.getAddress().getStreet() + ", " + friend.getAddress().getTown());

                // 创建 Velocity 上下文并添加数据
                VelocityContext context = new VelocityContext();
                context.put("person", friend);

                // 根据性别设置称呼
                String salutation;
                if (friend.getGender() == Gender.MALE) {
                    salutation = "Mr.";
                } else if (friend.getGender() == Gender.FEMALE) {
                    salutation = "Ms.";
                } else {
                    salutation = "";
                }
                context.put("salutation", salutation);

                // 生成普通文本版本
                StringWriter textSw = new StringWriter();
                textTemplate.merge(context, textSw);
                textWriter.write(textSw.toString());
                textWriter.write("\n---\n\n");

                // 生成 HTML 版本
                StringWriter htmlSw = new StringWriter();
                htmlTemplate.merge(context, htmlSw);
                htmlWriter.write(htmlSw.toString());
                htmlWriter.write("<hr>\n\n");
            }

            textWriter.close();
            htmlWriter.close();
            System.out.println("普通文本邀请函已生成到 invitations.txt");
            System.out.println("HTML 格式邀请函已生成到 invitations.html");

        } catch (Exception e) {
            System.err.println("发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
}