package com.s8x.aiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

@SpringBootTest
class MoneyAssisterTest {
    @Resource
    private MoneyAssister moneyAssister;

    @Test
    void doChat() {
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
    void doStructChat() {
        String chatId = UUID.randomUUID().toString();

        String message = "我刚工作两年，每月能存下3000元，想开始为财务独立做准备，应该从哪里入手？";
        String answer = moneyAssister.doStructChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Resource
    private VectorStore moneyAppVectorStore;
    @Test
    void doChatWithRag() {
        List<Document> docs = moneyAppVectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("投资过程中亏损了怎么办？推荐相关课程。")
                        .topK(5)                 // 返回前5个最相似结果
                        // .similarityThreshold(0.7) // 可选：设置相似度阈值，默认 0.0
                        .build()
        );
        Assertions.assertNotEquals(0, docs.size());
        String chatId = UUID.randomUUID().toString();

        String message = "投资过程中亏损了怎么办？";
        String answer = moneyAssister.doChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }
}