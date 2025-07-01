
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
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class sina {
    public static News getDetails(String link,String htmltext) throws IOException {
        System.out.println(link);
        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews=link;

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
                String body="";
                if (content != null) {
                    body= content.text();
                }
                if(body.length()>80)
                {
                    body=body.substring(0,80);
                }
                return new News(titleOfNews,sourceOfNews,dateOfNews,body,linkOfNews);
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
                String body=content.text();
                if(body.length()>80){
                    body=body.substring(0,80);
                }
                return new News(titleOfNews,sourceOfNews,dateOfNews,body,linkOfNews);
            }
            Element content2=article2.getElementById("artibody");
            if(content2!=null){
                String body="";
                body=content2.text();
                 if(body.length()>80){
                    body=body.substring(0,80);
                }
                return new News(titleOfNews,sourceOfNews,dateOfNews,body,linkOfNews);
            }

        }
        return null;
    }

    public static List<News> getSinaNews(String url) throws IOException {
        System.out.println(url);
        List<News> newsList = new ArrayList<>();


        WebDriver driver;
        // 使用 WebDriver Manager 自动下载并设置 ChromeDriver
        WebDriverManager.chromedriver().setup();
        // 设置 Chrome 浏览器选项
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless");  // 设置无界面浏览模式
        // 启动 Chrome 浏览器
        driver = new ChromeDriver(options);

        //热榜
        try {
            driver.get(url);
            try{
                Thread.sleep(2000);

            }catch(InterruptedException e){
                e.printStackTrace();
            }
            String html=driver.getPageSource();

            Document doc=Jsoup.parse(html);

            // 热点新闻
            Element blkMainLi = doc.select("div.blk_main_li").first(); // 获取第一个符合该 class 的 div

            if (blkMainLi != null) {
                // 3. 获取 ul 列表中的所有 li 元素
                Elements listItems = blkMainLi.select("ul.uni-blk-list02.list-a.list-0427 li");

                // 4. 遍历并提取标题和链接,但不输出最后一个

                for (int i = 0; i < listItems.size()-1; i++) {
                    Element item = listItems.get(i);

                    // 获取每个新闻标题和链接
                    Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                    String link = linkElement.absUrl("href"); // 新闻链接
                    driver.get(link);
                    try{
                        Thread.sleep(2000);

                    }catch(InterruptedException e){
                        e.printStackTrace();
                    }
                    String htmltext = driver.getPageSource();
                    News details = getDetails(link, htmltext);
                            if (details != null) {
                                newsList.add(details);
                            }
                }
            } else {
                System.out.println("未找到符合的元素！");
            }

            // 要闻
            Element headline = doc.getElementById("syncad_1");

            if (headline != null) {

                    Elements listItems = headline.getElementsByTag("h1");
                    // 4. 遍历并提取标题和链接,但不输出最后一个

                    for (Element item : listItems) {
                        // 获取每个新闻标题和链接
                        Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                        // 新闻标题
                        String link = linkElement.absUrl("href"); // 新闻链接

                        driver.get(link);
                        try {
                            Thread.sleep(2000);

                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        String htmltext = driver.getPageSource();
                        News details = getDetails(link, htmltext);
                            if (details != null) {
                                newsList.add(details);
                            }

                    }

                }

            //其它
             headline = doc.getElementById("ad_entry_b2");

            if (headline != null) {

                Elements listItems = headline.getElementsByTag("li");

                for (Element item : listItems) {

                    Element linkElement = item.select("a").first(); // 获取 li 中的 a 标签
                    if (linkElement == null) {break;}
                    if(linkElement!=null){
                        String title = linkElement.text(); // 新闻标题
                        String link = linkElement.absUrl("href"); // 新闻链接
                        driver.get(link);
                        try{
                            Thread.sleep(2000);

                        }catch(InterruptedException e){
                            e.printStackTrace();
                        }
                        String htmltext = driver.getPageSource();
                       News details = getDetails(link, htmltext);
                            if (details != null) {
                                newsList.add(details);
                            }
                    }


                }

            } else {
                System.out.println("未找到符合的元素！");
            }
                //分类获取新闻
                Elements listItems = doc.getElementsByClass("part_02 pt_8 clearfix");
            getEachNews(newsList, driver, listItems);
            listItems = doc.getElementsByClass("part_02 clearfix");
            getEachNews(newsList, driver, listItems);
        }catch (Exception e) {
                e.printStackTrace();}
        finally {
            // 确保driver.quit()一定被执行
            if (driver != null) {
                driver.quit();
            }
        }

        driver.quit();
        return newsList;
    }

    private static void getEachNews(List<News> newsList, WebDriver driver, Elements listItems) throws IOException {
        for (Element item : listItems) {
            Elements linkElements = item.getElementsByClass("list_14");
            for (Element linkElement : linkElements) {
                Elements News = linkElement.getElementsByTag("li");
                for (int i=0;i<News.size()-1;i++) {
                    Element eachNews = News.get(i);
                    Elements links = eachNews.select("a");   // 选择 <a> 标签
                    String link = Objects.requireNonNull(links.first()).absUrl("href");  // 获取 <a> 标签的 href
                    driver.get(link);  // 使用链接进行跳转

                    try {
                        Thread.sleep(2000);

                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    String htmltext = driver.getPageSource();
                    // 调用 getDetails 仅一次，将结果存储到一个临时变量中
                    News details = getDetails(link, htmltext);
                    if (details != null) {
                        newsList.add(details);
                    }

                }
            }
        }
    }
    public static void toFile(String startDate,String endDate) {
        //获取不同时期的sina新闻
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try{
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(start);

            while (!calendar.getTime().after(end)) {
                // 获取当前日期的字符串格式 yyyyMMdd
                String dateStr = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());

                // 爬取上午的新闻
                String amUrl = "https://news.sina.com.cn/head/news" + dateStr + "am.shtml";
                List<News> newsList = getSinaNews(amUrl);
                // 爬取下午的新闻
                String pmUrl = "https://news.sina.com.cn/head/news" + dateStr + "pm.shtml";
                List<News> newsList2 = getSinaNews(pmUrl);
                //合并两个list
                newsList.addAll(newsList2);

                // 使用 Jackson 将 List 转换为 JSON
                ObjectMapper objectMapper = new ObjectMapper();
                // 使用 writerWithDefaultPrettyPrinter() 来格式化输出
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File("src/main/resources/"+"sina"+dateStr+".json"), newsList);

                // 将日期加一天
                calendar.add(Calendar.DATE, 1);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }
    public  static void updata() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        String dateStr = formatter.format(date);

        String url="https://news.sina.com.cn/";
        try{
            List<News>update_news;
            update_news=getSinaNews(url);
            String filePath="src/main/resources/"+"sina"+dateStr+".json";
            File file=new File(filePath);
            // 检查文件是否存在，如果不存在，则创建
            if (!file.exists()) {
                file.createNewFile();
            }
            // 使用 Jackson 将 List 转换为 JSON
            ObjectMapper objectMapper = new ObjectMapper();
            // 使用 writerWithDefaultPrettyPrinter() 来格式化输出
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), update_news);
            // 读取现有文件内容，解析为 List<News>
            List<News> existingNewsList = new ArrayList<>();
            if(file.length()>0){
                existingNewsList = Arrays.asList(objectMapper.readValue(file, News[].class));
            }
            // 提取现有的 URL 列表
            Set<String> existingUrls = existingNewsList.stream()
                    .map(News::getUrl)
                    .collect(Collectors.toSet());
            // 过滤出不存在于现有列表中的新闻
            List<News> newNewsList = update_news.stream()
                    .filter(news -> !existingUrls.contains(news.getUrl()))
                    .toList();

            // 将新新闻添加到现有新闻列表中
            existingNewsList.addAll(newNewsList);
            // 将更新后的 List<News> 写入 JSON 文件
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingNewsList);

        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        updata();
    }
}
