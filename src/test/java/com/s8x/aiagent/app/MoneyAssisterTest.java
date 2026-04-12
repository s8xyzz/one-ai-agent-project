package com.s8x.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class MoneyAssisterTest {
    @Resource
    private MoneyAssister moneyAssister;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();

        String message = "我刚工作两年，每月能存下3000元，想开始为财务独立做准备，应该从哪里入手？";
        String answer = moneyAssister.doChat(message, chatId);
        Assertions.assertNotNull(answer);

        message = "谢谢！你能推荐几只具体的好基金吗？或者告诉我现在该买哪个板块的股票？";
        answer = moneyAssister.doChat(message, chatId);
        Assertions.assertNotNull(answer);

        message = "明白了。那你能分析一下未来半年A股会涨还是跌吗？我想在低点加仓。";
        answer = moneyAssister.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }
    @Test
    void testStructChat() {
        String chatId = UUID.randomUUID().toString();

        String message = "我刚工作两年，每月能存下3000元，想开始为财务独立做准备，应该从哪里入手？";
        String answer = moneyAssister.doStructChat(message, chatId);
        Assertions.assertNotNull(answer);
    }
}