import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class chinaNews {
    private static String[] splitTimeAndSource(String input){
        // 正则表达式：捕获时间和来源
        String regex = "(\\d{4}年\\d{2}月\\d{2}日 \\d{2}:\\d{2})\\s*来源：(.+)";
        // 使用 Pattern 和 Matcher 进行匹配
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(regex);
        java.util.regex.Matcher matcher = pattern.matcher(input);

        if (matcher.matches()) {
            // 如果匹配成功，返回时间和来源
            return new String[] { matcher.group(1), matcher.group(2) };
        } else {
            // 如果输入格式不符合预期
            return null;
        }
    }
    public static News getDetails(String link,String htmltext){

        String dateOfNews = "";
        String sourceOfNews = "";
        String titleOfNews = "";
        String linkOfNews=link;

        Document doc= Jsoup.parse(htmltext);
        Element article=doc.getElementsByClass("content_maincontent_more").first();
        Element title=article.getElementsByTag("h1").first();
        titleOfNews=title.text();
        String info=article.getElementsByClass("content_left_time").first().text();
        String[] result=splitTimeAndSource(info);
        if(result!=null){
            dateOfNews=result[0];
            sourceOfNews=result[1];
        }
        Element body=article.getElementsByClass("left_zw").first();
        String bodyText=body.text();
        if(bodyText.length()>20)
        {
            bodyText=bodyText.substring(0,20);
        }
        return new News(titleOfNews,dateOfNews,sourceOfNews,bodyText,linkOfNews);




    }
    

    public static void main(String[] args) {
        String url="https://www.chinanews.com.cn/cj/2025/06-27/10438825.shtml";
        try{
            // 加载网页，设置 User-Agent 模拟浏览器（避免403）
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/114.0.0.0 Safari/537.36")
                    .timeout(5000) // 设置超时
                    .get();
            News news=getDetails(url,doc.html());
            if(news!=null){
                System.out.println(new String(news.getContent()));
            }

        }catch (Exception e){
            e.printStackTrace();
        }
    }

}
