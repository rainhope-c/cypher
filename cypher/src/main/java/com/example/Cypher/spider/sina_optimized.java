package com.example.Cypher.spider;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class sina_optimized {
    
    // 线程池配置
    private static final int THREAD_POOL_SIZE = 5;
    private static final ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    
    // WebDriver池
    private static final Queue<WebDriver> driverPool = new ConcurrentLinkedQueue<>();
    private static final int MAX_DRIVERS = 3;
    
    // 初始化WebDriver池
    static {
        WebDriverManager.chromedriver().setup();
        for (int i = 0; i < MAX_DRIVERS; i++) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-images"); // 禁用图片加载
            options.addArguments("--disable-javascript"); // 禁用JavaScript（如果不需要）
            driverPool.offer(new ChromeDriver(options));
        }
    }
    
    // 获取WebDriver
    private static WebDriver getDriver() {
        WebDriver driver = driverPool.poll();
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-images");
            driver = new ChromeDriver(options);
        }
        return driver;
    }
    
    // 归还WebDriver
    private static void returnDriver(WebDriver driver) {
        if (driver != null && driverPool.size() < MAX_DRIVERS) {
            try {
                // 检查WebDriver是否还活着
                driver.getCurrentUrl();
                driverPool.offer(driver);
            } catch (Exception e) {
                // 如果WebDriver已经死掉，直接关闭
                try {
                    driver.quit();
                } catch (Exception quitException) {
                    // 忽略关闭时的异常
                    System.err.println("关闭WebDriver时出现异常: " + quitException.getMessage());
                }
            }
        } else if (driver != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // 忽略关闭时的异常
                System.err.println("关闭WebDriver时出现异常: " + e.getMessage());
            }
        }
    }
    
    // 智能等待页面加载
    private static String getPageWithSmartWait(WebDriver driver, String url) {
        try {
            // 设置页面加载超时
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(10));
            
            driver.get(url);
            
            // 使用WebDriverWait智能等待页面加载完成
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            
            // 等待一小段时间确保动态内容加载
            Thread.sleep(1000);
            
            return driver.getPageSource();
        } catch (Exception e) {
            System.err.println("页面加载失败: " + url + ", 错误: " + e.getMessage());
            return "";
        }
    }
    
    public static SpiderNews getDetails(String link, String htmltext) throws IOException {
        if (htmltext.isEmpty()) {
            return null;
        }
        
        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews = link;

        Document doc2 = Jsoup.parse(htmltext);
        
        // 优化：使用更精确的选择器
        Element article1 = doc2.getElementsByTag("article").first();
        if (article1 != null) {
            Element title = article1.select("h1").first();
            if (title != null) {
                titleOfNews = title.text();
            }
            
            Element content = article1.getElementsByClass("art_pic_card art_content").first();
            Element element = doc2.select("div.media_focus").first();
            
            if (element != null) {
                Element media = element.select("h2").first();
                Element time = element.getElementsByClass("weibo_time_day").first();
                
                if (media != null) {
                    sourceOfNews = media.text();
                }
                if (time != null) {
                    dateOfNews = time.text();
                }
                
                String body = "";
                if (content != null) {
                    body = content.text();
                }
                if (body.length() > 80) {
                    body = body.substring(0, 80);
                }
                return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, body, linkOfNews);
            }
        }
        
        // 其他页面结构处理...
        Element article2 = doc2.getElementsByClass("main-content w1240").first();
        if (article2 != null) {
            Element title = article2.getElementsByClass("main-title").first();
            if (title != null) {
                titleOfNews = title.text();
            }
            
            Element dateAndSource = article2.getElementsByClass("date-source").first();
            Element time = null;
            if (dateAndSource != null) {
                time = dateAndSource.getElementsByTag("span").first();
            }
            if (time != null) {
                dateOfNews = time.text();
            }
            
            Element source = null;
            if (dateAndSource != null) {
                source = dateAndSource.getElementsByTag("a").first();
            }
            if (source != null) {
                sourceOfNews = source.text();
            }
            
            Element content = article2.getElementById("article");
            if (content != null) {
                String body = content.text();
                if (body.length() > 80) {
                    body = body.substring(0, 80);
                }
                return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, body, linkOfNews);
            }
            
            Element content2 = article2.getElementById("artibody");
            if (content2 != null) {
                String body = content2.text();
                if (body.length() > 80) {
                    body = body.substring(0, 80);
                }
                return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, body, linkOfNews);
            }
        }
        
        return null;
    }
    
    // 并发处理新闻链接
    private static List<SpiderNews> processNewsLinksConcurrently(List<String> links) {
        List<Future<SpiderNews>> futures = new ArrayList<>();
        List<SpiderNews> results = new ArrayList<>();
        
        // 提交所有任务到线程池
        for (String link : links) {
            Future<SpiderNews> future = executor.submit(() -> {
                WebDriver driver = getDriver();
                try {
                    String htmltext = getPageWithSmartWait(driver, link);
                    return getDetails(link, htmltext);
                } catch (Exception e) {
                    System.err.println("处理链接失败: " + link + ", 错误: " + e.getMessage());
                    return null;
                } finally {
                    returnDriver(driver);
                }
            });
            futures.add(future);
        }
        
        // 收集结果
        for (Future<SpiderNews> future : futures) {
            try {
                SpiderNews spiderNews = future.get(45, TimeUnit.SECONDS); // 增加超时时间
                if (spiderNews != null) {
                    results.add(spiderNews);
                }
            } catch (TimeoutException e) {
                System.err.println("获取结果超时: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("获取结果失败: " + e.getMessage());
            }
        }
        
        return results;
    }
    
    public static List<SpiderNews> getSinaNews(String url) throws IOException {
        System.out.println("开始爬取: " + url);
        List<SpiderNews> spiderNewsList = new ArrayList<>();
        List<String> allLinks = new ArrayList<>();
        
        WebDriver driver = getDriver();
        try {
            String html = getPageWithSmartWait(driver, url);
            Document doc = Jsoup.parse(html);
            
            // 收集所有新闻链接
            collectNewsLinks(doc, allLinks);
            
            System.out.println("找到 " + allLinks.size() + " 个新闻链接");
            
            // 并发处理所有链接
            spiderNewsList = processNewsLinksConcurrently(allLinks);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            returnDriver(driver);
        }
        
        return spiderNewsList;
    }
    
    // 收集所有新闻链接
    private static void collectNewsLinks(Document doc, List<String> links) {
        // 热点新闻
        Element blkMainLi = doc.select("div.blk_main_li").first();
        if (blkMainLi != null) {
            Elements listItems = blkMainLi.select("ul.uni-blk-list02.list-a.list-0427 li");
            for (int i = 0; i < listItems.size() - 1; i++) {
                Element linkElement = listItems.get(i).select("a").first();
                if (linkElement != null) {
                    links.add(linkElement.absUrl("href"));
                }
            }
        }
        
        // 要闻
        Element headline = doc.getElementById("syncad_1");
        if (headline != null) {
            Elements listItems = headline.getElementsByTag("h1");
            for (Element item : listItems) {
                Element linkElement = item.select("a").first();
                if (linkElement != null) {
                    links.add(linkElement.absUrl("href"));
                }
            }
        }
        
        // 其他新闻
        headline = doc.getElementById("ad_entry_b2");
        if (headline != null) {
            Elements listItems = headline.getElementsByTag("li");
            for (Element item : listItems) {
                Element linkElement = item.select("a").first();
                if (linkElement != null) {
                    links.add(linkElement.absUrl("href"));
                }
            }
        }
        
        // 分类新闻
        Elements listItems = doc.getElementsByClass("part_02 pt_8 clearfix");
        collectLinksFromElements(listItems, links);
        
        listItems = doc.getElementsByClass("part_02 clearfix");
        collectLinksFromElements(listItems, links);
    }
    
    private static void collectLinksFromElements(Elements listItems, List<String> links) {
        for (Element item : listItems) {
            Elements linkElements = item.getElementsByClass("list_14");
            for (Element linkElement : linkElements) {
                Elements news = linkElement.getElementsByTag("li");
                for (int i = 0; i < news.size() - 1; i++) {
                    Element eachNews = news.get(i);
                    Elements links_elements = eachNews.select("a");
                    if (links_elements.first() != null) {
                        links.add(links_elements.first().absUrl("href"));
                    }
                }
            }
        }
    }
    
    public static String getPastNews(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        try {
            Date date1 = sdf.parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date1);
            
            String dateStr = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
            
            // 并发爬取上午和下午的新闻
            String amUrl = "https://news.sina.com.cn/head/news" + dateStr + "am.shtml";
            String pmUrl = "https://news.sina.com.cn/head/news" + dateStr + "pm.shtml";
            
            System.out.println("开始并发爬取: " + amUrl + " 和 " + pmUrl);
            
            Future<List<SpiderNews>> amFuture = executor.submit(() -> {
                try {
                    return getSinaNews(amUrl);
                } catch (IOException e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            });
            
            Future<List<SpiderNews>> pmFuture = executor.submit(() -> {
                try {
                    return getSinaNews(pmUrl);
                } catch (IOException e) {
                    e.printStackTrace();
                    return new ArrayList<>();
                }
            });
            
            // 等待两个任务完成
            List<SpiderNews> amNews = amFuture.get(5, TimeUnit.MINUTES);
            List<SpiderNews> pmNews = pmFuture.get(5, TimeUnit.MINUTES);
            
            // 合并结果
            List<SpiderNews> allNews = new ArrayList<>();
            allNews.addAll(amNews);
            allNews.addAll(pmNews);
            allNews.removeIf(Objects::isNull);
            
            // 保存到文件
            String filePath = "src/main/resources/SinaNews" + dateStr + ".json";
            saveNewsToFile(allNews, filePath);
            
            return filePath;
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    private static void saveNewsToFile(List<SpiderNews> spiderNewsList, String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                file.createNewFile();
            }
            
            ObjectMapper objectMapper = new ObjectMapper();
            List<SpiderNews> existingSpiderNewsList = new ArrayList<>();
            
            if (file.length() > 0) {
                existingSpiderNewsList = new ArrayList<>(Arrays.asList(objectMapper.readValue(file, SpiderNews[].class)));
            }
            
            Set<String> existingUrls = existingSpiderNewsList.stream()
                    .map(SpiderNews::getUrl)
                    .collect(Collectors.toSet());
            
            List<SpiderNews> newSpiderNewsList = spiderNewsList.stream()
                    .filter(news -> !existingUrls.contains(news.getUrl()))
                    .toList();
            
            existingSpiderNewsList.addAll(newSpiderNewsList);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingSpiderNewsList);
            
            System.out.println("保存了 " + newSpiderNewsList.size() + " 条新新闻到 " + filePath);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String update() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        String url = "https://news.sina.com.cn/";
        
        try {
            List<SpiderNews> update_news = getSinaNews(url);
            String filePath = "src/main/resources/sinaNews" + dateStr + ".json";
            saveNewsToFile(update_news, filePath);
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    // 关闭资源
    public static void shutdown() {
        // 关闭线程池
        executor.shutdown();
        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    System.err.println("线程池无法完全关闭");
                }
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        // 关闭所有WebDriver
        WebDriver driver;
        while ((driver = driverPool.poll()) != null) {
            try {
                driver.quit();
            } catch (Exception e) {
                // 忽略关闭时的异常
                System.err.println("关闭WebDriver时出现异常: " + e.getMessage());
            }
        }
    }
    
//    public static void main(String[] args) {
//        try {
//            System.out.println("开始优化版爬虫测试...");
//            long startTime = System.currentTimeMillis();
//
//            String result = update();
//
//            long endTime = System.currentTimeMillis();
//            System.out.println("爬取完成，耗时: " + (endTime - startTime) / 1000 + " 秒");
//            System.out.println("结果文件: " + result);
//
//        } finally {
//            shutdown();
//        }
//    }
} 