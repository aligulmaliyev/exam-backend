package az.examapp.modules.attempts.dto.admin.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProctorEventResponse {
    private String type;
    private String severity;
    private String message;
    private Map<String, Object> metadata;
    private OffsetDateTime occurredAt;
}
