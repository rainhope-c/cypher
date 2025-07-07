package com.example.Cypher.spider;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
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

public class people_optimized {
    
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
        String linkOfNews = link;

        Document document = Jsoup.parse(html);
        
        // 主体
        Element article = document.getElementsByClass("layout rm_txt cf").first();
        if (article == null) {
            return null;
        }
        
        Element h1 = article.getElementsByTag("h1").first();
        if (h1 != null) {
            titleOfNews = h1.text();
        }
        
        Element timeToDeal = article.getElementsByClass("col-1-1").first();
        if (timeToDeal != null) {
            dateOfNews = timeToDeal.text();
        }
        
        Element source = timeToDeal.getElementsByTag("a").first();
        if (source != null) {
            sourceOfNews = source.text();
        }
        
        Element content = article.getElementsByClass("rm_txt_con cf").first();
        String text = "";
        if (content != null) {
            text = content.text();
        }
        if (text.length() > 80) {
            text = text.substring(0, 80);
        }
        return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, text, linkOfNews);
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
        
        // 首页板块新闻
        Element body = doc.getElementsByClass("sp_bg cf").first();
        if (body != null) {
            for (Element li : body.getElementsByTag("li")) {
                Element a = li.getElementsByTag("a").first();
                if (a != null) {
                    String link = a.absUrl("href");
                    if (link.endsWith("html")) {
                        links.add(link);
                    }
                }
            }
        }
        
        // 首页板块获取新闻
        for (int i = 1; i <= 5; i++) {
            Element banKuai = doc.getElementById("lm" + Integer.toString(i));
            if (banKuai != null) {
                for (Element a : banKuai.getElementsByTag("a")) {
                    String link = a.absUrl("href");
                    if (!link.isEmpty()) {
                        links.add(link);
                    }
                }
            }
        }
        
        return links;
    }
    
    private static List<SpiderNews> getPeople() {
        List<SpiderNews> peopleNews = new ArrayList<>();
        String url = "http://www.people.com.cn/";
        
        WebDriver driver = getDriver();
        try {
            String html = getPageWithSmartWait(driver, url);
            Document doc = Jsoup.parse(html);
            
            // 收集所有新闻链接
            List<String> allLinks = collectNewsLinks(doc);
            System.out.println("找到 " + allLinks.size() + " 个人民网新闻链接");
            
            // 并发处理所有链接
            peopleNews = processNewsLinksConcurrently(allLinks);
            
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            returnDriver(driver);
        }
        
        return peopleNews;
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
            
            System.out.println("保存了 " + newSpiderNewsList.size() + " 条新人民网新闻到 " + filePath);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String update() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        
        try {
            System.out.println("开始爬取人民网新闻...");
            long startTime = System.currentTimeMillis();
            
            List<SpiderNews> update_news = getPeople();
            update_news.removeIf(Objects::isNull);
            
            String filePath = "src/main/resources/peopleNews" + dateStr + ".json";
            saveNewsToFile(update_news, filePath);
            
            long endTime = System.currentTimeMillis();
            System.out.println("人民网爬取完成，耗时: " + (endTime - startTime) / 1000 + " 秒");
            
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
//            System.out.println("开始人民网优化爬虫测试...");
//            long startTime = System.currentTimeMillis();
//
//            String result = update();
//
//            long endTime = System.currentTimeMillis();
//            System.out.println("人民网爬取完成，总耗时: " + (endTime - startTime) / 1000 + " 秒");
//            System.out.println("结果文件: " + result);
//
//        } finally {
//            shutdown();
//        }
//    }
} 