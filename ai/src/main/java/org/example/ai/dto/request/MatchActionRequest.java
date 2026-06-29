package org.example.ai.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchActionRequest {

    @NotNull(message = "目标用户ID不能为空")
    private Long targetUserId;

    @NotNull(message = "操作类型不能为空")
    private Boolean like;
}