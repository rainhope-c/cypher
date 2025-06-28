import io.github.bonigarcia.wdm.WebDriverManager;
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

public class xueXI {

    public static String getHeadlines(){
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        try{
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        }catch(Exception e){
            e.printStackTrace();
        }
        driver.get("https://www.xuexi.cn/72ac54163d26d6677a80b8e21a776cfa/9a3668c13f6e303932b5e0e100fc248b.html");
        try{
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        }catch(Exception e){
            e.printStackTrace();
        }
        // 使用 CSS 选择器来定位
        WebElement element = driver.findElement(By.cssSelector(".text-link-item-title .text"));
        element.click();
        try{
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        }catch(Exception e){
            e.printStackTrace();
        }
        System.out.println(driver.getCurrentUrl());
       driver.quit();
       return null;
    }

    public static void main(String[] args) {
        System.out.println(getHeadlines());
    }

}
