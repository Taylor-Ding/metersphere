package io.metersphere.system.dto.request.user;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PersonalLocaleRequest {
    @Schema(description = "国际化", requiredMode = Schema.RequiredMode.REQUIRED)
    @Pattern(regexp = "(zh-CN)|(en-US)", message = "locale格式不正确")
    @NotEmpty
    private String language;
}
