package com.tiny.netmodel.matrixlink.backendmvc.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Copyright (c) 2026 skyluna. All Rights Reserved.
 *
 * @Author: skylunna
 * @Date: 2026/7/3 16:15
 * @Description: DisasterController 类功能描述
 */
@RestController
public class DisasterController {

    private static final Logger log = LoggerFactory.getLogger(DisasterController.class);

    /**
     * 模拟一个慢速业务接口 (如：复杂的慢 SQL、调用外部第三方慢接口)
     * 故意阻塞当前线程 3 秒
     */
    @GetMapping("/slow-api")
    public String slowApi() throws InterruptedException {
        String threadName = Thread.currentThread().getName();
        log.info("【开始处理】 请求进入，当前处理线程：{}", threadName);

        // 【灾难源头】 同步阻塞
        // 在这 3 秒内，这个 Woker 线程被完全挂起，无法处理任何其它请求
        Thread.sleep(3000);

        log.info("【处理完成】 请求结束，释放线程：{}", threadName);
        return "Hello, this is a slow response!";
    }

    /**
     * 一个正常的快速接口，用来对比测试
     */
    @GetMapping("/fast-api")
    public String fastApi() {
        return "Fast response!";
    }
}