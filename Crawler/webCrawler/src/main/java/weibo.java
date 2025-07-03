import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class weibo {
    static class Answer {
        public String name;
        public String summary;

        public Answer(String name, String summary) {
            this.name = name;
            this.summary = summary;
        }
        public String getName() {
            return name;
        }

        public String getSummary() {
            return summary;
        }
    }

    private String name;
    private String summary;
    private static Set<Cookie> getCookies(){

        String cookieString="SCF: Ao0vQjX2pRmst8_QY9Bw-p_XuurW_QDNmvfB9hnq1Zk_YfBIMmQo9YzB87ur4UTCPEq_UGI5MVGxh-uJVP5Jzyc.\n" +
                "SUB: _2A25FYZNSDeRhGe5O61UX9yzLzDSIHXVmHqqarDV8PUNbmtAbLVnckW9NdbOYX5Zrdab8MXzo4eh6BC6kKJnXqdb6\n" +
                "SUBP: 0033WrSXqPxfM725Ws9jqgMF55529P9D9WFQkFrKXoj4Z8OA_ILVc_Jk5JpX5KzhUgL.Fon7ehMcS0zNS0n2dJLoI7_adJH_qPxoIh57S7tt\n" +
                "ALF: 02_1754099714\n";
        String domain="weibo.com";
        Set<Cookie> cookies = new HashSet<>();

        // 将 cookie 字符串按换行符分割成多个键值对
        String[] cookieArray = cookieString.split("\n");

        for (String cookie : cookieArray) {
            if (cookie.trim().isEmpty()) continue;

            // 假设每个 cookie 的格式为 "name=value"
            String[] cookieParts = cookie.split(": ");
            if (cookieParts.length == 2) {
                String name = cookieParts[0].trim();
                String value = cookieParts[1].trim();

                Cookie c = new Cookie.Builder(name, value)
                        .domain("weibo.com")  // 正确设置 domain
                        .path("/")            // 合理的路径
                        .build();
                cookies.add(c);
            }
        }

        return cookies;
    }
    private static List<String> getHot(String html){
       List<String> hots = new ArrayList<>();
        Document doc= Jsoup.parse(html);
        Elements topics=doc.getElementsByTag("tr");
        for(Element topic:topics){
            Element a=topic.getElementsByTag("a").first();
            if (a != null) {
                String text=a.text();
                hots.add(text);
            }
        }
        return hots;
    }
    private static Answer getAIanswer(String name,String html){
        Document doc= Jsoup.parse(html);
        Elements body=doc.getElementsByClass("summarize_text_content");
        String summary="";
        for (Element bodyElement : body) {
            if (bodyElement != null) {
                summary+=bodyElement.text();
            }
        }
        System.out.println(summary);
        return new Answer(name,summary);
    }
    public static void toFile(){

        WebDriver driver = null;
        //webDriver
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");
        driver = new ChromeDriver(options);

        try {
            // 打开微博首页
            driver.get(" https://weibo.com/favicon.ico");
            // 加载并设置之前保存的 Cookie
            Set<Cookie> cookies = getCookies();  // 假设你从文件或数据库加载了 cookies
            // 注入每个 Cookie
            for (Cookie cookie : cookies) {
                driver.manage().addCookie(cookie);
            }
            // 刷新页面，确保 Cookie 生效
            driver.get("https://weibo.com");

        }catch (Exception e){
            e.printStackTrace();
        }
        //ALink_default_2ibt1 HotTopic_tit_eS4fv
        //https://weibo.com/hot/search
        driver.get("https://s.weibo.com/top/summary?click_from=index_rank_more&cate=realtimehot");
        String html=driver.getPageSource();
        List<String> hots=getHot(html);
        List<Answer> answers=new ArrayList<>();
        int index=0;
        for (String hot:hots){
            index++;
            System.out.println(index);
            System.out.println(hot);
            System.out.println("https://s.weibo.com/aisearch?q="+hot+"&Refer=weibo_aisearch");
            driver.get("https://s.weibo.com/aisearch?q="+hot+"&Refer=weibo_aisearch");
         try{
             Thread.sleep(2000);
         }catch (Exception e){
             e.printStackTrace();
         }

            html=driver.getPageSource();
            answers.add(getAIanswer(hot,html));
        }
        for(Answer answer:answers){
            System.out.println(answer.name);
            if (answer.summary.isEmpty()) continue;
            System.out.println(answer.summary);
        }
        driver.quit();
        // 使用 Jackson 序列化 List 为 JSON 并写入文件
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        try {
            String filePath = "src/main/resources/" + "weiboHot" + dateStr + ".json";
            File file = new File(filePath);

            // 检查文件是否存在，如果不存在，则创建
            if (!file.exists()) {
                file.createNewFile();
            }

            ObjectMapper objectMapper = new ObjectMapper();
            List<Answer> existingNewsList = new ArrayList<>();

            // 如果文件非空，先读取已有内容
            if (file.length() > 0) {
                existingNewsList = new ArrayList<>(Arrays.asList(objectMapper.readValue(file, Answer[].class)));
            }

            // 提取已存在的 name（或 summary）
            Set<String> existingNames = existingNewsList.stream()
                    .map(Answer::getName)  // 获取 name
                    .collect(Collectors.toSet());

            // 过滤出新内容
            List<Answer> update_answer = new ArrayList<>();  // 假设这是新的新闻列表
            List<Answer> newNewsList = update_answer.stream()
                    .filter(news -> !existingNames.contains(news.getName()))  // 基于 name 过滤
                    .toList();

            // 合并新内容
            existingNewsList.addAll(newNewsList);

            // 最后统一写入，防止前面覆盖
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingNewsList);
            System.out.println("Data written to file: " + filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        toFile();
    }
}
