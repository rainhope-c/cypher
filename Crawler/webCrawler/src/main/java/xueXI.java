import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class xueXI {

    public static String getHeadline(){
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
       try{

            driver.get("https://www.xuexi.cn/");
           Thread.sleep(3000);

           WebElement elementToClick = driver.findElement(By.xpath("//span[normalize-space(text())='更多头条']"));

           elementToClick.click();

           WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
           wait.until(ExpectedConditions.urlContains("html"));  // 根据跳转后的URL部分内容来进行等待

           // 获取跳转后的URL
           String currentUrl = driver.getCurrentUrl();
           System.out.println("当前页面的URL: " + currentUrl);


       }catch(Exception e){
           e.printStackTrace();
       }
       return null;
    }

    public static void main(String[] args) {
        System.out.println(getHeadline());
    }

}
