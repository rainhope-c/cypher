
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class sina {
    public static News getDetails(String link) throws IOException {
        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews=link;
        String keywordOfNews;
        String summaryOfNews;
        List<News> newsList = new ArrayList<>();
        WebDriver driver = null;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();

        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式

        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);
        driver.get(link);
        try{
            Thread.sleep(2000);

        }catch(InterruptedException e){
            e.printStackTrace();
        }
        String htmltext = driver.getPageSource();
        driver.quit();
        //jsoup
        Document doc2= Jsoup.parse(htmltext);
        Element article1 = doc2.getElementsByTag("article").first();
        if(article1!=null){
            Element title=article1.select("h1").first();
            if (title != null) {
                titleOfNews=title.text();
            }
            Element content=article1.getElementsByClass("art_pic_card art_content").first();
            Element element = doc2.select("div.media_focus").first();
            if (element != null) {

                Element media = element.select("h2").first();
                Element time = element.getElementsByClass("weibo_time_day").first();
                if (media != null) {
                    sourceOfNews=media.text();
                }
                if (time != null) {
                    dateOfNews=time.text();
                }
                return new News(titleOfNews,sourceOfNews,dateOfNews,content.text());
            }

        }
        Element article2 = doc2.getElementsByClass("main-content w1240").first();
        if(article2!=null){
            Element title=article2.getElementsByClass("main-title").first();
            if (title != null) {
                titleOfNews=title.text();
            }
            Element dateAndSource=article2.getElementsByClass("date-source").first();
            Element time= null;
            if (dateAndSource != null) {
                time = dateAndSource.getElementsByTag("span").first();
            }
            if (time != null) {
                dateOfNews=time.text();
            }
            Element source= null;
            if (dateAndSource != null) {
                source = dateAndSource.getElementsByTag("a").first();
            }
            if (source != null) {
                sourceOfNews=source.text();
            }
            Element content=article2.getElementById("article");
            if(content!=null){
                return new News(titleOfNews,sourceOfNews,dateOfNews,content.text());
            }
            Element content2=article2.getElementById("artibody");
            if(content2!=null){
                return new News(titleOfNews,sourceOfNews,dateOfNews,content2.text());
            }

        }
        return null;
    }



    public static void main(String[] args) throws IOException {
        String url = "https://news.sina.com.cn/";
        List<News> newsList = new ArrayList<>();
        //热榜
       /* try {
            // 1. 发送请求并获取页面内容
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();

            // 2. 定位到包含热点新闻的 div
            Element blkMainLi = doc.select("div.blk_main_li").first(); // 获取第一个符合该 class 的 div

            if (blkMainLi != null) {
                // 3. 获取 ul 列表中的所有 li 元素
                Elements listItems = blkMainLi.select("ul.uni-blk-list02.list-a.list-0427 li");

                // 4. 遍历并提取标题和链接,但不输出最后一个

                for (int i = 0; i < listItems.size()-1; i++) {
                    Element item = listItems.get(i);

                    // 获取每个新闻标题和链接
                    Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                    String title = linkElement.text(); // 新闻标题
                    String link = linkElement.absUrl("href"); // 新闻链接
                    if(getDetails(link)!=null){

                    }
                }
            } else {
                System.out.println("未找到符合的元素！");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }*/

        //输出要闻
        try{
            // 1. 发送请求并获取页面内容
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();
            // 2. 定位到包含热点新闻的 div
            Element headline = doc.getElementById("syncad_1");

            if (headline != null) {

                Elements listItems = headline.getElementsByTag("h1");
                // 4. 遍历并提取标题和链接,但不输出最后一个

                for (Element item : listItems) {
                    // 获取每个新闻标题和链接
                    Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                    String title = linkElement.text(); // 新闻标题
                    String link = linkElement.absUrl("href"); // 新闻链接

                    if(getDetails(link)!=null){
                        newsList.add(getDetails(link));
                    }
                }
            } else {
                System.out.println("未找到符合的元素！");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
        //其它新闻
        /*try{
            // 1. 发送请求并获取页面内容
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .get();
            // 2. 定位到包含热点新闻的 div
            Element headline = doc.getElementById("ad_entry_b2");

            if (headline != null) {

                Elements listItems = headline.getElementsByTag("li");

                for (Element item : listItems) {
                    // 获取每个新闻标题和链接
                    Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                    if(linkElement!=null){
                        String title = linkElement.text(); // 新闻标题
                        String link = linkElement.absUrl("href"); // 新闻链接
                       if(getDetails(link)!=null){

                       }
                    }


                }

            } else {
                System.out.println("未找到符合的元素！");
            }
        }catch (Exception e){
            e.printStackTrace();
        }*/

        // 使用 Jackson 将 List 转换为 JSON
        ObjectMapper objectMapper = new ObjectMapper();

        // 将数据写入 JSON 文件
        objectMapper.writeValue(new File("news.json"), newsList);

        System.out.println("新闻数据已保存为 news.json");
    }

}
