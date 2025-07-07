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
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class ifeng_optimized {
    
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
            options.addArguments("--disable-images");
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
    
    private static SpiderNews getDetails(String link, String html) {
        if (html.isEmpty()) {
            return null;
        }
        
        System.out.println(link);
        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        
        Document doc = Jsoup.parse(html);
        
        // 第一种页面结构
        Element body = doc.getElementsByClass("index_content_rWEsV clearfix").first();
        if (body != null) {
            Element title = body.getElementsByTag("h1").first();
            if (title != null) {
                titleOfNews = title.text();
            }
            
            Element info = body.getElementsByTag("p").first();
            Element date = info.getElementsByClass("index_date_RDRuA").first();
            if (date != null) {
                dateOfNews = date.text();
            }
            
            Element source = info.getElementsByClass("index_source_EZq0n").first();
            if (source != null) {
                sourceOfNews = source.text();
            }
            
            Element content = body.getElementsByClass("index_main_content_5ZiaU").first();
            String text = null;
            if (content != null) {
                text = content.text();
            }
            if (text != null && text.length() > 80) {
                text = text.substring(0, 80);
            }
            return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, text, link);
        }
        
        // 第二种页面结构
        body = doc.getElementsByClass("index_artical_-6O-z").first();
        if (body != null) {
            Element title = body.getElementsByTag("h1").first();
            if (title != null) {
                titleOfNews = title.text();
            }
            
            Element info = body.getElementsByClass("index_textTitle_FfG9x").first();
            Element date = info.getElementsByClass("index_timeBref_20hzr").first();
            if (date != null) {
                dateOfNews = date.text();
            }
            
            Element source = info.getElementsByClass("index_sourceTitle_Vj75f").first();
            if (source != null) {
                sourceOfNews = source.text();
            }
            
            Element content = body.getElementsByClass("index_text_D0U1y").first();
            String text = null;
            if (content != null) {
                text = content.text();
            }
            if (text != null && text.length() > 80) {
                text = text.substring(0, 80);
            }
            return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, text, link);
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
                    String html = getPageWithSmartWait(driver, link);
                    return getDetails(link, html);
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
    
    // 收集新闻链接
    private static List<String> collectNewsLinks(Document doc) {
        List<String> links = new ArrayList<>();
        
        // 定义需要处理的CSS类
        String[] classes = {
            "index_news_box_pyoJA clearfix",
            "index_news_box_Q-yW- clearfix",
            "index_news_box_vSZIT clearfix",
            "index_news_box_vXDGr clearfix",
            "index_news_box_e0RBP clearfix",
            "index_news_box_-bQNm clearfix",
            "index_hot_box_Ztoic",
            "index_yaowen_center_box_WZYJV"
        };
        
        for (String className : classes) {
            Element list = doc.getElementsByClass(className).first();
            if (list != null) {
                Elements elements = list.getElementsByTag("a");
                for (Element element : elements) {
                    String link = element.attr("href");
                    if (!link.isEmpty() && (link.startsWith("http://") || link.startsWith("https://"))) {
                        if (!link.startsWith("https://car.")) {
                            links.add(link);
                        }
                    }
                }
            }
        }
        
        return links;
    }
    
    private static List<SpiderNews> getIfengNews() {
        List<SpiderNews> spiderNewsList = new ArrayList<>();
        String url = "https://www.ifeng.com/";
        
        WebDriver driver = getDriver();
        try {
            String html = getPageWithSmartWait(driver, url);
            Document doc = Jsoup.parse(html);
            
            // 收集所有新闻链接
            List<String> allLinks = collectNewsLinks(doc);
            System.out.println("找到 " + allLinks.size() + " 个凤凰网新闻链接");
            
            // 并发处理所有链接
            spiderNewsList = processNewsLinksConcurrently(allLinks);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            returnDriver(driver);
        }
        
        return spiderNewsList;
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
            
            System.out.println("保存了 " + newSpiderNewsList.size() + " 条新凤凰网新闻到 " + filePath);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String update() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        
        try {
            System.out.println("开始爬取凤凰网新闻...");
            long startTime = System.currentTimeMillis();
            
            List<SpiderNews> update_news = getIfengNews();
            update_news.removeIf(Objects::isNull);
            
            String filePath = "src/main/resources/ifengNews" + dateStr + ".json";
            saveNewsToFile(update_news, filePath);
            
            long endTime = System.currentTimeMillis();
            System.out.println("凤凰网爬取完成，耗时: " + (endTime - startTime) / 1000 + " 秒");
            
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
//            System.out.println("开始凤凰网优化爬虫测试...");
//            long startTime = System.currentTimeMillis();
//
//            String result = update();
//
//            long endTime = System.currentTimeMillis();
//            System.out.println("凤凰网爬取完成，总耗时: " + (endTime - startTime) / 1000 + " 秒");
//            System.out.println("结果文件: " + result);
//
//        } finally {
//            shutdown();
//        }
//    }
} 