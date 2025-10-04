package com.bot.mortisjob.entity;

import lombok.Data;

@Data
public class JobInfo {
    //工作所在的平台，如智联招聘、boss直聘等
    private String platform;

    //工作的名称
    private String jobName;

    //工作所属公司
    private String company;

    //工作薪酬
    private String salary;

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getSalary() {
        return salary;
    }

    public void setSalary(String salary) {
        this.salary = salary;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public void setJobDescription(String jobDescription) {
        this.jobDescription = jobDescription;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    //工作地点
    private String position;

    //工作的详细描述
    private String jobDescription;

    //该工作可直接访问的网址
    private String url;

}
