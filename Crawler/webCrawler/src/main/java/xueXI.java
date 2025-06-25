import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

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
        String htmltext = driver.getPageSource();
        driver.quit();
        //jsoup
        Document doc= Jsoup.parse(htmltext);
        Element headline=doc.getElementsByClass("text").first();
        if (headline != null) {
            return headline.text();
        }
        return "";
    }

    public static void main(String[] args) {
        System.out.println(getDetails());
    }

}
