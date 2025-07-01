import io.github.bonigarcia.wdm.WebDriverManager;
import org.asynchttpclient.ClientStats;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class xueXI {

    public static List<String[]> getHeadlines(){
        List<String[]> list = new ArrayList<>();
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        driver.get("https://www.xuexi.cn/72ac54163d26d6677a80b8e21a776cfa/9a3668c13f6e303932b5e0e100fc248b.html");
        try{
           Thread.sleep(10000);
        }catch(Exception e){
            e.printStackTrace();
        }
       String html=driver.getPageSource();
        Document doc = Jsoup.parse(html);
        Element a=doc.getElementById("page-main");
        Elements headlines = a.getElementsByClass("text-link-item-title");
        if(headlines.isEmpty()){
            driver.quit();
            return null;
        }
        for(int i=1; i<=8; i++){
            System.out.println(headlines);
            System.out.println("aaa");
            Element headline=headlines.get(i);
            Element title = headline.getElementsByClass("text-wrap").first();
            Element date=headline.getElementsByClass("extra-wrap").first();
            if (title != null&&date!=null) {
                String[] head ={title.text(),date.text()};
                list.add(head);
            }
        }
        driver.quit();
        return list;
    }

    public static void main(String[] args) {
       List<String[]> list= getHeadlines();
       if(list==null){
           System.out.println("未找到");
       }
        else{for (String[] array : list) {
            System.out.println(array[0] + " " + array[1]);
        }
        }
    }

}
