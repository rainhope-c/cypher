import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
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

public class people {
    private static SpiderNews getDetails(String link, String html) {
        System.out.println(link);
        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews=link;

        Document document= Jsoup.parse(html);
        //主体
        Element article=document.getElementsByClass("layout rm_txt cf").first();
        if(article==null) {return null;}
        Element h1=article.getElementsByTag("h1").first();
        titleOfNews=h1.text();
        Element timeToDeal=article.getElementsByClass("col-1-1").first();
        dateOfNews=timeToDeal.text();
        Element source=timeToDeal.getElementsByTag("a").first();
        if (source != null) {
            sourceOfNews=source.text();
        }
        Element content=article.getElementsByClass("rm_txt_con cf").first();
        String text = "";
        if (content != null) {
            text = content.text();
        }
        if(text.length()>80) {
           text=text.substring(0,80);
        }
        return new SpiderNews(titleOfNews,sourceOfNews,dateOfNews,text,linkOfNews);
    }
    private static List<SpiderNews> getPeople(){
        List<SpiderNews> peopleNews=new ArrayList<>();
        String url="http://www.people.com.cn/";
        WebDriver driver = null;
        //webDriver
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        driver = new ChromeDriver(options);
        driver.get(url);

        //等待页面加载
        try{
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        }catch(Exception e){
            e.printStackTrace();
        }

        String html=driver.getPageSource();
        Document doc=Jsoup.parse(html);
        Element body=doc.getElementsByClass("sp_bg cf").first();
        for(Element li:body.getElementsByTag("li")) {
            Element a=li.getElementsByTag("a").first();
            String link=a.absUrl("href");
            if(!link.endsWith("html")){
                continue;
            }
            driver.get(link);
            try{
                JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

                wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
            }catch(Exception e){
                e.printStackTrace();
            }
            String html1=driver.getPageSource();
            peopleNews.add(getDetails(link,html1));
        }
        //首页板块获取新闻
        for(int i=1;i<=5;i++)
        {
            Element banKuai=doc.getElementById("lm"+Integer.toString(i));
            for(Element a:banKuai.getElementsByTag("a")) {
                String link=a.absUrl("href");
                System.out.println(link);
                if(link.isEmpty()){
                    break;
                }
                driver.get(link);
                try{
                    JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
                    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

                    wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
                }catch(Exception e){
                    e.printStackTrace();
                }
                String html2=driver.getPageSource();
                peopleNews.add(getDetails(link,html2));
            }
        }

        //


        driver.quit();
        return peopleNews;
    }

    public static String update(){
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        try {
            List<SpiderNews> update_news = getPeople();
            update_news.removeIf(Objects::isNull);
            String filePath = "src/main/resources/" + "peopleNews" + dateStr + ".json";
            File file = new File(filePath);

            // 检查文件是否存在，如果不存在，则创建
            if (!file.exists()) {
                file.createNewFile();
            }

            ObjectMapper objectMapper = new ObjectMapper();
            List<SpiderNews> existingSpiderNewsList = new ArrayList<>();

            // 如果文件非空，先读取已有内容
            if (file.length() > 0) {
                existingSpiderNewsList = new ArrayList<>(Arrays.asList(objectMapper.readValue(file, SpiderNews[].class)));
            }

            // 提取已存在的 URL
            Set<String> existingUrls = existingSpiderNewsList.stream()
                    .map(SpiderNews::getUrl)
                    .collect(Collectors.toSet());

            // 过滤出新内容
            List<SpiderNews> newSpiderNewsList = update_news.stream()
                    .filter(news -> !existingUrls.contains(news.getUrl()))
                    .toList();

            // 合并新内容
            existingSpiderNewsList.addAll(newSpiderNewsList);

            // 最后统一写入，防止前面覆盖
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingSpiderNewsList);
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public static void main(String[] args) {
        System.out.println(update());

    }
}
