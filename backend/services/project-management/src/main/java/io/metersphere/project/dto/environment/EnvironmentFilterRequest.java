package io.metersphere.project.dto.environment;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

@Data
public class EnvironmentFilterRequest {

    @Schema(description = "项目ID", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "{project_application.project_id.not_blank}")
    @Size(min = 1, max = 50, message = "{project_parameters.project_id.length_range}")
    private String projectId;
    @Schema(description =  "关键字")
    private String keyword;



}
