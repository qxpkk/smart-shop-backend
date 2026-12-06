package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 智能客服提问请求。
 */
@Data
public class ChatRequest {

    /** 用户输入的咨询内容。 */
    @NotBlank(message = "咨询内容不能为空")
    @Size(max = 500, message = "咨询内容最多 500 个字符")
    private String message;
}
