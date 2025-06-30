package com.example.Cypher.spider;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class chinaNews {
    private static String[] splitTimeAndSource(String input){
        // 输出原始输入以便检查
        System.out.println("输入字符串: " + input);
        System.out.println("输入字符串的长度: " + input.length());

        // 正则表达式用于匹配时间和来源
        String regex = "(\\d{4}年\\d{2}月\\d{2}日 \\d{2}:\\d{2})\\s*来源：(.+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);

        if (matcher.find()) {
            // 提取时间和来源
            String time = matcher.group(1);
            String source = matcher.group(2);
            System.out.println("时间: " + time);
            System.out.println("来源: " + source);
        } else {
            System.out.println("无法提取时间和来源");
        }

        return null;
    }
    public static News getDetails(String link){
        String htmltext="";
        try {
            Document doc = Jsoup.connect(link)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(10000) // 设置超时
                    .get();

            htmltext = doc.html();
        }catch (Exception e){
            e.printStackTrace();
        }

        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews=link;
        System.out.println(link);
        Document doc= Jsoup.parse(htmltext);
        Element article=doc.getElementsByClass("content_maincontent_more").first();
        if(article==null){return null;}
        Element title=article.getElementsByTag("h1").first();
        titleOfNews=title.text();
        String info=article.getElementsByClass("content_left_time").first().text();
        String[] result=splitTimeAndSource(info);
        if(result!=null){
            dateOfNews=result[0];
            sourceOfNews=result[1];
        }
        Element body=article.getElementsByClass("left_zw").first();
        String bodyText="";
        bodyText=body.text();
        if(bodyText.length()>20)
        {
            bodyText=bodyText.substring(0,20);
        }
        System.out.println(titleOfNews);
        return new News(titleOfNews,dateOfNews,sourceOfNews,bodyText,linkOfNews);
    }

    public static List<News> getCnNews(String url) {

        List<News> newsList = new ArrayList<>();
        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(5000) // 设置超时
                    .get();

            //从页面上爬取具体的新闻链接
            //要闻
            Element newsPart1 = doc.getElementsByClass("news-right").first();
            Elements newsList1 = newsPart1.getElementsByTag("a");
            for (Element item : newsList1) {
                String link=item.absUrl("href");
                News news = getDetails(link);
                if(news!=null){
                    newsList.add(news);
                }
            }

            //more
            Elements newsPart2=doc.getElementsByClass("w1280");
            for (Element item : newsPart2) {
                Elements newsList2 = item.getElementsByTag("li");
                for (Element item2 : newsList2) {
                    Element a=item2.getElementsByTag("a").first();
                    String link= null;
                    if (a != null) {
                        link = a.absUrl("href");
                        if(!link.isEmpty()){
                            News news = getDetails(link);
                            if(news!=null){
                                newsList.add(news);
                            }
                        }
                    }

                }
            }

            //more

        } catch (Exception e) {
            e.printStackTrace();
        }
        return newsList;
    }
    public static void getDayNews( String startDate,String endDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try{
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(start);

            while (!calendar.getTime().after(end)) {
                // 获取当前日期的字符串格式 yyyyMMdd
                String dateStr = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
                String yearStr = new SimpleDateFormat("yyyy").format(calendar.getTime());
                String monthStr = new SimpleDateFormat("MM").format(calendar.getTime());
                //https://www.chinanews.com.cn/history/index/2025/06/20250620indexam.shtml
                // 爬取上午的新闻
                String amUrl = "https://www.chinanews.com.cn/history/index/" +yearStr+"/"+monthStr+"/"+ dateStr + "indexam.shtml";
                System.out.println(amUrl);
                List<News> newsList = getCnNews(amUrl);
                // 爬取下午的新闻
                String pmUrl = "https://www.chinanews.com.cn/history/index/" +yearStr+"/"+monthStr+"/"+ dateStr + "indexpm.shtml";
                List<News> newsList2 = getCnNews(pmUrl);
                //合并两个list
                newsList.addAll(newsList2);

                // 使用 Jackson 将 List 转换为 JSON
                ObjectMapper objectMapper = new ObjectMapper();
                // 使用 writerWithDefaultPrettyPrinter() 来格式化输出
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File("cnNews"+dateStr+".json"), newsList);

                // 将日期加一天
                calendar.add(Calendar.DATE, 1);
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
/*
 Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(5000) // 设置超时
                    .get();
 */

    /*public void chinanews(String[] args) {
        //getDayNews("2025-06-20","2025-06-21");
        System.out.println(splitTimeAndSource("2025年06月19日 10:04　来源：澎湃新闻"));
    }*/
}
