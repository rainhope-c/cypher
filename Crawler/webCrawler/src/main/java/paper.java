import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class paper {
    public static SpiderNews getDetails(String link, String htmltext) throws IOException{
        Document doc= Jsoup.parse(htmltext);
        Element text=doc.getElementsByClass("index_wrapper__L_zqV").first();
        if (text != null) {
            Element title=text.getElementsByTag("h1").first();
            Element info=text.getElementsByClass("index_left__LfzyH").first();
            System.out.println();
            if (info != null) {
                Element date=info.getElementsByTag("span").first();

            }
        }

        return null;
    }

    public static List<SpiderNews> getSinaNews() throws IOException{
        List<SpiderNews> spiderNewsList = new ArrayList<>();


        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--disable-gpu", "--blink-settings=imagesEnabled=false");
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        driver.get("https://www.thepaper.cn/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        //
        try{

        }catch (Exception e){
            e.printStackTrace();
        }

        return null;
    }

    public static void main(String[] args) {
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--disable-gpu", "--blink-settings=imagesEnabled=false");
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        driver.get("https://www.thepaper.cn/");
       try{
           Thread.sleep(5000);
       }catch (Exception e){
           e.printStackTrace();
       }



    }
}
