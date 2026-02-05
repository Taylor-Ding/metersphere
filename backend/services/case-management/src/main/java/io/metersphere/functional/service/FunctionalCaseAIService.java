package io.metersphere.functional.service;

import io.metersphere.functional.domain.FunctionalCase;
import io.metersphere.functional.domain.FunctionalCaseBlob;
import io.metersphere.functional.domain.FunctionalCaseCustomField;
import io.metersphere.functional.dto.FunctionalCaseAIConfigDTO;
import io.metersphere.functional.dto.FunctionalCaseAiDTO;
import io.metersphere.functional.mapper.ExtFunctionalCaseMapper;
import io.metersphere.functional.mapper.FunctionalCaseBlobMapper;
import io.metersphere.functional.mapper.FunctionalCaseCustomFieldMapper;
import io.metersphere.functional.mapper.FunctionalCaseMapper;
import io.metersphere.functional.request.FunctionalCaseAIChatRequest;
import io.metersphere.project.mapper.ExtBaseProjectVersionMapper;
import io.metersphere.project.service.ProjectTemplateService;
import io.metersphere.sdk.constants.ApplicationNumScope;
import io.metersphere.sdk.constants.CustomFieldType;
import io.metersphere.sdk.constants.ExecStatus;
import io.metersphere.sdk.constants.TemplateScene;
import io.metersphere.sdk.util.JSON;
import io.metersphere.system.dto.request.ai.AIChatRequest;
import io.metersphere.system.dto.request.ai.AiModelSourceDTO;
import io.metersphere.system.dto.sdk.TemplateCustomFieldDTO;
import io.metersphere.system.dto.sdk.TemplateDTO;
import io.metersphere.system.service.AiChatBaseService;
import io.metersphere.system.uid.IDGenerator;
import io.metersphere.system.uid.NumGenerator;
import io.metersphere.system.utils.ServiceUtils;
import javax.annotation.Resource;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.ExecutorType;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.jetbrains.annotations.NotNull;
import org.mybatis.spring.SqlSessionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FunctionalCaseAIService {

    @Resource
    private AiChatBaseService aiChatBaseService;

    @Value("classpath:/prompts/generate_step.st")
    private org.springframework.core.io.Resource stepPrompt;
    @Value("classpath:/prompts/generate_text.st")
    private org.springframework.core.io.Resource textPrompt;

    @Resource
    private ExtFunctionalCaseMapper extFunctionalCaseMapper;

    @Resource
    private ExtBaseProjectVersionMapper extBaseProjectVersionMapper;

    @Resource
    private ProjectTemplateService projectTemplateService;

    @Resource
    SqlSessionFactory sqlSessionFactory;

    public FunctionalCaseAiDTO transformToDTO(AIChatRequest request) {
        return null;
    }

    /**
     * AI对话
     *
     * @param request 请求参数
     * @param userId  用户ID
     * @return 返回对话内容
     */
    public String chat(AIChatRequest request, String userId) {
        AiModelSourceDTO module = aiChatBaseService.getModule(request, userId);
        return "AI functionality is currently disabled.";
    }

    public void batchSave(FunctionalCaseAIChatRequest request, String userId) {
        // Stubbed - no action
    }

    public FunctionalCaseAIConfigDTO getUserPrompt(String userId) {
        return new FunctionalCaseAIConfigDTO();
    }

    public void saveUserPrompt(String userId, FunctionalCaseAIConfigDTO promptDTO) {
        // Stubbed
    }

    private void saveFunctionalCaseList(FunctionalCaseAIChatRequest request, String userId, List<FunctionalCaseAiDTO> cases) {
        String projectId = request.getProjectId();
        String moduleId = request.getModuleId();
        String templateId = request.getTemplateId();
        SqlSession sqlSession = sqlSessionFactory.openSession(ExecutorType.BATCH);
        FunctionalCaseMapper caseMapper = sqlSession.getMapper(FunctionalCaseMapper.class);
        FunctionalCaseBlobMapper caseBlobMapper = sqlSession.getMapper(FunctionalCaseBlobMapper.class);
        FunctionalCaseCustomFieldMapper customFieldMapper = sqlSession.getMapper(FunctionalCaseCustomFieldMapper.class);
        Map<String, TemplateCustomFieldDTO> customFieldsMap = getStringTemplateCustomFieldDTOMap(templateId, projectId);
        Long nextPos = getNextOrder(projectId);
        long pos = nextPos + ((long) ServiceUtils.POS_STEP * cases.size());
        for (FunctionalCaseAiDTO aiCase : cases) {
            FunctionalCase functionalCase = new FunctionalCase();
            String id = IDGenerator.nextStr();
            functionalCase.setId(id);
            functionalCase.setNum(getNextNum(projectId));
            functionalCase.setModuleId(moduleId);
            functionalCase.setProjectId(projectId);
            functionalCase.setTemplateId(templateId);
            functionalCase.setName(aiCase.getName());
            functionalCase.setReviewStatus("UN_REVIEWED");
            functionalCase.setCaseEditType(aiCase.getCaseEditType());
            functionalCase.setPos(pos);
            functionalCase.setTags(null);
            functionalCase.setVersionId(extBaseProjectVersionMapper.getDefaultVersion(projectId));
            functionalCase.setRefId(id);
            functionalCase.setLastExecuteResult(ExecStatus.PENDING.name());
            functionalCase.setDeleted(false);
            functionalCase.setAiCreate(true);
            functionalCase.setPublicCase(false);
            functionalCase.setLatest(true);
            functionalCase.setCreateUser(userId);
            functionalCase.setUpdateUser(userId);
            functionalCase.setCreateTime(System.currentTimeMillis());
            functionalCase.setUpdateTime(System.currentTimeMillis());
            caseMapper.insert(functionalCase);

            //附属表
            FunctionalCaseBlob functionalCaseBlob = new FunctionalCaseBlob();
            functionalCaseBlob.setId(id);
            if (StringUtils.equals("TEXT", aiCase.getCaseEditType())) {
                functionalCaseBlob.setTextDescription(StringUtils.defaultIfBlank(aiCase.getTextDescription(), StringUtils.EMPTY).getBytes(StandardCharsets.UTF_8));
            } else {
                functionalCaseBlob.setSteps(StringUtils.defaultIfBlank(aiCase.getSteps(), StringUtils.EMPTY).getBytes(StandardCharsets.UTF_8));
            }
            functionalCaseBlob.setExpectedResult(StringUtils.defaultIfBlank(aiCase.getExpectedResult(), StringUtils.EMPTY).getBytes(StandardCharsets.UTF_8));
            functionalCaseBlob.setPrerequisite(StringUtils.defaultIfBlank(aiCase.getPrerequisite(), StringUtils.EMPTY).getBytes(StandardCharsets.UTF_8));
            functionalCaseBlob.setDescription(StringUtils.defaultIfBlank(aiCase.getDescription(), StringUtils.EMPTY).getBytes(StandardCharsets.UTF_8));
            caseBlobMapper.insert(functionalCaseBlob);
            saveCustomField(userId, customFieldsMap, id, customFieldMapper);
            pos -= ServiceUtils.POS_STEP;
        }
        sqlSession.flushStatements();
        SqlSessionUtils.closeSqlSession(sqlSession, sqlSessionFactory);

    }

    @NotNull
    private Map<String, TemplateCustomFieldDTO> getStringTemplateCustomFieldDTOMap(String templateId, String projectId) {
        TemplateDTO templateDTO = projectTemplateService.getTemplateDTOById(templateId, projectId, TemplateScene.FUNCTIONAL.name());
        List<TemplateCustomFieldDTO> customFields = Optional.ofNullable(templateDTO.getCustomFields()).orElse(new ArrayList<>());
        return customFields.stream().collect(Collectors.toMap(TemplateCustomFieldDTO::getFieldName, i -> i));
    }

    private static void saveCustomField(String userId, Map<String, TemplateCustomFieldDTO> customFieldsMap, String id, FunctionalCaseCustomFieldMapper customFieldMapper) {
        customFieldsMap.forEach((k, v) -> {
            //用例等级如果没有默认值，则为P0
            if (StringUtils.equalsIgnoreCase(v.getInternalFieldKey(), "functional_priority") && (v.getDefaultValue() == null || StringUtils.isBlank(v.getDefaultValue().toString()))) {
                v.setDefaultValue("P0");
            }
            FunctionalCaseCustomField caseCustomField = new FunctionalCaseCustomField();
            caseCustomField.setCaseId(id);
            caseCustomField.setFieldId(v.getFieldId());

            if (StringUtils.equalsIgnoreCase(v.getType(), CustomFieldType.MEMBER.name()) && v.getDefaultValue() != null && v.getDefaultValue().toString().contains("CREATE_USER")) {
                caseCustomField.setValue(userId);
            } else if (StringUtils.equalsIgnoreCase(v.getType(), CustomFieldType.MULTIPLE_MEMBER.name()) && v.getDefaultValue() != null && v.getDefaultValue().toString().contains("CREATE_USER")) {
                caseCustomField.setValue(JSON.toJSONString(List.of(userId)));
            } else {
                caseCustomField.setValue(v.getDefaultValue() == null ? StringUtils.EMPTY : v.getDefaultValue().toString());
            }
            customFieldMapper.insertSelective(caseCustomField);
        });
    }

    public Long getNextOrder(String projectId) {
        Long pos = extFunctionalCaseMapper.getPos(projectId);
        return (pos == null ? 0 : pos) + ServiceUtils.POS_STEP;
    }

    public long getNextNum(String projectId) {
        return NumGenerator.nextNum(projectId, ApplicationNumScope.CASE_MANAGEMENT);
    }
}
