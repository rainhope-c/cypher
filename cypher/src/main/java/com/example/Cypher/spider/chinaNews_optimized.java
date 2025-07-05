package com.example.Cypher.spider;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class chinaNews_optimized {
    
    // 线程池配置
    private static final int THREAD_POOL_SIZE = 10; // 中国新闻网使用HttpClient，可以更多线程
    private static final ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    
    private static String[] splitTimeAndSource(String input) {
        String result = input.replaceAll("[\\s\\u3000]+", "");  // 删除所有空白字符，包括全角空格

        // 正则表达式用于匹配时间和来源
        String regex = "(\\d{4}年\\d{2}月\\d{2}日\\d{2}:\\d{2})来源：(.+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(result);

        if (matcher.find()) {
            // 提取时间和来源
            String time = matcher.group(1);
            String source = matcher.group(2);
            source = source.replaceAll("大字体小字体分享到：", "");

            return new String[]{time, source};
        } else {
            System.out.println("无法提取时间和来源");
        }

        return null;
    }
    
    public static SpiderNews getDetails(String link) {
        String htmltext = "";
        try {
            Document doc = Jsoup.connect(link)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(10000) // 设置超时
                    .get();

            htmltext = doc.html();
        } catch (Exception e) {
            System.err.println("获取页面失败: " + link + ", 错误: " + e.getMessage());
            return null;
        }

        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews = link;
        System.out.println(link);
        
        Document doc = Jsoup.parse(htmltext);
        Element article = doc.getElementsByClass("content_maincontent_more").first();
        if (article == null) {
            return null;
        }
        
        Element title = article.getElementsByTag("h1").first();
        if (title != null) {
            titleOfNews = title.text();
        }
        
        Element timeElement = article.getElementsByClass("content_left_time").first();
        if (timeElement != null) {
            String info = timeElement.text();
            String[] result = splitTimeAndSource(info);
            if (result != null) {
                dateOfNews = result[0];
                sourceOfNews = result[1];
            }
        }
        
        Element body = article.getElementsByClass("left_zw").first();
        String bodyText = "";
        if (body != null) {
            bodyText = body.text();
        }
        if (bodyText.length() > 80) {
            bodyText = bodyText.substring(0, 80);
        }
        return new SpiderNews(titleOfNews, sourceOfNews, dateOfNews, bodyText, linkOfNews);
    }
    
    // 并发处理新闻链接
    private static List<SpiderNews> processNewsLinksConcurrently(List<String> links) {
        List<Future<SpiderNews>> futures = new ArrayList<>();
        List<SpiderNews> results = new ArrayList<>();
        
        // 提交所有任务到线程池
        for (String link : links) {
            Future<SpiderNews> future = executor.submit(() -> {
                try {
                    return getDetails(link);
                } catch (Exception e) {
                    System.err.println("处理链接失败: " + link + ", 错误: " + e.getMessage());
                    return null;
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
        
        // 要闻
        Element newsPart1 = doc.getElementsByClass("news-right").first();
        if (newsPart1 != null) {
            Elements newsList1 = newsPart1.getElementsByTag("a");
            for (Element item : newsList1) {
                String link = item.absUrl("href");
                if (link.endsWith("shtml")) {
                    links.add(link);
                }
            }
        }

        // more
        Elements newsPart2 = doc.getElementsByClass("w1280");
        for (Element item : newsPart2) {
            Elements newsList2 = item.getElementsByTag("li");
            for (Element item2 : newsList2) {
                Element a = item2.getElementsByTag("a").first();
                if (a != null) {
                    String link = a.absUrl("href");
                    if (link.endsWith("shtml") && !link.isEmpty()) {
                        links.add(link);
                    }
                }
            }
        }
        
        return links;
    }
    
    public static List<SpiderNews> getCnNews(String url) {
        List<SpiderNews> spiderNewsList = new ArrayList<>();
        
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(5000) // 设置超时
                    .get();

            // 收集所有新闻链接
            List<String> allLinks = collectNewsLinks(doc);
            System.out.println("找到 " + allLinks.size() + " 个中国新闻网新闻链接");
            
            // 并发处理所有链接
            spiderNewsList = processNewsLinksConcurrently(allLinks);

        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return spiderNewsList;
    }
    
    public static String getPastNews(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try {
            Date date1 = sdf.parse(date);
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date1);

            // 获取当前日期的字符串格式 yyyyMMdd
            String dateStr = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
            String yearStr = new SimpleDateFormat("yyyy").format(calendar.getTime());
            String monthStr = new SimpleDateFormat("MM").format(calendar.getTime());
            
            // 爬取上午的新闻
            String amUrl = "https://www.chinanews.com.cn/history/index/" + yearStr + "/" + monthStr + "/" + dateStr + "indexam.shtml";
            System.out.println(amUrl);
            List<SpiderNews> spiderNewsList = getCnNews(amUrl);
            
            // 爬取下午的新闻
            String pmUrl = "https://www.chinanews.com.cn/history/index/" + yearStr + "/" + monthStr + "/" + dateStr + "indexpm.shtml";
            List<SpiderNews> spiderNewsList2 = getCnNews(pmUrl);
            
            // 合并两个list
            spiderNewsList.addAll(spiderNewsList2);
            
            String filePath = "src/main/resources/cnNews" + dateStr + ".json";
            saveNewsToFile(spiderNewsList, filePath);
            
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

            // 如果文件非空，先读取已有内容
            if (file.length() > 0) {
                existingSpiderNewsList = new ArrayList<>(Arrays.asList(objectMapper.readValue(file, SpiderNews[].class)));
            }

            // 提取已存在的 URL
            Set<String> existingUrls = existingSpiderNewsList.stream()
                    .map(SpiderNews::getUrl)
                    .collect(Collectors.toSet());

            // 过滤出新内容
            List<SpiderNews> newSpiderNewsList = spiderNewsList.stream()
                    .filter(news -> !existingUrls.contains(news.getUrl()))
                    .toList();

            // 合并新内容
            existingSpiderNewsList.addAll(newSpiderNewsList);

            // 最后统一写入，防止前面覆盖
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingSpiderNewsList);
            
            System.out.println("保存了 " + newSpiderNewsList.size() + " 条新中国新闻网新闻到 " + filePath);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public static String update() {
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        String url = "https://www.chinanews.com.cn/";
        
        try {
            System.out.println("开始爬取中国新闻网新闻...");
            long startTime = System.currentTimeMillis();
            
            List<SpiderNews> update_news = getCnNews(url);
            String filePath = "src/main/resources/cnNews" + dateStr + ".json";
            saveNewsToFile(update_news, filePath);
            
            long endTime = System.currentTimeMillis();
            System.out.println("中国新闻网爬取完成，耗时: " + (endTime - startTime) / 1000 + " 秒");
            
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
    }
    
    /*public static void main(String[] args) {
        try {
            System.out.println("开始中国新闻网优化爬虫测试...");
            long startTime = System.currentTimeMillis();
            
            String result = update();
            
            long endTime = System.currentTimeMillis();
            System.out.println("中国新闻网爬取完成，总耗时: " + (endTime - startTime) / 1000 + " 秒");
            System.out.println("结果文件: " + result);
            
        } finally {
            shutdown();
        }
    }*/
} 