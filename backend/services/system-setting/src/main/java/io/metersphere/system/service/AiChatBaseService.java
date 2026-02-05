package io.metersphere.system.service;

import io.metersphere.sdk.util.CommonBeanFactory;
import io.metersphere.sdk.util.JSON;
import io.metersphere.system.domain.AiConversationContent;
import io.metersphere.system.dto.request.ai.AIChatOption;
import io.metersphere.system.dto.request.ai.AIChatRequest;
import io.metersphere.system.dto.request.ai.AdvSettingDTO;
import io.metersphere.system.dto.request.ai.AiModelSourceDTO;
import io.metersphere.system.mapper.AiConversationContentMapper;
import io.metersphere.system.uid.IDGenerator;
import javax.annotation.Resource;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: jianxing
 * @CreateTime: 2025-05-28  13:44
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class AiChatBaseService {

    @Resource
    private AiConversationContentMapper aiConversationContentMapper;

    public AiModelSourceDTO getModule(AIChatRequest request, String userId) {
        return Objects.requireNonNull(CommonBeanFactory.getBean(SystemAIConfigService.class))
                .getModelSourceDTOWithKey(request.getChatModelId(), userId);
    }

    // Stubbed out methods that used to return ChatClient.CallResponseSpec
    // Since we removed Spring AI, we can't import that type.
    // If callers expect it, they will break. We must update callers.
    // For now, I'm removing the methods.

    /**
     * 根据模型配置，获取 AIChatOptions
     *
     * @param model
     * @return
     */
    private Object getAiChatOptions(AiModelSourceDTO model) { // Changed return type to Object stub
        return null;
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public AiConversationContent saveUserConversationContent(String conversationId, String content) {
        return saveConversationContent(conversationId, content, "USER");
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public AiConversationContent saveAssistantConversationContent(String conversationId, String content) {
        return saveConversationContent(conversationId, content, "ASSISTANT");
    }

    private AiConversationContent saveConversationContent(String conversationId, String content, String type) {
        AiConversationContent aiConversationContent = new AiConversationContent();
        aiConversationContent.setId(IDGenerator.nextStr());
        aiConversationContent.setConversationId(conversationId);
        aiConversationContent.setContent(content);
        aiConversationContent.setType(type);
        aiConversationContent.setCreateTime(System.currentTimeMillis());
        aiConversationContentMapper.insert(aiConversationContent);
        return aiConversationContent;
    }
}
