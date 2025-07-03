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
import java.util.*;
import java.util.stream.Collectors;

public class ifeng {
private  static News getDetails(String link, String html){

    System.out.println(link);
    String dateOfNews = "";
    String sourceOfNews = "";
    String titleOfNews = "";
    Document doc= Jsoup.parse(html);
    Element body=doc.getElementsByClass("index_content_rWEsV clearfix").first();
    if(body!=null){
       Element title=body.getElementsByTag("h1").first();
        if (title != null) {
            titleOfNews=title.text();
        }
        Element info=body.getElementsByTag("p").first();
        Element date=info.getElementsByClass("index_date_RDRuA").first();
        if (date != null) {
            dateOfNews=date.text();
        }
        Element source=info.getElementsByClass("index_source_EZq0n").first();
        if (source != null) {
            sourceOfNews=source.text();
        }
        Element content=body.getElementsByClass("index_main_content_5ZiaU").first();
        String text= null;
        if (content != null) {
            text = content.text();
        }
        if (text != null && text.length() > 80) {
            text = text.substring(0, 80);
        }
        return new News(titleOfNews,sourceOfNews,dateOfNews,text,link);
    }
    body=doc.getElementsByClass("index_artical_-6O-z").first();
    if(body!=null){
        Element title=body.getElementsByTag("h1").first();
        if (title != null) {
            titleOfNews=title.text();
        }
        Element info=body.getElementsByClass("index_textTitle_FfG9x").first();
        Element date=info.getElementsByClass("index_timeBref_20hzr").first();
        if (date != null) {
            dateOfNews=date.text();
        }
        Element source=info.getElementsByClass("index_sourceTitle_Vj75f").first();
        if (source != null) {
            sourceOfNews=source.text();
        }
       Element content=body.getElementsByClass("index_text_D0U1y").first();
        String text= null;
        if (content != null) {
            text = content.text();
        }
        if (text != null && text.length() > 80) {
            text = text.substring(0, 80);
        }
        return new News(titleOfNews,sourceOfNews,dateOfNews,text,link);
    }
    return null;
}
private static List<News> getNewsByClass(Element list, WebDriver driver) {
    List<News> newsList = new ArrayList<>();
    Elements elements = list.getElementsByTag("a");
    for (Element element : elements) {
        String link = element.attr("href");
        if (link.isEmpty()) {
            break;
        }
        // 判断 URL 是否以 http 或 https 开头
        if (link.startsWith("http://") || link.startsWith("https://")) {
            if(link.startsWith("https://car.")){
                continue;
            }
            driver.get(link);
        }
        else{
            continue;
        }
        try {
            JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            wait.until(driver1 -> jsExecutor.executeScript("return document.readyState").equals("complete"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        String html = driver.getPageSource();
        newsList.add(getDetails(link, html));
    }
    return newsList;
}
private static List<News> getIfengNews(){
    List<News> newsList = new ArrayList<>();
    String url="https://www.ifeng.com/";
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
    String html = driver.getPageSource();
    Document doc = Jsoup.parse(html);
    String className="index_news_box_pyoJA clearfix";
    Element list1=doc.getElementsByClass("index_news_box_pyoJA clearfix").first();
    if (list1 != null) {
        newsList.addAll(getNewsByClass(list1,driver));
    }
    Element lsit2=doc.getElementsByClass("index_news_box_Q-yW- clearfix").first();
    if (lsit2 != null) {
        newsList.addAll(getNewsByClass(lsit2,driver));
    }
    Element list3=doc.getElementsByClass("index_news_box_vSZIT clearfix").first();
    if (list3 != null) {
        newsList.addAll(getNewsByClass(list3,driver));
    }
    Element lsit4=doc.getElementsByClass("index_news_box_vXDGr clearfix").first();
    if (lsit4 != null) {
        newsList.addAll(getNewsByClass(lsit4,driver));
    }
    Element list5=doc.getElementsByClass("index_news_box_e0RBP clearfix").first();
    if (list5 != null) {
        newsList.addAll(getNewsByClass(list5,driver));
    }
    Element list6 =doc.getElementsByClass("index_news_box_-bQNm clearfix").first();
    if (list6 != null) {
        newsList.addAll(getNewsByClass(list6,driver));
    }
    Element list7 =doc.getElementsByClass("index_hot_box_Ztoic").first();
    if (list7 != null) {
        newsList.addAll(getNewsByClass(list7,driver));
    }
    Element list8 =doc.getElementsByClass("index_yaowen_center_box_WZYJV").first();
    if (list8 != null) {
        newsList.addAll(getNewsByClass(list8,driver));
    }
    driver.quit();
    return newsList;
}
public static String update(){
    Date date = new Date();
    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
    String dateStr = formatter.format(date);
    try {
        List<News> update_news = getIfengNews();
        update_news.removeIf(Objects::isNull);


        String filePath = "src/main/resources/" + "ifengNews" + dateStr + ".json";
        File file = new File(filePath);

        // 检查文件是否存在，如果不存在，则创建
        if (!file.exists()) {
            file.createNewFile();
        }

        ObjectMapper objectMapper = new ObjectMapper();
        List<News> existingNewsList = new ArrayList<>();

        // 如果文件非空，先读取已有内容
        if (file.length() > 0) {
            existingNewsList = new ArrayList<>(Arrays.asList(objectMapper.readValue(file, News[].class)));
        }

        // 提取已存在的 URL
        Set<String> existingUrls = existingNewsList.stream()
                .map(News::getUrl)
                .collect(Collectors.toSet());

        // 过滤出新内容
        List<News> newNewsList = update_news.stream()
                .filter(news -> !existingUrls.contains(news.getUrl()))
                .toList();

        // 合并新内容
        existingNewsList.addAll(newNewsList);

        // 最后统一写入，防止前面覆盖
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingNewsList);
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
