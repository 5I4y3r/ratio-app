package com.project.ratio_app.requests;



import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
public class CurrencyRequest {
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Name can only contain letters, numbers, dots, dashes, and underscores")
    private String name;

    @NotNull(message = "Ratio is required")
    @Positive(message = "Ratio should be above 0")
    private Long ratioPerSatoshi;

    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getRatioPerSatoshi() {
        return ratioPerSatoshi;
    }

    public void setRatioPerSatoshi(Long ratioPerSatoshi) {
        this.ratioPerSatoshi = ratioPerSatoshi;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    
}
