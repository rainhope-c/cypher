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

public class xueXI {

    public static String getDetails(){
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        driver.get("https://www.xuexi.cn/");
        try{
            Thread.sleep(5000);

        }catch(InterruptedException e){
            e.printStackTrace();
        }
        // 找到“更多头条”按钮，根据 className 查找
        WebElement moreButton = driver.findElement(By.className("moreUrl"));

        // 模拟点击（可加 Actions 增强）
        Actions actions = new Actions(driver);
        actions.moveToElement(moreButton).click().perform();
        // 等待跳转
        try{
            Thread.sleep(5000);
        }catch(InterruptedException e){
            e.printStackTrace();
        }

        // 打印当前 URL 验证是否跳转
        return driver.getCurrentUrl();
    }

    public static void main(String[] args) {
        System.out.println(getDetails());
    }

}
