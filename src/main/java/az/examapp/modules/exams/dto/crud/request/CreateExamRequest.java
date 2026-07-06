package az.examapp.modules.exams.dto.crud.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateExamRequest {

    @NotBlank(message = "Başlıq boş ola bilməz")
    private String title;

    private String description;

    @NotNull(message = "Müddət tələb olunur")
    @Min(value = 1, message = "Müddət 1 dəqiqədən az ola bilməz")
    private Integer durationMinutes;

    @NotNull(message = "Keçid balı tələb olunur")
    @Min(0)
    private Integer passMark;

    private Boolean shuffleQuestions;

    private Boolean shuffleOptions;

    private Boolean showResultToParticipant;

    /** ~25-field proctor toggle bag — see ProctorConfigResponse for the canonical shape. */
    private Map<String, Object> proctorConfig;

    /** Ordered list of question ids to attach to this exam. */
    private List<UUID> questionIds;
}
