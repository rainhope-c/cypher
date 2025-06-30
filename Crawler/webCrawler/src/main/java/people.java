import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class people {
    private static News getDetails(String link,String html) {
        News thisNews;
        System.out.println("inside getDetails");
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
        System.out.println(titleOfNews);
        Element timeToDeal=article.getElementsByClass("col-1-1").first();
        dateOfNews=timeToDeal.text();
        Element source=timeToDeal.getElementsByTag("a").first();
        if (source != null) {
            sourceOfNews=source.text();
        }
        Element content=article.getElementsByClass("rm_txt_con cf").first();
        String con="";
        if (content != null) {
            con=content.text();
        }
        if(!con.isEmpty()) {
            return new News(titleOfNews, sourceOfNews, dateOfNews, content.text(), link);
        }
        return null;
    }
    private static List<News> getPeople(){
        List<News> peopleNews=new ArrayList<>();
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

    public static void main(String[] args) {
        try {
            Date date = new Date();
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            String dateStr = formatter.format(date);
            List<News> newsList = getPeople();
            // 使用 Jackson 将 List 转换为 JSON
            ObjectMapper objectMapper = new ObjectMapper();
            // 使用 writerWithDefaultPrettyPrinter() 来格式化输出
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File("people" + dateStr + ".json"), newsList);
        }catch (Exception e) {
            e.printStackTrace();
        }

    }
}
