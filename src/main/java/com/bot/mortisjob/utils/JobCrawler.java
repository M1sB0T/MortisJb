package com.bot.mortisjob.utils;


import com.bot.mortisjob.entity.JobInfo;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import org.jsoup.nodes.Element;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Component
public class JobCrawler {

    public List<JobInfo> crawlZhilian(String keyword) throws IOException, InterruptedException {
        List<JobInfo> jobs = new ArrayList<>();
        String url = "https://xiaoyuan.zhaopin.com/search/index?refcode=4404&query=" + keyword + "&cateType=major";

        String html = sendGetRequest(url);
        Thread.sleep(3000); // 延迟降低反爬风险

        if (html == null || html.isEmpty()) {
            return jobs;
        }

        Document doc = Jsoup.parse(html);
        // 1. 先获取职位列表容器
        Element positionList = doc.selectFirst("div.position-list");
        if (positionList == null) {
            System.out.println("未找到职位列表容器");
            return jobs;
        }

        // 2. 选择容器内的每个职位项（关键修正）
        Elements jobElements = positionList.select("div.position-list__item");
        if (jobElements.isEmpty()) {
            System.out.println("未找到职位项，可能选择器错误");
            return jobs;
        }

        for (Element element : jobElements) {
            JobInfo job = new JobInfo();
            job.setPlatform("智联招聘（校园版）"); // 补充平台信息

            // 职位名称
            Element titleElement = element.selectFirst("div.position-card__job-name");
            job.setJobName(titleElement != null ? titleElement.text().trim() : "未知职位");

            // 公司名称
            Element companyElement = element.selectFirst("div.position-card__company__name");
            job.setCompany(companyElement != null ? companyElement.text().trim() : "未知公司");

            // 工作地点（修正：使用positionElement的文本）
            Element positionElement = element.selectFirst("div.position-card__city_name");
            job.setPosition(positionElement != null ? positionElement.text().trim() : "未知工作地点");

            // 薪资
            Element salaryElement = element.selectFirst("div.position-card__salary");
            job.setSalary(salaryElement != null ? salaryElement.text().trim() : "薪资面议");

            // 详情链接（修正：拼接完整域名）
            Element urlElement = element.selectFirst("a");
            if (urlElement != null) {
                String href = urlElement.attr("href");
                job.setUrl(href.startsWith("/") ? "https://xiaoyuan.zhaopin.com" + href : href);
            }

            jobs.add(job);
        }
        return jobs;
    }


    //发送GET请求的工具方法
    private String sendGetRequest(String url) throws IOException {
        // 创建HttpClient实例
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            // 创建GET请求
            HttpGet httpGet = new HttpGet(url);

            // 设置请求头，模拟浏览器（关键：避免被识别为爬虫）
            httpGet.setHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/118.0.0.0 Safari/537.36");
            httpGet.setHeader("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,*/*;q=0.8");
            httpGet.setHeader("Accept-Language", "zh-CN,zh;q=0.8,zh-TW;q=0.7,zh-HK;q=0.5,en-US;q=0.3,en;q=0.2");
            // 或设置为智联校园版的职位搜索首页
            httpGet.setHeader("Referer", "https://xiaoyuan.zhaopin.com/search/index");

            // 执行请求并获取响应
            try (CloseableHttpResponse response = httpClient.execute(httpGet)) {
                // 检查响应状态（200表示成功）
                int statusCode = response.getCode();
                if (statusCode != 200) {
                    System.out.println("请求失败，状态码：" + statusCode);
                    return null;
                }

                // 提取响应内容
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    return EntityUtils.toString(entity, "UTF-8"); // 指定编码，避免乱码
                }
            } catch (ParseException e) {
                System.err.println("解析响应失败：" + e.getMessage());
            }
        }
        return null;
    }

}
