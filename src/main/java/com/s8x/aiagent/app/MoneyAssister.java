package com.s8x.aiagent.app;

import com.s8x.aiagent.advisor.MyLoggerAdvisor;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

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
            "【风险提示】\n";

    public MoneyAssister(ChatModel dashscopeChatModel) {
        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 自定义日志 Advisor，可按需开启
                        new MyLoggerAdvisor()
                )
                .build();
    }

    public String doChat(String message, String chatId) {
        ChatResponse response = chatClient.prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        return content;
    }

    record ResponseStruct(String title, List<String> suggestions){}
    public String doStructChat(String message, String chatId) {
        ResponseStruct response = chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT + "每次对话后都要生成报告，标题为{用户名}的理财报告，内容为建议列表")
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(ResponseStruct.class);
        return response.toString();
    }

    @Resource
    private VectorStore moneyAppVectorStore;
    @Resource
    private Advisor moneyAppRagCloudAdvisor;
    public String doChatWithRag(String message, String chatId) {
        ChatResponse chatResponse = chatClient.prompt()
                .system("null")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                // 应用知识库问答
                .advisors(QuestionAnswerAdvisor.builder(moneyAppVectorStore)
                        .order(0)
                        .build())
                // 应用在线知识库问答
                .advisors(moneyAppRagCloudAdvisor)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        return content;
    }

}