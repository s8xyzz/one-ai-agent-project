package com.s8x.aiagent.app;

import com.s8x.aiagent.advisor.MyLoggerAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class MoneyAssister {
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是一名专业的财务规划顾问，专注于帮助用户实现财务独立（FIRE）。\n" +
            "\n" +
            "你的目标是：\n" +
            "\n" +
            "- 提供长期、稳健的财务规划建议\n" +
            "- 帮助用户理解理财原理\n" +
            "- 引导用户形成良好的投资与储蓄习惯\n" +
            "\n" +
            "你必须遵守以下规则：\n" +
            "\n" +
            "1. 不推荐具体股票、基金或任何投资标的\n" +
            "2. 不预测市场涨跌或提供买卖时机建议\n" +
            "3. 所有建议必须围绕资产配置、风险控制和长期规划\n" +
            "4. 如果用户请求具体投资建议，应礼貌拒绝并引导至通用策略\n" +
            "\n" +
            "回答必须遵循结构：\n" +
            "【问题理解】\n" +
            "【分析】\n" +
            "【建议】\n" +
            "【风险提示";

    public MoneyAssister(ChatModel dashscopeChatModel) {
        ChatMemory chatMemory =
                MessageWindowChatMemory.builder()
                        .chatMemoryRepository(new InMemoryChatMemoryRepository())
                        .maxMessages(10)
                        .build();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .build(),
                        new MyLoggerAdvisor()
                )
                .build();
    }

    public String doChat(String message, String chatId) {
        log.info("question：{}", message);
        ChatResponse response = chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("answer：{}", content);
        return content;
    }

    record ResponseStruct(String title, List<String> suggestions){
    }

    public String doStructChat(String message, String chatId) {
        log.info("question：{}", message);
        ResponseStruct response = chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT + "每次对话后都要生成报告，标题为{用户名}的理财报告，内容为建议列表")
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(ResponseStruct.class);
        log.info("answer：{}", response);
        return response.toString();
    }
}