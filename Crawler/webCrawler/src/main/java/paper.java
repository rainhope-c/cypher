import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class paper {
    public static News getDetails(String link,String htmltext) throws IOException{
        return null;
    }

    public static List<News> getSinaNews() throws IOException{
        List<News> newsList = new ArrayList<>();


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
}
