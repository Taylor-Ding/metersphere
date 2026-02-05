package io.metersphere.api.dto.definition;

import io.metersphere.api.dto.request.http.body.Body;
import io.metersphere.api.dto.request.http.body.JsonBody;
import io.metersphere.api.dto.request.http.body.RawBody;
import io.metersphere.api.dto.request.http.body.XmlBody;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 接口响应体、mock期望响应体中使用到的body
 */
@Data
public class ResponseBody implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank
    @Size(max = 20)
    private String bodyType = Body.BodyType.NONE.name();

    @Valid
    private JsonBody jsonBody = new JsonBody();

    @Valid
    private XmlBody xmlBody = new XmlBody();

    @Valid
    private RawBody rawBody = new RawBody();

    @Valid
    private ResponseBinaryBody binaryBody = new ResponseBinaryBody();

}
