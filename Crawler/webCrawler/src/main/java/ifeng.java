import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

public class ifeng {
private  static News getDetails(String link,String html){

    System.out.println("inside getDetails");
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
        return new News(titleOfNews,sourceOfNews,dateOfNews,content.text(),link);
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
        Element content=body.getElementsByClass("index_main_content_5ZiaU").first();


    }
    return null;
}
}
