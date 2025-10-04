package com.bot.mortisjob.controller;

import com.bot.mortisjob.entity.JobInfo;
import com.bot.mortisjob.utils.JobCrawler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
public class QueryController {

    @Autowired
    private JobCrawler jobCrawler;

    //使用localhost:8080/find/jobs?keyword=你的关键词进行测试
    @GetMapping("/find/jobs")
    public List<JobInfo> findJobs(@RequestParam String keyword) throws Exception {
        //用于存放结果的对象
        List<JobInfo> resultJobs = new ArrayList<>(jobCrawler.crawlZhilian(keyword));

        return resultJobs;
    }

}
