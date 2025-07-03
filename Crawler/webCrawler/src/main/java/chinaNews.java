import com.fasterxml.jackson.databind.ObjectMapper;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

//生成的文件放在“src/main/resources/”路径下
public class chinaNews {
    private static String[] splitTimeAndSource(String input){

        String result = input.replaceAll("[\\s\\u3000]+", "");  // 删除所有空白字符，包括全角空格

        // 正则表达式用于匹配时间和来源
        String regex = "(\\d{4}年\\d{2}月\\d{2}日\\d{2}:\\d{2})来源：(.+)";
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(result);

        if (matcher.find()) {
            // 提取时间和来源
            String time = matcher.group(1);
            String source = matcher.group(2);
            source=source.replaceAll("大字体小字体分享到：","");

            return new String[]{time,source};
        } else {
            System.out.println("无法提取时间和来源");
        }

        return null;
    }
    public static SpiderNews getDetails(String link){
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
        if(bodyText.length()>80)
        {
            bodyText=bodyText.substring(0,80);
        }
        return new SpiderNews(titleOfNews,sourceOfNews,dateOfNews,bodyText,linkOfNews);
    }

    public static List<SpiderNews> getCnNews(String url) {

        List<SpiderNews> spiderNewsList = new ArrayList<>();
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

                if(!link.endsWith("shtml")){
                    continue;
                }
                SpiderNews spiderNews = getDetails(link);
                if(spiderNews !=null){
                    spiderNewsList.add(spiderNews);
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
                        if(!link.endsWith("shtml")){
                            continue;
                        }
                        if(!link.isEmpty()){
                            SpiderNews spiderNews = getDetails(link);
                            if(spiderNews !=null){
                                spiderNewsList.add(spiderNews);
                            }
                        }
                    }

                }
            }

            //more

        } catch (Exception e) {
            e.printStackTrace();
        }
        return spiderNewsList;
    }
    public static String getPastNews(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

        try{
            Date date1 = sdf.parse(date);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date1);

            // 获取当前日期的字符串格式 yyyyMMdd
            String dateStr = new SimpleDateFormat("yyyyMMdd").format(calendar.getTime());
            String yearStr = new SimpleDateFormat("yyyy").format(calendar.getTime());
            String monthStr = new SimpleDateFormat("MM").format(calendar.getTime());
            //https://www.chinanews.com.cn/history/index/2025/06/20250620indexam.shtml
            // 爬取上午的新闻
            String amUrl = "https://www.chinanews.com.cn/history/index/" +yearStr+"/"+monthStr+"/"+ dateStr + "indexam.shtml";
            System.out.println(amUrl);
            List<SpiderNews> spiderNewsList = getCnNews(amUrl);
            // 爬取下午的新闻
            String pmUrl = "https://www.chinanews.com.cn/history/index/" +yearStr+"/"+monthStr+"/"+ dateStr + "indexpm.shtml";
            List<SpiderNews> spiderNewsList2 = getCnNews(pmUrl);
            //合并两个list
            spiderNewsList.addAll(spiderNewsList2);
            String filePath = "src/main/resources/" + "cnNews" + dateStr + ".json";
            File file = new File(filePath);

            // 检查文件是否存在，如果不存在，则创建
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
            return filePath;
        }catch (Exception e){
            e.printStackTrace();
        }
        return null;
    }
    public static String update(){
        Date date = new Date();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd");
        String dateStr = formatter.format(date);
        String url="https://www.chinanews.com.cn/";
        try {
            List<SpiderNews> update_news = getCnNews(url);
            String filePath = "src/main/resources/" + "cnNews" + dateStr + ".json";
            File file = new File(filePath);

            // 检查文件是否存在，如果不存在，则创建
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
            List<SpiderNews> newSpiderNewsList = update_news.stream()
                    .filter(news -> !existingUrls.contains(news.getUrl()))
                    .toList();

            // 合并新内容
            existingSpiderNewsList.addAll(newSpiderNewsList);
            existingSpiderNewsList.removeIf(Objects::isNull);

            // 最后统一写入，防止前面覆盖
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, existingSpiderNewsList);
            return filePath;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
/*
 Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(5000) // 设置超时
                    .get();
 */

    public static void main(String[] args) {
        System.out.println(update());
        System.out.println(getPastNews("2025-07-02"));
    }


}
